package com.spinelauncher.service

import android.app.Notification
import android.app.RemoteInput
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.spinelauncher.data.NotificationPeekItem
import com.spinelauncher.data.NowPlayingInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.min

object NotificationStateHub {
    private val _profileCounts = MutableStateFlow<com.spinelauncher.data.ProfileCounts>(emptyMap())
    val profileCounts = _profileCounts.asStateFlow()

    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    private val _notificationsByPackage = MutableStateFlow<Map<String, NotificationPeekItem>>(emptyMap())
    val notificationsByPackage: StateFlow<Map<String, NotificationPeekItem>> = _notificationsByPackage.asStateFlow()

    private val _activeAlerts = MutableStateFlow<List<NotificationPeekItem>>(emptyList())
    val activeAlerts: StateFlow<List<NotificationPeekItem>> = _activeAlerts.asStateFlow()

    private val _unreadCountsByPackage = MutableStateFlow<Map<String, Int>>(emptyMap())
    val unreadCountsByPackage: StateFlow<Map<String, Int>> = _unreadCountsByPackage.asStateFlow()

    private val _nowPlaying = MutableStateFlow<NowPlayingInfo?>(null)
    val nowPlaying: StateFlow<NowPlayingInfo?> = _nowPlaying.asStateFlow()

    @Volatile
    internal var refreshCallback: (() -> Unit)? = null

    @Volatile
    internal var dismissCallback: ((String) -> Unit)? = null

    @Volatile
    internal var dismissAllCallback: (() -> Unit)? = null

    @Volatile
    internal var replyCallback: ((String, String) -> Boolean)? = null

    @Volatile
    internal var openCallback: ((String) -> Boolean)? = null

    @Volatile
    internal var mediaPlayPauseCallback: (() -> Unit)? = null

    @Volatile
    internal var mediaSkipNextCallback: (() -> Unit)? = null

    @Volatile
    internal var mediaSkipPreviousCallback: (() -> Unit)? = null

    @Volatile
    internal var mediaSeekToCallback: ((Long) -> Unit)? = null

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
        if (!connected) {
            _notificationsByPackage.value = emptyMap()
            _activeAlerts.value = emptyList()
            _unreadCountsByPackage.value = emptyMap()
            _profileCounts.value = emptyMap()
            _nowPlaying.value = null
        }
    }

    fun updateNotifications(
        byPackage: Map<String, NotificationPeekItem>,
        allItems: List<NotificationPeekItem>,
        countsByPackage: Map<String, Int>,
        scoped: com.spinelauncher.data.ProfileCounts = emptyMap()
    ) {
        _profileCounts.value = scoped
        _notificationsByPackage.value = byPackage
        _activeAlerts.value = allItems
        _unreadCountsByPackage.value = countsByPackage
    }

    fun updateNowPlaying(info: NowPlayingInfo?) {
        _nowPlaying.value = info
    }

    fun refreshNow() {
        refreshCallback?.invoke()
    }

    fun dismissNotification(key: String) {
        dismissCallback?.invoke(key)
    }

    fun dismissAllNotifications() {
        dismissAllCallback?.invoke()
    }

    fun sendInlineReply(key: String, replyText: String): Boolean {
        return replyCallback?.invoke(key, replyText) ?: false
    }

    fun openNotification(key: String): Boolean {
        return openCallback?.invoke(key) ?: false
    }

    fun toggleMediaPlayPause() {
        mediaPlayPauseCallback?.invoke()
    }

    fun skipMediaNext() {
        mediaSkipNextCallback?.invoke()
    }

    fun skipMediaPrevious() {
        mediaSkipPreviousCallback?.invoke()
    }

    fun seekMediaTo(positionMs: Long) {
        mediaSeekToCallback?.invoke(positionMs)
    }
}

class SpineNotificationService : NotificationListenerService() {

    companion object {
        /** Returns true if the user has enabled Notification Access for this Spine package in Android settings. */
        fun isAccessGranted(context: Context): Boolean {
            val component = ComponentName(context.applicationContext, SpineNotificationService::class.java)
            val nmGranted = runCatching {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                nm?.isNotificationListenerAccessGranted(component) == true
            }.getOrDefault(false)
            if (nmGranted) return true
            return runCatching {
                val flat = Settings.Secure.getString(
                    context.contentResolver,
                    "enabled_notification_listeners"
                ).orEmpty()
                val expectedComponent = component.flattenToString()
                val shortComponent = component.flattenToShortString()
                flat.split(':').any { entry ->
                    entry.equals(expectedComponent, ignoreCase = true) ||
                        entry.equals(shortComponent, ignoreCase = true) ||
                        entry.startsWith("${context.packageName}/")
                }
            }.getOrDefault(false)
        }

        /**
         * Ensures the NotificationListenerService is bound and synced with the live notification shade.
         * After APK updates or One UI process restarts, Android can leave the listener unbound even
         * while permission is still granted; calling requestRebind() restores live badges immediately.
         */
        fun ensureBoundOrRefresh(context: Context) {
            if (NotificationStateHub.isConnected.value) {
                NotificationStateHub.refreshNow()
                return
            }
            if (isAccessGranted(context)) {
                runCatching {
                    requestRebind(ComponentName(context.applicationContext, SpineNotificationService::class.java))
                }
            }
        }
    }

    private var mediaSessionManager: MediaSessionManager? = null
    private val activeControllers = mutableListOf<MediaController>()
    private var primaryController: MediaController? = null

    private val replyActions = ConcurrentHashMap<String, Pair<Notification.Action, RemoteInput>>()
    private val activeSbnByKey = ConcurrentHashMap<String, StatusBarNotification>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val delayedSyncRunnable = Runnable {
        refreshNotifications()
        refreshNowPlaying()
    }

    private val mediaSessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        attachControllers(controllers.orEmpty())
    }

    private val mediaCallback = object : MediaController.Callback() {
        override fun onMetadataChanged(metadata: MediaMetadata?) = refreshNowPlaying()
        override fun onPlaybackStateChanged(state: PlaybackState?) = refreshNowPlaying()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationStateHub.setConnected(true)
        NotificationStateHub.refreshCallback = {
            refreshNotifications()
            refreshNowPlaying()
        }
        NotificationStateHub.dismissCallback = { key ->
            runCatching { cancelNotification(key) }
        }
        NotificationStateHub.dismissAllCallback = {
            runCatching {
                activeSbnByKey.values
                    .filter { it.isClearable }
                    .forEach { sbn -> runCatching { cancelNotification(sbn.key) } }
            }
        }
        NotificationStateHub.replyCallback = { key, replyText ->
            sendRemoteInputReply(key, replyText)
        }
        NotificationStateHub.openCallback = { key ->
            val sbn = activeSbnByKey[key]
            val pi = sbn?.notification?.contentIntent
            if (pi != null) {
                runCatching {
                    pi.send()
                    true
                }.getOrDefault(false)
            } else {
                false
            }
        }
        NotificationStateHub.mediaPlayPauseCallback = {
            runCatching {
                val ctrl = primaryController
                if (ctrl?.playbackState?.state == PlaybackState.STATE_PLAYING) {
                    ctrl.transportControls.pause()
                } else {
                    ctrl?.transportControls?.play()
                }
            }
        }
        NotificationStateHub.mediaSkipNextCallback = {
            runCatching { primaryController?.transportControls?.skipToNext() }
        }
        NotificationStateHub.mediaSkipPreviousCallback = {
            runCatching { primaryController?.transportControls?.skipToPrevious() }
        }
        NotificationStateHub.mediaSeekToCallback = { posMs ->
            runCatching { primaryController?.transportControls?.seekTo(posMs.coerceAtLeast(0L)) }
        }
        refreshNotifications()
        setupMediaObserver()
        // Follow-up sync catches delayed initial shade hydration on One UI / Android 14-15
        mainHandler.removeCallbacks(delayedSyncRunnable)
        mainHandler.postDelayed(delayedSyncRunnable, 900L)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        mainHandler.removeCallbacks(delayedSyncRunnable)
        teardownMediaObserver()
        replyActions.clear()
        activeSbnByKey.clear()
        NotificationStateHub.refreshCallback = null
        NotificationStateHub.dismissCallback = null
        NotificationStateHub.dismissAllCallback = null
        NotificationStateHub.replyCallback = null
        NotificationStateHub.openCallback = null
        NotificationStateHub.mediaPlayPauseCallback = null
        NotificationStateHub.mediaSkipNextCallback = null
        NotificationStateHub.mediaSkipPreviousCallback = null
        NotificationStateHub.mediaSeekToCallback = null
        NotificationStateHub.setConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshNotifications()
        refreshNowPlaying()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshNotifications()
        refreshNowPlaying()
    }

    override fun onNotificationRankingUpdate(rankingMap: RankingMap?) {
        super.onNotificationRankingUpdate(rankingMap)
        refreshNotifications()
    }

    private fun sendRemoteInputReply(key: String, replyText: String): Boolean {
        val text = replyText.trim()
        if (text.isEmpty()) return false
        val pair = replyActions[key] ?: return false
        val (action, remoteInput) = pair
        val pendingIntent = action.actionIntent ?: return false

        return runCatching {
            val fillIntent = Intent()
            val bundle = Bundle().apply {
                putCharSequence(remoteInput.resultKey, text)
            }
            RemoteInput.addResultsToIntent(arrayOf(remoteInput), fillIntent, bundle)
            pendingIntent.send(this, 0, fillIntent)
            true
        }.getOrDefault(false)
    }

    private fun findReplyAction(notification: Notification): Pair<Notification.Action, RemoteInput>? {
        val actions = notification.actions ?: return null
        for (action in actions) {
            val inputs = action.remoteInputs ?: continue
            val freeForm = inputs.firstOrNull { it.allowFreeFormInput }
            if (freeForm != null && action.actionIntent != null) {
                return action to freeForm
            }
        }
        return null
    }

    private fun extractTitleAndText(sbn: StatusBarNotification): Pair<String, String> {
        val notif = sbn.notification
        val extras = notif.extras ?: Bundle.EMPTY

        val title = (
            extras.getCharSequence(Notification.EXTRA_TITLE)
                ?: extras.getCharSequence(Notification.EXTRA_TITLE_BIG)
                ?: extras.getCharSequence(Notification.EXTRA_CONVERSATION_TITLE)
                ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
            )?.toString()?.trim().orEmpty()

        var text = (
            extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                ?: extras.getCharSequence(Notification.EXTRA_TEXT)
            )?.toString()?.trim().orEmpty()

        if (text.isEmpty()) {
            // MessagingStyle (Google Messages, Samsung Messages, WhatsApp, Discord, Slack)
            @Suppress("DEPRECATION")
            val messages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                extras.getParcelableArray(Notification.EXTRA_MESSAGES, Bundle::class.java)
            } else {
                extras.getParcelableArray(Notification.EXTRA_MESSAGES)?.filterIsInstance<Bundle>()?.toTypedArray()
            }
            val latestMsg = messages?.lastOrNull()
            val msgText = latestMsg?.getCharSequence("text")?.toString()?.trim().orEmpty()
            if (msgText.isNotEmpty()) {
                text = msgText
            }
        }

        if (text.isEmpty()) {
            // InboxStyle (Gmail, Outlook, group summaries)
            val lines = extras.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)
            val lastLine = lines?.lastOrNull { !it.isNullOrBlank() }?.toString()?.trim().orEmpty()
            if (lastLine.isNotEmpty()) {
                text = lastLine
            }
        }

        if (text.isEmpty()) {
            text = (
                extras.getCharSequence(Notification.EXTRA_SUMMARY_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_SUB_TEXT)
                    ?: notif.tickerText
                )?.toString()?.trim().orEmpty()
        }

        val resolvedTitle = title.ifEmpty {
            runCatching {
                val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
                packageManager.getApplicationLabel(ai).toString()
            }.getOrDefault("")
        }

        return resolvedTitle to text
    }

    @Synchronized
    private fun refreshNotifications() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return

        val tempReplyActions = HashMap<String, Pair<Notification.Action, RemoteInput>>()
        val tempSbnByKey = HashMap<String, StatusBarNotification>()

        val records = active.map { sbn ->
            val notif = sbn.notification
            val flags = notif.flags
            val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0
            val isOngoing = sbn.isOngoing || (flags and Notification.FLAG_ONGOING_EVENT) != 0
            val isForegroundService = (flags and Notification.FLAG_FOREGROUND_SERVICE) != 0
            val (title, text) = extractTitleAndText(sbn)
            val replyPair = findReplyAction(notif)
            if (replyPair != null) {
                tempReplyActions[sbn.key] = replyPair
            }
            tempSbnByKey[sbn.key] = sbn

            ActiveNotificationRecord(
                key = sbn.key,
                packageName = sbn.packageName.orEmpty(),
                groupKey = sbn.groupKey.orEmpty(),
                postTime = sbn.postTime,
                isGroupSummary = isGroupSummary,
                isOngoing = isOngoing,
                isForegroundService = isForegroundService,
                isClearable = sbn.isClearable,
                number = notif.number,
                title = title,
                text = text,
                canReply = replyPair != null,
                replyHint = replyPair?.second?.label?.toString()
            )
        }

        val resolved = NotificationBadgeResolver.resolve(
            records = records,
            selfPackageName = packageName
        )

        replyActions.clear()
        activeSbnByKey.clear()
        for (key in resolved.keptKeys) {
            tempReplyActions[key]?.let { replyActions[key] = it }
            tempSbnByKey[key]?.let { activeSbnByKey[key] = it }
        }

        // Use the same filtered notifications as launcher badges, scoped to the posting user.
        val scoped = mutableMapOf<Pair<android.os.UserHandle, String>, Int>()
        for (key in resolved.keptKeys) {
            val sbn = tempSbnByKey[key] ?: continue
            val id = sbn.user to sbn.packageName
            scoped[id] = scoped.getOrDefault(id, 0) + sbn.notification.number.coerceAtLeast(1)
        }
        NotificationStateHub.updateNotifications(
            scoped = scoped,
            byPackage = resolved.latestByPackage,
            allItems = resolved.activeAlerts,
            countsByPackage = resolved.unreadCountsByPackage
        )
    }

    private fun setupMediaObserver() {
        runCatching {
            val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
            mediaSessionManager = mgr
            val component = ComponentName(this, SpineNotificationService::class.java)
            mgr.addOnActiveSessionsChangedListener(mediaSessionsListener, component)
            attachControllers(mgr.getActiveSessions(component))
        }
    }

    private fun teardownMediaObserver() {
        runCatching {
            mediaSessionManager?.removeOnActiveSessionsChangedListener(mediaSessionsListener)
            activeControllers.forEach { it.unregisterCallback(mediaCallback) }
            activeControllers.clear()
            primaryController = null
        }
    }

    private fun attachControllers(controllers: List<MediaController>) {
        activeControllers.forEach { runCatching { it.unregisterCallback(mediaCallback) } }
        activeControllers.clear()
        controllers.forEach { controller ->
            runCatching { controller.registerCallback(mediaCallback) }
            activeControllers.add(controller)
        }
        refreshNowPlaying()
    }

    private fun refreshNowPlaying() {
        val preferred = activeControllers.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: activeControllers.firstOrNull {
            val st = it.playbackState?.state
            st == PlaybackState.STATE_PAUSED || st == PlaybackState.STATE_BUFFERING
        }

        primaryController = preferred
        if (preferred == null) {
            NotificationStateHub.updateNowPlaying(null)
            return
        }

        val meta = preferred.metadata
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)?.trim().orEmpty()
        val artist = (meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST))?.trim().orEmpty()

        if (title.isEmpty()) {
            NotificationStateHub.updateNowPlaying(null)
            return
        }

        val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val artBmp = rawArt?.let { cropSquareArtwork(it) }

        val pb = preferred.playbackState
        val isPlaying = pb?.state == PlaybackState.STATE_PLAYING
        val durationMs = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val rawPositionMs = pb?.position ?: PlaybackState.PLAYBACK_POSITION_UNKNOWN
        val rawSpeed = pb?.playbackSpeed ?: 0f
        val playbackSpeed = when {
            isPlaying && rawSpeed <= 0.01f -> 1f
            isPlaying -> rawSpeed
            else -> 0f
        }
        val nowElapsed = android.os.SystemClock.elapsedRealtime()
        val rawUpdateTime = pb?.lastPositionUpdateTime ?: 0L
        val resolvedPos = com.spinelauncher.data.NowPlayingPositionResolver.resolve(
            previous = NotificationStateHub.nowPlaying.value,
            packageName = preferred.packageName,
            title = title,
            artist = artist,
            isPlaying = isPlaying,
            rawPositionMs = rawPositionMs,
            rawUpdateTimeMs = rawUpdateTime,
            durationMs = durationMs,
            playbackSpeed = playbackSpeed,
            nowElapsedMs = nowElapsed
        )

        NotificationStateHub.updateNowPlaying(
            NowPlayingInfo(
                title = title,
                artist = artist,
                packageName = preferred.packageName,
                isPlaying = isPlaying,
                albumArt = artBmp,
                durationMs = durationMs,
                positionMs = resolvedPos.positionMs,
                playbackSpeed = playbackSpeed,
                positionUpdateElapsedMs = resolvedPos.positionUpdateElapsedMs
            )
        )
    }

    private fun cropSquareArtwork(source: Bitmap): Bitmap? {
        return runCatching {
            val size = 224
            val minDim = min(source.width, source.height).coerceAtLeast(1)
            val xOff = (source.width - minDim) / 2
            val yOff = (source.height - minDim) / 2
            val cropped = Bitmap.createBitmap(source, xOff, yOff, minDim, minDim)
            val scaled = Bitmap.createScaledBitmap(cropped, size, size, true)
            if (cropped !== source && cropped !== scaled) cropped.recycle()
            scaled
        }.getOrNull()
    }
}

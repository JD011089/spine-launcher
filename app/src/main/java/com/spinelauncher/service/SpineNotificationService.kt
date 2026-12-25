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
import android.os.Bundle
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

    fun setConnected(connected: Boolean) {
        _isConnected.value = connected
        if (!connected) {
            _notificationsByPackage.value = emptyMap()
            _activeAlerts.value = emptyList()
            _unreadCountsByPackage.value = emptyMap()
            _nowPlaying.value = null
        }
    }

    fun updateNotifications(
        byPackage: Map<String, NotificationPeekItem>,
        allItems: List<NotificationPeekItem>,
        countsByPackage: Map<String, Int>
    ) {
        _notificationsByPackage.value = byPackage
        _activeAlerts.value = allItems
        _unreadCountsByPackage.value = countsByPackage
    }

    fun updateNowPlaying(info: NowPlayingInfo?) {
        _nowPlaying.value = info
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
}

class SpineNotificationService : NotificationListenerService() {

    private var mediaSessionManager: MediaSessionManager? = null
    private val activeControllers = mutableListOf<MediaController>()
    private var primaryController: MediaController? = null

    private val replyActions = ConcurrentHashMap<String, Pair<Notification.Action, RemoteInput>>()
    private val activeSbnByKey = ConcurrentHashMap<String, StatusBarNotification>()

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
        refreshNotifications()
        setupMediaObserver()
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        teardownMediaObserver()
        replyActions.clear()
        activeSbnByKey.clear()
        NotificationStateHub.dismissCallback = null
        NotificationStateHub.dismissAllCallback = null
        NotificationStateHub.replyCallback = null
        NotificationStateHub.openCallback = null
        NotificationStateHub.mediaPlayPauseCallback = null
        NotificationStateHub.mediaSkipNextCallback = null
        NotificationStateHub.mediaSkipPreviousCallback = null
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

    private fun refreshNotifications() {
        val active = runCatching { activeNotifications }.getOrNull() ?: return
        val latestPerPkg = LinkedHashMap<String, NotificationPeekItem>()
        val allAlerts = mutableListOf<NotificationPeekItem>()
        val countsByPkg = HashMap<String, Int>()

        replyActions.clear()
        activeSbnByKey.clear()

        active
            .filter { sbn ->
                val flags = sbn.notification.flags
                val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0
                val isOngoing = (flags and Notification.FLAG_ONGOING_EVENT) != 0
                !isGroupSummary && !isOngoing && sbn.packageName != packageName
            }
            .sortedByDescending { it.postTime }
            .forEach { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = (extras.getCharSequence(Notification.EXTRA_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT))
                    ?.toString()?.trim().orEmpty()

                if (title.isNotEmpty() || text.isNotEmpty()) {
                    val increment = sbn.notification.number.takeIf { it > 0 } ?: 1
                    countsByPkg[sbn.packageName] = (countsByPkg[sbn.packageName] ?: 0) + increment

                    val replyPair = findReplyAction(sbn.notification)
                    if (replyPair != null) {
                        replyActions[sbn.key] = replyPair
                    }
                    activeSbnByKey[sbn.key] = sbn

                    val item = NotificationPeekItem(
                        key = sbn.key,
                        packageName = sbn.packageName,
                        title = title.ifEmpty { "Notification" },
                        text = text.ifEmpty { title },
                        postTimeMillis = sbn.postTime,
                        isClearable = sbn.isClearable,
                        canReply = replyPair != null,
                        replyHint = replyPair?.second?.label?.toString()?.takeIf { it.isNotBlank() }
                    )
                    if (allAlerts.size < 20) {
                        allAlerts.add(item)
                    }
                    if (!latestPerPkg.containsKey(sbn.packageName)) {
                        latestPerPkg[sbn.packageName] = item
                    }
                }
            }

        NotificationStateHub.updateNotifications(latestPerPkg, allAlerts, countsByPkg)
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
        val positionMs = pb?.position?.coerceAtLeast(0L) ?: 0L
        val rawSpeed = pb?.playbackSpeed ?: 0f
        val playbackSpeed = when {
            isPlaying && rawSpeed <= 0.01f -> 1f
            isPlaying -> rawSpeed
            else -> 0f
        }
        val nowElapsed = android.os.SystemClock.elapsedRealtime()
        val rawUpdateTime = pb?.lastPositionUpdateTime ?: 0L
        // Some players emit 0 or wall-clock epoch ms instead of elapsedRealtime(); sanitize to keep live ticking accurate
        val positionUpdateElapsedMs = if (rawUpdateTime > 0L && rawUpdateTime <= nowElapsed + 5_000L && (nowElapsed - rawUpdateTime) < 86_400_000L) {
            rawUpdateTime
        } else {
            nowElapsed
        }

        NotificationStateHub.updateNowPlaying(
            NowPlayingInfo(
                title = title,
                artist = artist,
                packageName = preferred.packageName,
                isPlaying = isPlaying,
                albumArt = artBmp,
                durationMs = durationMs,
                positionMs = positionMs,
                playbackSpeed = playbackSpeed,
                positionUpdateElapsedMs = positionUpdateElapsedMs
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

package com.spinelauncher.data

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Calendar

/**
 * Observes Bluetooth audio devices and time-of-day to suggest the most relevant Spine deck
 * (Daily = 0, Work = 1, Chill = 2) when Smart Auto-Decks is enabled.
 */
class SmartDeckController(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val _bluetoothAudioConnected = MutableStateFlow(checkBluetoothAudio())
    val bluetoothAudioConnected: StateFlow<Boolean> = _bluetoothAudioConnected.asStateFlow()

    private val _suggestedDeckIndex = MutableStateFlow(computeCurrentSuggestion(_bluetoothAudioConnected.value))
    val suggestedDeckIndex: StateFlow<Int> = _suggestedDeckIndex.asStateFlow()

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) = refresh()
        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) = refresh()
    }

    init {
        runCatching {
            audioManager?.registerAudioDeviceCallback(deviceCallback, Handler(Looper.getMainLooper()))
        }
    }

    @Volatile
    private var useBluetoothForChill: Boolean = false

    fun setUseBluetoothForChill(enabled: Boolean) {
        if (useBluetoothForChill != enabled) {
            useBluetoothForChill = enabled
            refresh()
        }
    }

    fun refresh() {
        val bt = checkBluetoothAudio()
        _bluetoothAudioConnected.value = bt
        _suggestedDeckIndex.value = computeCurrentSuggestion(bt)
    }

    fun dispose() {
        runCatching { audioManager?.unregisterAudioDeviceCallback(deviceCallback) }
    }

    private fun checkBluetoothAudio(): Boolean {
        val outputs = runCatching {
            audioManager?.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        }.getOrNull() ?: return false

        return outputs.any { dev ->
            dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                dev.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO ||
                dev.type == AudioDeviceInfo.TYPE_BLE_HEADSET ||
                dev.type == AudioDeviceInfo.TYPE_BLE_SPEAKER
        }
    }

    private fun computeCurrentSuggestion(btConnected: Boolean): Int {
        val cal = Calendar.getInstance()
        return computeSuggestedDeck(
            hourOfDay = cal.get(Calendar.HOUR_OF_DAY),
            dayOfWeek = cal.get(Calendar.DAY_OF_WEEK),
            isBluetoothAudioConnected = btConnected && useBluetoothForChill
        )
    }

    companion object {
        const val DECK_DAILY = 0
        const val DECK_WORK = 1
        const val DECK_CHILL = 2

        fun computeSuggestedDeck(
            hourOfDay: Int,
            dayOfWeek: Int,
            isBluetoothAudioConnected: Boolean
        ): Int {
            if (isBluetoothAudioConnected) return DECK_CHILL
            val isWeekday = dayOfWeek in Calendar.MONDAY..Calendar.FRIDAY
            return when {
                isWeekday && hourOfDay in 9..16 -> DECK_WORK
                hourOfDay >= 20 || hourOfDay < 6 -> DECK_CHILL
                else -> DECK_DAILY
            }
        }
    }
}

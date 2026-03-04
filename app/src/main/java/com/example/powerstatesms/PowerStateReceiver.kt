package com.example.powerstatesms

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.telephony.SmsManager
import android.text.format.DateFormat
import androidx.core.content.ContextCompat
import java.util.Date

class PowerStateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (!AppPreferences.isEnabled(context)) return

        val phoneNumber = AppPreferences.getPhoneNumber(context)
        if (phoneNumber.isBlank()) return

        val newState = when (intent.action) {
            Intent.ACTION_POWER_CONNECTED -> AppPreferences.STATE_CHARGING
            Intent.ACTION_POWER_DISCONNECTED -> AppPreferences.STATE_NOT_CHARGING
            else -> return
        }

        val previousState = AppPreferences.getLastState(context)
        if (previousState == newState) return

        val now = System.currentTimeMillis()
        val lastSentAt = AppPreferences.getLastSentAt(context)
        if (now - lastSentAt < DEBOUNCE_MS) {
            AppPreferences.setLastState(context, newState)
            return
        }

        if (ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            AppPreferences.setLastState(context, newState)
            return
        }

        val batteryLevel = currentBatteryPercentage(context)
        val timestamp = DateFormat.format("yyyy-MM-dd HH:mm:ss", Date(now)).toString()
        val body = when (newState) {
            AppPreferences.STATE_CHARGING -> "Power connected at $timestamp (battery: $batteryLevel%)."
            else -> "Power disconnected at $timestamp (battery: $batteryLevel%)."
        }

        SmsManager.getDefault().sendTextMessage(phoneNumber, null, body, null, null)

        AppPreferences.setLastState(context, newState)
        AppPreferences.setLastSentAt(context, now)
    }

    private fun currentBatteryPercentage(context: Context): Int {
        val batteryManager = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
    }

    companion object {
        private const val DEBOUNCE_MS = 30_000L
    }
}

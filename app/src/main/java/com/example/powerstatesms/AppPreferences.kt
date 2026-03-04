package com.example.powerstatesms

import android.content.Context

object AppPreferences {
    private const val PREFS_NAME = "power_state_sms_prefs"
    private const val KEY_PHONE_NUMBER = "phone_number"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_LAST_STATE = "last_state"
    private const val KEY_LAST_SENT_AT = "last_sent_at"

    const val STATE_UNKNOWN = "unknown"
    const val STATE_CHARGING = "charging"
    const val STATE_NOT_CHARGING = "not_charging"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getPhoneNumber(context: Context): String =
        prefs(context).getString(KEY_PHONE_NUMBER, "") ?: ""

    fun setPhoneNumber(context: Context, value: String) {
        prefs(context).edit().putString(KEY_PHONE_NUMBER, value.trim()).apply()
    }

    fun isEnabled(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ENABLED, true)

    fun setEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(KEY_ENABLED, enabled).apply()
    }

    fun getLastState(context: Context): String =
        prefs(context).getString(KEY_LAST_STATE, STATE_UNKNOWN) ?: STATE_UNKNOWN

    fun setLastState(context: Context, state: String) {
        prefs(context).edit().putString(KEY_LAST_STATE, state).apply()
    }

    fun getLastSentAt(context: Context): Long =
        prefs(context).getLong(KEY_LAST_SENT_AT, 0L)

    fun setLastSentAt(context: Context, timestampMs: Long) {
        prefs(context).edit().putLong(KEY_LAST_SENT_AT, timestampMs).apply()
    }
}

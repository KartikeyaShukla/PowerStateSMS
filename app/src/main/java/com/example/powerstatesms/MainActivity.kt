package com.example.powerstatesms

import android.Manifest
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.BatteryManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var phoneEditText: EditText
    private lateinit var enabledSwitch: Switch
    private lateinit var statusTextView: TextView

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        updateStatus(granted)
        if (!granted) {
            Toast.makeText(this, "SMS permission is required to send power state texts", Toast.LENGTH_LONG)
                .show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        phoneEditText = findViewById(R.id.phoneNumberEditText)
        enabledSwitch = findViewById(R.id.enabledSwitch)
        statusTextView = findViewById(R.id.statusTextView)
        val saveButton: Button = findViewById(R.id.saveButton)

        phoneEditText.setText(AppPreferences.getPhoneNumber(this))
        enabledSwitch.isChecked = AppPreferences.isEnabled(this)

        enabledSwitch.setOnCheckedChangeListener { _, checked ->
            AppPreferences.setEnabled(this, checked)
        }

        saveButton.setOnClickListener {
            val number = phoneEditText.text.toString().trim()
            AppPreferences.setPhoneNumber(this, number)
            Toast.makeText(this, "Settings saved", Toast.LENGTH_SHORT).show()
        }

        ensureSmsPermission()
        seedCurrentPowerStateIfUnknown()
        updateStatus(hasSmsPermission())
    }

    private fun ensureSmsPermission() {
        if (!hasSmsPermission()) {
            smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
        }
    }

    private fun hasSmsPermission(): Boolean {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) ==
            PackageManager.PERMISSION_GRANTED
    }

    private fun updateStatus(permissionGranted: Boolean) {
        val enabled = AppPreferences.isEnabled(this)
        val configured = AppPreferences.getPhoneNumber(this).isNotBlank()
        val message = when {
            !permissionGranted -> "Status: SMS permission missing"
            !enabled -> "Status: Disabled"
            !configured -> "Status: Enter a phone number"
            else -> "Status: Armed (listening for charging changes)"
        }
        statusTextView.text = message
    }

    private fun seedCurrentPowerStateIfUnknown() {
        if (AppPreferences.getLastState(this) != AppPreferences.STATE_UNKNOWN) return

        val batteryStatus: Intent? = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        AppPreferences.setLastState(
            this,
            if (charging) AppPreferences.STATE_CHARGING else AppPreferences.STATE_NOT_CHARGING
        )
    }
}

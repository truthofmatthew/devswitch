package com.truthofmatthew.devswitch

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** USB and wireless debugging each toggle on their own; developer options and Stay awake follow either being on. */
class MainActivity : Activity() {
    private lateinit var status: TextView
    private lateinit var usb: Button
    private lateinit var wifi: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val pad = (24 * resources.displayMetrics.density).toInt()
        status = TextView(this).apply { textSize = 18f; setPadding(0, 0, 0, pad) }
        usb = Button(this).apply { setOnClickListener { flip(Dev.USB) } }
        wifi = Button(this).apply { setOnClickListener { flip(Dev.WIFI) } }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(pad, pad, pad, pad)
            addView(status); addView(usb); addView(wifi)
        })
    }

    override fun onResume() { super.onResume(); render() }

    private fun render() {
        if (!allowed()) {
            status.text = "DevSwitch needs one permission that only a computer can give. " +
                "Plug the phone into your computer with USB debugging on and run:\n\n$GRANT\n\nThen come back here."
            usb.text = "Copy the command"
            wifi.visibility = View.GONE
            return
        }
        wifi.visibility = View.VISIBLE
        status.text = (if (Dev.isOn(this)) "Visible to banking apps." else "Hidden from banking apps.") +
            "\nDeveloper options: " + onOff(Dev.DEV) + "\nStay awake while charging: " + onOff(Dev.STAY)
        usb.text = "USB debugging: " + onOff(Dev.USB) + " — tap to " + flipWord(Dev.USB)
        wifi.text = "Wireless debugging: " + onOff(Dev.WIFI) + " — tap to " + flipWord(Dev.WIFI)
    }

    private fun onOff(key: String) = if (Dev.on(this, key)) "on" else "off"
    private fun flipWord(key: String) = if (Dev.on(this, key)) "turn off" else "turn on"

    private fun flip(key: String) {
        if (!allowed()) {
            getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("adb", GRANT))
            return
        }
        Dev.toggle(this, key)
        render()
    }

    private fun allowed() = checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

    companion object {
        const val GRANT = "adb shell pm grant com.truthofmatthew.devswitch android.permission.WRITE_SECURE_SETTINGS"
    }
}

object Dev {
    val USB = Settings.Global.ADB_ENABLED
    const val WIFI = "adb_wifi_enabled" // hidden constant, so it's spelled out.
    val DEV = Settings.Global.DEVELOPMENT_SETTINGS_ENABLED
    val STAY = Settings.Global.STAY_ON_WHILE_PLUGGED_IN
    // AC, USB, wireless and dock, the same value the Stay awake switch writes.
    private const val STAY_AWAKE = 1 or 2 or 4 or 8

    fun read(a: Activity, key: String) = Settings.Global.getInt(a.contentResolver, key, 0)
    fun on(a: Activity, key: String) = read(a, key) != 0

    /** Banking apps look at developer options and USB debugging, so those decide whether we count as on. */
    fun isOn(a: Activity) = on(a, DEV) || on(a, USB)

    /** Flip USB or WiFi debugging; developer options and Stay awake stay on while either is on. */
    fun toggle(a: Activity, key: String) {
        val cr = a.contentResolver
        val target = !on(a, key)
        val devOn = target || on(a, if (key == USB) WIFI else USB)
        // Settings turns developer options on before debugging and off after it.
        if (devOn) Settings.Global.putInt(cr, DEV, 1)
        Settings.Global.putInt(cr, key, if (target) 1 else 0)
        if (!devOn) Settings.Global.putInt(cr, DEV, 0)
        Settings.Global.putInt(cr, STAY, if (devOn) STAY_AWAKE else 0)
    }
}

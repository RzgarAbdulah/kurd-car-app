package com.rzgar.kurdcar

import android.content.Intent
import android.hardware.usb.UsbManager
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity

class UsbReceiverActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val action = intent?.action
        val attached = action == UsbManager.ACTION_USB_ACCESSORY_ATTACHED

        val nextIntent = Intent(this, MainActivity::class.java).apply {
            putExtra("usb_attached", attached)
            putExtra("usb_action", action ?: "NONE")
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        startActivity(nextIntent)
        finish()
    }
}

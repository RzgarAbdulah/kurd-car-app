package com.rzgar.kurdcar

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 28f
        }

        val status = TextView(this).apply {
            text = getString(R.string.status_ready)
            textSize = 16f
            setPadding(0, 24, 0, 48)
        }

        val usbBtn = Button(this).apply {
            text = getString(R.string.connect_usb)
            setOnClickListener {
                status.text = "پشکنینی دەرگای USB..."
            }
        }

        val wifiBtn = Button(this).apply {
            text = getString(R.string.connect_wifi)
            setOnClickListener {
                status.text = "پشکنینی تۆڕی Wi-Fi..."
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(usbBtn)
        layout.addView(wifiBtn)

        setContentView(layout)
    }
}

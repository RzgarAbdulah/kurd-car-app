package com.rzgar.kurdcar

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.LinkProperties
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.net.Inet4Address

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView
    private lateinit var ipText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A"))
            isFillViewport = true
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 64, 40, 40)
        }

        val title = TextView(this).apply {
            text = getString(R.string.app_name)
            textSize = 30f
            setTextColor(Color.parseColor("#F8FAFC"))
            gravity = Gravity.START
        }

        val subtitle = TextView(this).apply {
            text = getString(R.string.subtitle_car)
            textSize = 15f
            setTextColor(Color.parseColor("#94A3B8"))
            setPadding(0, 8, 0, 28)
        }

        val statusCard = cardLayout("#1E293B")
        statusText = TextView(this).apply {
            text = getString(R.string.status_ready)
            textSize = 18f
            setTextColor(Color.parseColor("#38BDF8"))
        }
        ipText = TextView(this).apply {
            text = "${getString(R.string.ip_label)} ---"
            textSize = 15f
            setTextColor(Color.parseColor("#E2E8F0"))
            setPadding(0, 12, 0, 0)
        }
        statusCard.addView(statusText)
        statusCard.addView(ipText)

        val usbBtn = actionButton(getString(R.string.connect_usb), "#2563EB") {
            refreshNetworkStatus(modeLabel = "USB")
        }

        val wifiBtn = actionButton(getString(R.string.connect_wifi), "#0D9488") {
            refreshNetworkStatus(modeLabel = "Wi-Fi")
        }

        val wifiSettingsBtn = actionButton(getString(R.string.open_wifi_settings), "#334155") {
            startActivity(Intent(Settings.ACTION_WIFI_SETTINGS))
        }

        val castSettingsBtn = actionButton(getString(R.string.open_cast_settings), "#334155") {
            startActivity(Intent(Settings.ACTION_CAST_SETTINGS))
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(statusCard)
        root.addView(spacer(24))
        root.addView(usbBtn)
        root.addView(spacer(14))
        root.addView(wifiBtn)
        root.addView(spacer(28))
        root.addView(TextView(this).apply {
            text = getString(R.string.settings_title)
            textSize = 18f
            setTextColor(Color.parseColor("#F8FAFC"))
            setPadding(0, 0, 0, 12)
        })
        root.addView(wifiSettingsBtn)
        root.addView(spacer(12))
        root.addView(castSettingsBtn)

        scroll.addView(root)
        setContentView(scroll)

        refreshNetworkStatus(modeLabel = "سەرەتایی")
    }

    private fun refreshNetworkStatus(modeLabel: String) {
        val cm = getSystemService(ConnectivityManager::class.java)
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)

        val hasWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val hasCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        statusText.text = when {
            modeLabel == "USB" -> "دۆخی USB: دڵنیابە لە USB Debugging و کێبڵی داتا"
            hasWifi -> "پەیوەندیی Wi-Fi چالاکە ($modeLabel)"
            hasCellular -> "ئینتەرنێتی مۆبایل چالاکە (Wi-Fi پەیوەست نییە)"
            else -> "هیچ پەیوەندییەکی تۆڕ نەدۆزرایەوە"
        }

        val ip = getCurrentIpv4(cm?.getLinkProperties(activeNetwork))
        ipText.text = "${getString(R.string.ip_label)} $ip"
    }

    private fun getCurrentIpv4(linkProperties: LinkProperties?): String {
        val fromLink = linkProperties?.linkAddresses
            ?.mapNotNull { it.address as? Inet4Address }
            ?.firstOrNull { !it.isLoopbackAddress }
            ?.hostAddress
        if (!fromLink.isNullOrBlank()) return fromLink

        @Suppress("DEPRECATION")
        val wifiManager = applicationContext.getSystemService(WIFI_SERVICE) as? WifiManager
        @Suppress("DEPRECATION")
        val ipInt = wifiManager?.connectionInfo?.ipAddress ?: 0
        if (ipInt == 0) return "نادیار"
        return "${ipInt and 0xff}.${ipInt shr 8 and 0xff}.${ipInt shr 16 and 0xff}.${ipInt shr 24 and 0xff}"
    }

    private fun cardLayout(hexColor: String): LinearLayout {
        val bg = GradientDrawable().apply {
            setColor(Color.parseColor(hexColor))
            cornerRadius = 28f
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = bg
            setPadding(32, 28, 32, 28)
        }
    }

    private fun actionButton(label: String, hexColor: String, onClick: () -> Unit): Button {
        val bg = GradientDrawable().apply {
            setColor(Color.parseColor(hexColor))
            cornerRadius = 24f
        }
        return Button(this).apply {
            text = label
            textSize = 17f
            setTextColor(Color.WHITE)
            background = bg
            setPadding(24, 28, 24, 28)
            setOnClickListener { onClick() }
        }
    }

    private fun spacer(heightDp: Int): TextView = TextView(this).apply {
        height = (heightDp * resources.displayMetrics.density).toInt()
    }
}

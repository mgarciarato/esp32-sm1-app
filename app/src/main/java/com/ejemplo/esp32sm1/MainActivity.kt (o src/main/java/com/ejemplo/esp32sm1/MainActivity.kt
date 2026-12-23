package com.ejemplo.esp32sm1

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.provider.Settings
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val serverUrl = "[http://192.168.4.1](http://192.168.4.1)"
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val statusText = TextView(this).apply {
            text = "Conecta a ESP32_SM1 en Ajustes y pulsa Recargar"
            setPadding(32, 32, 32, 16)
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(24, 0, 24, 16)
        }

        val btnWifi = Button(this).apply {
            text = "Ajustes Wi-Fi"
            setOnClickListener { startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
        }

        val btnReload = Button(this).apply {
            text = "Recargar"
            setOnClickListener { cargarPanel(statusText, webView) }
        }

        row.addView(btnWifi)
        row.addView(btnReload)

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            webViewClient = WebViewClient()
        }

        layout.addView(statusText)
        layout.addView(row)
        layout.addView(
            webView,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        )
        setContentView(layout)

        cargarPanel(statusText, webView)
    }

    private fun cargarPanel(statusText: TextView, webView: WebView) {
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val active = cm.activeNetwork
        val caps = active?.let { cm.getNetworkCapabilities(it) }
        val esWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        if (active != null && esWifi) {
            cm.bindProcessToNetwork(active)
            statusText.text = "Wi-Fi activa -> $serverUrl"
            webView.loadUrl(serverUrl)
        } else {
            statusText.text = "Sin Wi-Fi activa. Abre Ajustes Wi-Fi y elige ESP32_SM1."
        }
    }
}

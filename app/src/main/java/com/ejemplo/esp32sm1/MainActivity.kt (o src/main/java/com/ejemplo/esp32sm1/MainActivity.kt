package com.ejemplo.esp32sm1
import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiNetworkSpecifier
import android.os.Build
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var statusText: TextView
    private lateinit var webView: WebView
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private var pageLoaded = false

    private val ssid = "ESP32_SM1"
    private val password = "19059000"
    private val serverUrl = "http://192.168.4.1"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
        }
        statusText = TextView(this).apply {
            text = "Conectando a $ssid..."
            setPadding(32, 32, 32, 16)
        }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            webViewClient = WebViewClient()
        }

        layout.addView(statusText)
        layout.addView(webView, android.widget.LinearLayout.LayoutParams(
            android.widget.LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))
        setContentView(layout)

        connectivityManager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        connectToEspAp()
    }

    private fun connectToEspAp() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            statusText.text = "Requiere Android 10 o superior para conexión automática."
            return
        }

        val specifier = WifiNetworkSpecifier.Builder()
            .setSsid(ssid)
            .setWpa2Passphrase(password)
            .build()

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .setNetworkSpecifier(specifier)
            .build()

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                connectivityManager.bindProcessToNetwork(network)
                runOnUiThread {
                    statusText.text = "Conectado a $ssid. Abriendo panel..."
                    if (!pageLoaded) {
                        pageLoaded = true
                        webView.loadUrl(serverUrl)
                    }
                }
            }

            override fun onUnavailable() {
                runOnUiThread {
                    statusText.text = "No se encontró $ssid. Acércate al ESP32 y reabre la app."
                }
            }

            override fun onLost(network: Network) {
                connectivityManager.bindProcessToNetwork(null)
                runOnUiThread {
                    statusText.text = "Conexión perdida con $ssid."
                    pageLoaded = false
                }
            }
        }

        networkCallback = callback
        connectivityManager.requestNetwork(request, callback)
    }

    override fun onDestroy() {
        networkCallback?.let {
            try {
                connectivityManager.unregisterNetworkCallback(it)
            } catch (_: Exception) {
            }
        }
        connectivityManager.bindProcessToNetwork(null)
        super.onDestroy()
    }
}

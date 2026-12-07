package com.pasto.picoyplaca

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.provider.AlarmClock
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val webView: WebView = findViewById(R.id.webView)
        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.allowFileAccess = true

        webView.addJavascriptInterface(ClockBridge(), "AndroidClockBridge")
        webView.webViewClient = WebViewClient()
        webView.loadUrl("file:///android_asset/pico_y_placa_pasto.html")
    }

    inner class ClockBridge {
        @JavascriptInterface
        fun setClockAlarm(hour: Int, minute: Int, message: String, days: IntArray) {
            runOnUiThread {
                val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
                    putExtra(AlarmClock.EXTRA_HOUR, hour.coerceIn(0, 23))
                    putExtra(AlarmClock.EXTRA_MINUTES, minute.coerceIn(0, 59))
                    putExtra(AlarmClock.EXTRA_MESSAGE, message)
                    putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                    val dayList = if (days.isNotEmpty()) {
                        ArrayList(days.toList())
                    } else {
                        arrayListOf(
                            Calendar.MONDAY,
                            Calendar.TUESDAY,
                            Calendar.WEDNESDAY,
                            Calendar.THURSDAY,
                            Calendar.FRIDAY
                        )
                    }
                    putExtra(AlarmClock.EXTRA_DAYS, dayList)
                }

                try {
                    startActivity(intent)
                } catch (_: Exception) {
                    Toast.makeText(
                        this@MainActivity,
                        "No se encontró una aplicación de Reloj compatible en el dispositivo.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}

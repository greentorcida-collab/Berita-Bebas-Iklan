package com.example.beritabebasiklan

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayInputStream

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    // Daftar domain iklan yang akan diblokir. Kamu bisa menambahkannya sendiri.
    private val adDomains = setOf(
        "doubleclick.net",
        "googleadservices.com",
        "googlesyndication.com",
        "adservice.google.com",
        "facebook.com/tr", // Pelacak Facebook
        "ads.tracker.net",
        "cdn.adnetwork.com"
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this)
        setContentView(webView)

        webView.settings.apply {
            javaScriptEnabled = true // Perlu aktif agar situs berita modern berfungsi
            domStorageEnabled = true
        }

        webView.webViewClient = object : WebViewClient() {
            // Fungsi inti pemblokir iklan: mencegat setiap permintaan resource
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url.toString()

                // Jika URL mengandung salah satu domain iklan, blokir!
                if (adDomains.any { url.contains(it) }) {
                    // Kembalikan respons kosong agar resource tidak termuat
                    return WebResourceResponse(
                        "text/plain",
                        "utf-8",
                        ByteArrayInputStream("".toByteArray())
                    )
                }
                return super.shouldInterceptRequest(view, request)
            }
        }

        // Ganti URL di bawah dengan situs berita favoritmu.
        // Google News adalah contoh yang baik karena agregator.
        webView.loadUrl("https://news.google.com")
    }

    // Agar tombol 'Back' di HP kembali ke halaman sebelumnya di WebView
    override fun onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}

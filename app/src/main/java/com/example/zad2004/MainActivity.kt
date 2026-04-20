package com.example.zad2004

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.zad2004.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupWebView()
        setupListeners()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        binding.webView.apply {
            webViewClient = WebViewClient()
            settings.apply {
                javaScriptEnabled = false
                allowFileAccess = false
                allowContentAccess = false
                allowFileAccessFromFileURLs = false
                allowUniversalAccessFromFileURLs = false
            }
        }
    }

    private fun setupListeners() {
        binding.loadButton.setOnClickListener {
            val urlString = binding.urlInput.text.toString().trim()
            if (urlString.isNotEmpty()) {
                loadUrlSafely(urlString)
            } else {
                showUnsafeLinkMessage("URL не может быть пустым")
            }
        }

        binding.pendingIntentButton.setOnClickListener {
            createAndShowPendingIntent()
        }
    }

    private fun loadUrlSafely(urlString: String) {
        try {
            val uri = Uri.parse(urlString)
            val allowedHost = "example.com"

            if (uri.scheme == "https" && uri.host == allowedHost) {
                binding.webView.loadUrl(uri.toString())
            } else {
                showUnsafeLinkMessage("Разрешены только HTTPS-ссылки домена $allowedHost")
            }
        } catch (e: Exception) {
            showUnsafeLinkMessage("Некорректный URL: ${e.message}")
        }
    }

    private fun showUnsafeLinkMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun createAndShowPendingIntent() {
        val intent = Intent(this, ResultActivity::class.java).apply {
            putExtra("source", "notification")
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            1001,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        Toast.makeText(this, "PendingIntent создан", Toast.LENGTH_SHORT).show()

        try {
            pendingIntent.send()
        } catch (e: PendingIntent.CanceledException) {
            e.printStackTrace()
            Toast.makeText(this, "Ошибка отправки PendingIntent", Toast.LENGTH_SHORT).show()
        }
    }
}
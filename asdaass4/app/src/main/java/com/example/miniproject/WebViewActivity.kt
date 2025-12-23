package com.example.miniproject

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import com.example.miniproject.databinding.ActivityWebviewBinding
import com.example.miniproject.utils.ThemeManager

class WebViewActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWebviewBinding

    companion object {
        private const val EXTRA_URL = "extra_url"
        
        fun newIntent(context: Context, url: String): Intent {
            return Intent(context, WebViewActivity::class.java).apply {
                putExtra(EXTRA_URL, url)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        ThemeManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        
        binding = ActivityWebviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        val url = intent.getStringExtra(EXTRA_URL)
        
        binding.webView.apply {
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
            url?.let { loadUrl(it) }
        }
        
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }
    
    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}

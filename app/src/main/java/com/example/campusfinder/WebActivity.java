package com.example.campusfinder;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView; // Import Penting
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class WebActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_web);

        WebView webView = findViewById(R.id.webView);
        ProgressBar progressBar = findViewById(R.id.progressBar);

        // HUBUNGKAN ID JUDUL
        TextView tvTitle = findViewById(R.id.tvWebTitle);

        // 1. HEADER: Tombol Back Manual
        ImageView btnBack = findViewById(R.id.btnWebBack);
        btnBack.setOnClickListener(v -> {
            finish();
        });

        // 2. LOGIKA BACK GESTURE (Modern)
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack();
                } else {
                    finish();
                }
            }
        });

        // 3. AMBIL DATA DARI INTENT
        String url = getIntent().getStringExtra("URL_WEB");
        String namaKampus = getIntent().getStringExtra("NAMA_KAMPUS"); // Data Baru

        // --- SET JUDUL DINAMIS ---
        if (namaKampus != null) {
            tvTitle.setText("Website " + namaKampus);
        } else {
            tvTitle.setText("Website Kampus");
        }

        // Cek Error URL
        if (url == null || url.isEmpty()) {
            Toast.makeText(this, "Link website error", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // 4. SETTING WEBVIEW
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                progressBar.setVisibility(View.VISIBLE);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                progressBar.setVisibility(View.GONE);
            }
        });

        webView.loadUrl(url);
    }
}
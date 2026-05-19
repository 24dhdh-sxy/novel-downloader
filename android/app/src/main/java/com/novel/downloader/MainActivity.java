package com.novel.downloader;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final String WEB_URL = "http://127.0.0.1:8080";

    private WebView webView;
    private ProgressBar progressBar;
    private View loadingView;
    private TextView loadingText;
    private BroadcastReceiver readyReceiver;
    private boolean webUiReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 全屏
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
        } else {
            getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }

        setContentView(R.layout.activity_main);

        webView = findViewById(R.id.webview);
        progressBar = findViewById(R.id.progress_bar);
        loadingView = findViewById(R.id.loading_view);
        loadingText = findViewById(R.id.loading_text);

        setupWebView();
        registerReadyReceiver();
        startBinaryService();

        // 延迟尝试加载（不等待广播也行，直接轮询）
        webView.postDelayed(this::tryLoadWebUI, 2000);
    }

    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setSupportZoom(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        settings.setUserAgentString(
            "Mozilla/5.0 (Linux; Android) AppleWebKit/537.36 " +
            "(KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                // 拦截外部链接，在内部打开
                if (url.startsWith("http://127.0.0.1") || url.startsWith("http://localhost")) {
                    return false; // 内部URL正常加载
                }
                view.loadUrl(url); // 其他URL也在WebView中打开
                return true;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                showLoading(true);
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                showLoading(false);
                webUiReady = true;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode,
                                        String description, String failingUrl) {
                super.onReceivedError(view, errorCode, description, failingUrl);
                if (!webUiReady) {
                    loadingText.setText("正在等待服务启动... (" + errorCode + ")");
                    // 3秒后重试
                    webView.postDelayed(MainActivity.this::tryLoadWebUI, 3000);
                }
            }
        });
    }

    private void registerReadyReceiver() {
        readyReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if ("BINARY_SERVICE_READY".equals(intent.getAction())) {
                    webUiReady = true;
                    runOnUiThread(() -> {
                        loadingText.setText("正在加载界面...");
                        webView.loadUrl(WEB_URL);
                    });
                }
            }
        };
        IntentFilter filter = new IntentFilter("BINARY_SERVICE_READY");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(readyReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(readyReceiver, filter);
        }
    }

    private void startBinaryService() {
        Intent serviceIntent = new Intent(this, BinaryService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }
    }

    private void tryLoadWebUI() {
        if (webUiReady) return;
        runOnUiThread(() -> {
            loadingText.setText("正在连接本地服务...");
            webView.loadUrl(WEB_URL);
        });
        // 如果还没加载成功，继续轮询
        if (!webUiReady) {
            webView.postDelayed(this::tryLoadWebUI, 3000);
        }
    }

    private void showLoading(boolean show) {
        if (show && !webUiReady) {
            loadingView.setVisibility(View.VISIBLE);
            progressBar.setVisibility(View.VISIBLE);
            webView.setVisibility(View.GONE);
        } else {
            loadingView.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
            webView.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BACK && webView.canGoBack()) {
            webView.goBack();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (readyReceiver != null) {
            try {
                unregisterReceiver(readyReceiver);
            } catch (Exception ignored) {}
        }
    }
}

package com.local.library0gb;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

public class MainActivity extends Activity {
    private WebView webView;
    private String pendingQuery = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        webView.addJavascriptInterface(new Bridge(), "Android");
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                runPendingQuery();
            }
        });
        readIntent(getIntent());
        webView.loadUrl("file:///android_asset/index.html");
        setContentView(webView);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        readIntent(intent);
        runPendingQuery();
    }

    private void readIntent(Intent intent) {
        if (intent == null) return;
        String q = intent.getStringExtra("query");
        if (q == null && Intent.ACTION_SEND.equals(intent.getAction())) {
            q = intent.getStringExtra(Intent.EXTRA_TEXT);
        }
        if (q != null && !q.trim().isEmpty()) {
            pendingQuery = q.trim();
        }
    }

    private void runPendingQuery() {
        if (pendingQuery == null) return;
        String q = pendingQuery;
        pendingQuery = null;
        String safe = q.replace("\\", "\\\\").replace("'", "\\'").replace("\n", " ");
        webView.evaluateJavascript(
            "var i=document.getElementById('q');var f=document.getElementById('s');if(i&&f){i.value='" + safe + "';f.dispatchEvent(new Event('submit'));}",
            null
        );
    }

    class Bridge {
        @JavascriptInterface
        public void openApp(String pkg) {
            Intent i = getPackageManager().getLaunchIntentForPackage(pkg);
            if (i != null) {
                startActivity(i);
            } else {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "App not found: " + pkg, Toast.LENGTH_SHORT).show());
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

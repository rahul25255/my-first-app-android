package com.rahul25255.myfirstapp;

import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.StartAppSDK;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;

public class MainActivity extends AppCompatActivity {

    private WebView webView;
    private StartAppAd interstitialAd;
    private boolean sdkReady = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        webView = new WebView(this);
        webView.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        ));
        root.addView(webView);
        setContentView(root);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new AndroidBridge(), "AndroidBridge");
        webView.loadUrl("https://rahul25255.github.io/my-first-app/");

        try {
            StartAppSDK.init(this, "200565699", false);
            interstitialAd = new StartAppAd(this);
            interstitialAd.loadAd();
            sdkReady = true;
        } catch (Throwable ignored) {
            sdkReady = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (sdkReady && interstitialAd != null) {
            try {
                interstitialAd.onResume();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sdkReady && interstitialAd != null) {
            try {
                interstitialAd.onPause();
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    public class AndroidBridge {
        @JavascriptInterface
        public void showAd() {
            runOnUiThread(() -> {
                Toast.makeText(
                        MainActivity.this,
                        "Bridge hit! sdkReady=" + sdkReady,
                        Toast.LENGTH_SHORT
                ).show();

                if (!sdkReady || interstitialAd == null) return;

                try {
                    if (interstitialAd.isReady()) {
                        interstitialAd.showAd();
                        interstitialAd.loadAd();
                    } else {
                        interstitialAd.loadAd(new AdEventListener() {
                            @Override
                            public void onReceiveAd(Ad ad) {
                                interstitialAd.showAd();
                            }

                            @Override
                            public void onFailedToReceiveAd(Ad ad) {
                                Toast.makeText(
                                        MainActivity.this,
                                        "No fill / Ad failed",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
                    }
                } catch (Throwable e) {
                    Toast.makeText(
                            MainActivity.this,
                            "Ad error: " + e.getMessage(),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }
    }
}

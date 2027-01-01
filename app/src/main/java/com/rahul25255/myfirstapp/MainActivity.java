public class AndroidBridge {
        @JavascriptInterface
        public void showAd() {
            runOnUiThread(() -> {
                android.widget.Toast.makeText(
                        MainActivity.this,
                        "Bridge hit! sdkReady=" + sdkReady,
                        android.widget.Toast.LENGTH_SHORT
                ).show();

                if (!sdkReady || interstitialAd == null) return;

                try {
                    if (interstitialAd.isReady()) {
                        interstitialAd.showAd();
                    } else {
                        interstitialAd.loadAd(new com.startapp.sdk.adsbase.adlisteners.AdEventListener() {
                            @Override
                            public void onReceiveAd(com.startapp.sdk.adsbase.Ad ad) {
                                interstitialAd.showAd();
                            }

                            @Override
                            public void onFailedToReceiveAd(com.startapp.sdk.adsbase.Ad ad) {
                                android.widget.Toast.makeText(
                                        MainActivity.this,
                                        "No fill / Ad failed",
                                        android.widget.Toast.LENGTH_SHORT
                                ).show();
                            }
                        });
                    }
                } catch (Throwable e) {
                    android.widget.Toast.makeText(
                            MainActivity.this,
                            "Ad error: " + e.getMessage(),
                            android.widget.Toast.LENGTH_SHORT
                    ).show();
                }
            });
        }
    }

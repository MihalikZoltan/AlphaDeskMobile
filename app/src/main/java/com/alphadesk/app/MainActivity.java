package com.alphadesk.app;

import android.app.Activity;
import android.graphics.Color;
import android.hardware.biometrics.BiometricManager;
import android.hardware.biometrics.BiometricPrompt;
import android.os.Build;
import android.os.Bundle;
import android.os.CancellationSignal;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

public class MainActivity extends Activity {
    private WebView webView;
    private boolean authStarted = false;
    private boolean authenticated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            webView = new WebView(this);
            webView.setBackgroundColor(Color.parseColor("#090D16"));
            WebSettings s = webView.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setUseWideViewPort(true);
            s.setLoadWithOverviewMode(true);
            webView.setWebViewClient(new WebViewClient());
            setContentView(webView);
        } catch (Throwable t) {
            showError(t);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && !authStarted && !authenticated) {
            authStarted = true;
            startBiometricAuth();
        }
    }

    private void startBiometricAuth() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                BiometricPrompt prompt = new BiometricPrompt.Builder(this)
                    .setTitle("AlphaDesk")
                    .setSubtitle("Ujjlenyomat vagy PIN szükséges")
                    .setAllowedAuthenticators(
                        BiometricManager.Authenticators.BIOMETRIC_WEAK |
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                    )
                    .build();

                prompt.authenticate(
                    new CancellationSignal(),
                    getMainExecutor(),
                    new BiometricPrompt.AuthenticationCallback() {
                        @Override
                        public void onAuthenticationSucceeded(BiometricPrompt.AuthenticationResult result) {
                            authenticated = true;
                            runOnUiThread(() -> openDashboard());
                        }
                        @Override
                        public void onAuthenticationError(int errorCode, CharSequence errString) {
                            runOnUiThread(() -> {
                                if (errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_BIOMETRICS ||
                                    errorCode == BiometricPrompt.BIOMETRIC_ERROR_HW_NOT_PRESENT ||
                                    errorCode == BiometricPrompt.BIOMETRIC_ERROR_NO_DEVICE_CREDENTIAL) {
                                    authenticated = true;
                                    openDashboard();
                                } else {
                                    finish();
                                }
                            });
                        }
                    }
                );
                return;
            }
        } catch (Throwable ignored) {
        }
        authenticated = true;
        openDashboard();
    }

    private void openDashboard() {
        try {
            webView.loadUrl("http://5.222.60.72:8080");
        } catch (Throwable t) {
            showError(t);
        }
    }

    private void showError(Throwable t) {
        TextView tv = new TextView(this);
        tv.setBackgroundColor(Color.parseColor("#090D16"));
        tv.setTextColor(Color.parseColor("#00E676"));
        tv.setPadding(40, 80, 40, 40);
        tv.setText("Hiba:\n" + android.util.Log.getStackTraceString(t));
        setContentView(tv);
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}

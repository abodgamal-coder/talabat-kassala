package com.talabatkassala.owner;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.google.firebase.messaging.FirebaseMessaging;

public class MainActivity extends Activity {
  static final String HOST = "abodgamal-coder.github.io";
  static final String URL = "https://" + HOST + "/talabat-kassala/owner.html?app=1";

  private WebView web;

  @Override
  protected void onCreate(Bundle state) {
    super.onCreate(state);
    PushService.ensureChannel(this);
    if (Build.VERSION.SDK_INT >= 33
        && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
      requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
    }
    FirebaseMessaging.getInstance().getToken().addOnSuccessListener(t -> PushService.saveToken(this, t));

    web = new WebView(this);
    WebSettings s = web.getSettings();
    s.setJavaScriptEnabled(true);
    s.setDomStorageEnabled(true);
    s.setMediaPlaybackRequiresUserGesture(false);
    web.addJavascriptInterface(new Bridge(), "TKApp");
    web.setWebViewClient(new WebViewClient() {
      @Override
      public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
        Uri u = r.getUrl();
        if (HOST.equals(u.getHost()) && u.getPath() != null && u.getPath().startsWith("/talabat-kassala/")) return false;
        try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) { }
        return true;
      }
    });
    setContentView(web);
    if (state != null) web.restoreState(state); else web.loadUrl(URL);
  }

  @Override
  protected void onNewIntent(Intent intent) {
    super.onNewIntent(intent);
    PushService.cancelAll(this);
    if (web != null) web.evaluateJavascript("window.poll&&poll()", null);
  }

  @Override
  protected void onResume() {
    super.onResume();
    PushService.cancelAll(this);
  }

  @Override
  protected void onSaveInstanceState(Bundle out) {
    super.onSaveInstanceState(out);
    if (web != null) web.saveState(out);
  }

  @Override
  public void onBackPressed() {
    if (web != null && web.canGoBack()) web.goBack(); else super.onBackPressed();
  }

  class Bridge {
    @JavascriptInterface
    public String getToken() { return PushService.getToken(MainActivity.this); }
  }
}

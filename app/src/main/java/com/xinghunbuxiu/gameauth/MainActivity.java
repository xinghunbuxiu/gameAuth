package com.xinghunbuxiu.gameauth;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebResourceRequest;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final String AUTH_URL = "https://open.weixin.qq.com/connect/app/qrconnect?appid=%s&bundleid=%s&scope=%s&state=weixin";
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private WebView webView;
    private RemoteConfig config;
    private File qrFile;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        webView = findViewById(R.id.auth_web_view);
        configureWebView();
        loadRemoteConfig();
    }

    private void configureWebView() {
        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setAllowFileAccess(false);
        webView.setWebChromeClient(new WebChromeClient());
        webView.addJavascriptInterface(new AuthBridge(), "gameAuth");
        webView.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (config != null && "open.weixin.qq.com".equals(Uri.parse(url).getHost())) captureQrCode();
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleNavigation(request.getUrl().toString());
            }
            @Override public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleNavigation(url);
            }
        });
    }

    private boolean handleNavigation(String url) {
        Uri uri = Uri.parse(url);
        if (config != null && config.appId.equalsIgnoreCase(uri.getScheme())) {
            forwardAuthorization(url);
            return true;
        }
        if ("https".equalsIgnoreCase(uri.getScheme())
                && "open.weixin.qq.com".equalsIgnoreCase(uri.getHost())) {
            return false;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (Exception ignored) {
            Toast.makeText(this, "无法打开外部链接", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    private void loadRemoteConfig() {
        executor.execute(() -> {
            try {
                List<RemoteConfig> configs = RemoteConfig.loadAll();
                runOnUiThread(() -> chooseGame(configs));
            } catch (Exception e) {
                runOnUiThread(() -> showConfigError(e.getMessage()));
            }
        });
    }

    private void chooseGame(List<RemoteConfig> configs) {
        if (configs.size() == 1) {
            startAuthorization(configs.get(0));
            return;
        }
        String[] names = new String[configs.size()];
        for (int i = 0; i < configs.size(); i++) names[i] = configs.get(i).name;
        new AlertDialog.Builder(this)
                .setTitle("选择需要授权的游戏")
                .setItems(names, (dialog, which) -> startAuthorization(configs.get(which)))
                .setCancelable(false)
                .setNegativeButton("取消", (dialog, which) -> finish())
                .show();
    }

    private void startAuthorization(RemoteConfig selected) {
        config = selected;
        qrFile = null;
        webView.setVisibility(View.VISIBLE);
        webView.loadUrl(String.format(Locale.ROOT, AUTH_URL,
                Uri.encode(config.appId), Uri.encode(config.bundleId), Uri.encode(config.scope)));
    }

    private void showConfigError(String detail) {
        new AlertDialog.Builder(this).setTitle("远程配置加载失败")
                .setMessage("无法读取授权配置，未使用 APK 内置 AppID。\n\n" + detail)
                .setCancelable(false)
                .setPositiveButton("重试", (d, w) -> loadRemoteConfig()).show();
    }

    private void captureQrCode() {
        String js = "javascript:(function(){var img=document.querySelector('.auth_qrcode');if(!img)return;"
                + "function send(){try{var c=document.createElement('canvas');c.width=img.naturalWidth||img.width;"
                + "c.height=img.naturalHeight||img.height;c.getContext('2d').drawImage(img,0,0,c.width,c.height);"
                + "window.gameAuth.onQrReady(c.toDataURL('image/png'));"
                + "if(!document.getElementById('gameAuthShare')){var a=document.createElement('a');a.id='gameAuthShare';"
                + "a.href='javascript:gameAuth.shareQr()';a.textContent='分享授权二维码';"
                + "a.style.cssText='display:block;text-align:center;margin:12px auto;padding:10px;color:#07C160;font-size:16px';"
                + "(document.querySelector('.auth_msg_hd')||document.body).appendChild(a);}}catch(e){}}"
                + "if(img.complete)send();else img.addEventListener('load',send,{once:true});})();";
        webView.evaluateJavascript(js, null);
    }

    private final class AuthBridge {
        @JavascriptInterface public void onQrReady(String dataUrl) {
            if (dataUrl == null || !dataUrl.startsWith("data:image/png;base64,")) return;
            try {
                byte[] bytes = Base64.decode(dataUrl.substring(dataUrl.indexOf(',') + 1), Base64.DEFAULT);
                File dir = new File(getCacheDir(), "shared");
                if (!dir.exists() && !dir.mkdirs()) return;
                File out = new File(dir, "wechat-authorization-qr.png");
                try (FileOutputStream stream = new FileOutputStream(out)) { stream.write(bytes); }
                qrFile = out;
            } catch (Exception ignored) { }
        }
        @JavascriptInterface public void shareQr() { runOnUiThread(MainActivity.this::shareQrImage); }
    }

    private void shareQrImage() {
        if (qrFile == null || !qrFile.isFile()) {
            captureQrCode();
            Toast.makeText(this, "二维码尚未准备好，请稍后再试", Toast.LENGTH_SHORT).show();
            return;
        }
        Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", qrFile);
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("image/png");
        send.putExtra(Intent.EXTRA_STREAM, uri);
        send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        startActivity(Intent.createChooser(send, "分享微信授权二维码"));
    }

    private void forwardAuthorization(String redirectUrl) {
        try {
            Intent callback = new Intent(Intent.ACTION_VIEW);
            callback.setComponent(new ComponentName(config.packageName, config.callbackActivity));
            callback.putExtras(LoginUtil.generateOAuthBundle(redirectUrl));
            startActivity(callback);
        } catch (Exception e) {
            new AlertDialog.Builder(this).setTitle("无法转交授权结果")
                    .setMessage("请确认目标游戏已安装，并检查远程配置中的包名和回调 Activity。\n\n" + e.getMessage())
                    .setPositiveButton("确定", null).show();
        }
    }

    @Override protected void onDestroy() {
        if (webView != null) {
            webView.removeJavascriptInterface("gameAuth");
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }
        executor.shutdownNow();
        super.onDestroy();
    }
}

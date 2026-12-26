package app.wecrack.study;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.webkit.CookieManager;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private static final String SITE = "https://wecrack.vercel.app";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        // the site talks to the home-screen widget through this plugin
        registerPlugin(WeCrackWidgetPlugin.class);
        super.onCreate(savedInstanceState);

        // the site's login cookies come from its API address, so the WebView must accept them
        WebView web = getBridge().getWebView();
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, true);

        handleSignInLink(getIntent(), 700);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        handleSignInLink(intent, 0);
    }

    /**
     * "Sign in with Google" happens in the phone's browser, which then opens the app with
     * app.wecrack.study://auth?code=... . Take that one-time code to the site, which trades it for the login.
     */
    private void handleSignInLink(Intent intent, long delayMs) {
        if (intent == null) return;
        Uri data = intent.getData();
        if (data == null || !"app.wecrack.study".equals(data.getScheme()) || !"auth".equals(data.getHost())) return;
        final String code = data.getQueryParameter("code");
        if (code == null || !code.matches("[a-f0-9]{48}")) return;
        intent.setData(null); // handle it once
        new Handler(Looper.getMainLooper()).postDelayed(
            () -> getBridge().getWebView().loadUrl(SITE + "/app-signin?code=" + code), delayMs);
    }
}

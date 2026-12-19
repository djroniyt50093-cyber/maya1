package app.maya;
import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import org.json.JSONObject;
public class MainActivity extends Activity {
    private WebView webView;
    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 101);
            }
            if (!Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + getPackageName())));
            } else {
                startService(new Intent(this, EdgeGlowService.class));
            }
        }
        webView = new WebView(this);
        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        webView.setWebViewClient(new WebViewClient());
        webView.addJavascriptInterface(new MayaBridge(), "MayaBridge");
        webView.loadUrl("http://127.0.0.1:8765");
        setContentView(webView);
    }
    public class MayaBridge {
        @JavascriptInterface
        public void handleAction(String jsonStr) {
            try {
                JSONObject obj = new JSONObject(jsonStr);
                String type = obj.optString("type");
                String target = obj.optString("target");
                String query = obj.optString("query");
                if ("youtube_search".equals(type)) {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=" + query));
                    i.setPackage("com.google.android.youtube");
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    try { startActivity(i); } catch (Exception e) { i.setPackage(null); startActivity(i); }
                } else if ("open_app".equals(type)) {
                    Intent i = getPackageManager().getLaunchIntentForPackage(target);
                    if (i != null) { i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(i); }
                } else if ("scroll".equals(type) && MayaAccess.instance != null) {
                    MayaAccess.instance.performScroll(target);
                } else if ("web_search".equals(type)) {
                    Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=" + query));
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                }
            } catch (Exception ignored) {}
        }
    }
}

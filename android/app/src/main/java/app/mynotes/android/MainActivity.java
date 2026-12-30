package app.mynotes.android;

import android.os.Build;
import android.os.Bundle;
import android.view.DisplayCutout;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.webkit.WebView;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;
import com.getcapacitor.WebViewListener;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Draw under the camera cutout too, so the page can place its header just below it
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.layoutInDisplayCutoutMode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
                ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                : WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(lp);
        }
        hideSystemBars();
        bridge.addWebViewListener(new WebViewListener() {
            @Override
            public void onPageLoaded(WebView webView) {
                sendCutout();
            }
        });
        getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) -> {
            sendCutout();
            return v.onApplyWindowInsets(insets);
        });
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            hideSystemBars();
            sendCutout();
        }
    }

    // Full screen: hide the status and navigation bars; a swipe from the edge shows them for a moment
    private void hideSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        WindowInsetsControllerCompat c = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
        c.hide(WindowInsetsCompat.Type.systemBars());
        c.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
    }

    // Tells the page how tall the camera cutout is, as the CSS variable --cut (in CSS pixels)
    private void sendCutout() {
        if (bridge == null || bridge.getWebView() == null) return;
        int px = 0;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowInsets wi = getWindow().getDecorView().getRootWindowInsets();
            DisplayCutout dc = wi != null ? wi.getDisplayCutout() : null;
            if (dc != null) px = dc.getSafeInsetTop();
        }
        float dp = px / getResources().getDisplayMetrics().density;
        String js = "document.documentElement.style.setProperty('--cut','" + Math.round(dp) + "px');"
            + "document.documentElement.classList.add('native')";
        bridge.getWebView().post(() -> bridge.getWebView().evaluateJavascript(js, null));
    }
}

package io.github.shahriarahi.penflick;

import android.os.Bundle;
import android.webkit.WebSettings;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // capacitor.config.json hides the status and navigation bars (SystemBars plugin).
        // "Sticky" immersive: a swipe from the screen edge shows them briefly over the
        // game, then they hide again. Without it, on Android 7-10 the first touch
        // anywhere brings both bars back for good, and the status bar covers the HUD.
        systemBars().setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);

        // The WebView zooms all text by the system font size. The HUD cancels that zoom
        // (style.css, --text-zoom) to stay inside the desk margins, but WebView's default
        // 8px minimum clamps the divided sizes first, so at 200% nothing drops below 16px.
        // At the default font size this changes nothing: the page's smallest text is 9px.
        if (getBridge() != null) { // null when the device has no WebView at all
            WebSettings settings = getBridge().getWebView().getSettings();
            settings.setMinimumFontSize(1);
            settings.setMinimumLogicalFontSize(1);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        // Android 7-10 can drop the hidden state when another window (a dialog, the
        // notification shade) takes focus, so hide the bars again on return.
        if (hasFocus) systemBars().hide(WindowInsetsCompat.Type.systemBars());
    }

    private WindowInsetsControllerCompat systemBars() {
        return WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
    }
}

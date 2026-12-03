package ir.barin.kids;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.JavascriptInterface;
import android.app.AlertDialog;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private boolean ttsReady = false;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setSystemUiVisibility(
            5894 | 1024 | 512 | 4096
        );
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("fa", "IR"));
                ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                           result != TextToSpeech.LANG_NOT_SUPPORTED;
            }
        });
        web = new WebView(this);
        web.setWebViewClient(new WebViewClient());
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(new VoiceBridge(), "AndroidVoice");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private class VoiceBridge {
        @JavascriptInterface public void speak(String text) {
            runOnUiThread(() -> {
                if (tts != null && ttsReady)
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "barin-kids");
            });
        }
        @JavascriptInterface public boolean isPersianVoiceReady() { return ttsReady; }
        @JavascriptInterface public void exit() { runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this).setMessage("از بازی خارج می‌شوید؟").setPositiveButton("خروج", (d,w) -> finish()).setNegativeButton("ادامه", null).show()); }
    }

    @Override public void onBackPressed() {
        new AlertDialog.Builder(this).setMessage("می‌خواهی از بازی خارج شوی؟").setPositiveButton("خروج", (d,w) -> finish()).setNegativeButton("ادامه بازی", null).show();
    }

    @Override public void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (web != null) web.destroy();
        super.onDestroy();
    }
}

package ir.barin.kids;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.util.Locale;

public class MainActivity extends Activity {
    private WebView web;
    private TextToSpeech tts;
    private volatile boolean ttsReady = false;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(5894 | 1024 | 512 | 4096);
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(new Locale("fa", "IR"));
                ttsReady = result >= TextToSpeech.LANG_AVAILABLE;
                if (ttsReady) { tts.setSpeechRate(0.82f); tts.setPitch(1.08f); }
            }
        });
        web = new WebView(this);
        web.setWebViewClient(new WebViewClient());
        web.setWebChromeClient(new WebChromeClient());
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setMediaPlaybackRequiresUserGesture(false);
        web.addJavascriptInterface(new VoiceBridge(), "AndroidVoice");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private class VoiceBridge {
        @JavascriptInterface public boolean isPersianVoiceReady() { return ttsReady; }
        @JavascriptInterface public void speak(String text) {
            if (text == null || text.trim().isEmpty()) return;
            runOnUiThread(() -> {
                if (tts != null && ttsReady)
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mashin-kalame-saz");
            });
        }
        @JavascriptInterface public void openVoiceSettings() {
            runOnUiThread(() -> {
                try { startActivity(new Intent("com.android.settings.TTS_SETTINGS")); }
                catch (Exception e) { new AlertDialog.Builder(MainActivity.this).setMessage("از تنظیمات گوشی، بخش تبدیل متن به گفتار را باز کن و صدای فارسی را نصب کن.").setPositiveButton("باشه", null).show(); }
            });
        }
        @JavascriptInterface public void exit() {
            runOnUiThread(() -> new AlertDialog.Builder(MainActivity.this)
                .setMessage("از بازی خارج می‌شوی؟")
                .setPositiveButton("خروج", (d, w) -> finish())
                .setNegativeButton("ادامه", null).show());
        }
    }

    @Override public void onBackPressed() {
        new AlertDialog.Builder(this).setMessage("می‌خواهی از بازی خارج شوی؟")
            .setPositiveButton("خروج", (d, w) -> finish())
            .setNegativeButton("ادامه بازی", null).show();
    }
    @Override public void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        if (web != null) web.destroy();
        super.onDestroy();
    }
}

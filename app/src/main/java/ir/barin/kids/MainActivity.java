package ir.barin.kids;
import android.app.Activity;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.view.View;
import java.util.Locale;
public class MainActivity extends Activity {
  private TextToSpeech tts;
  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    tts = new TextToSpeech(this, status -> { if(status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("fa","IR")); });
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
    WebView w = new WebView(this);
    WebSettings s = w.getSettings(); s.setJavaScriptEnabled(true); s.setDomStorageEnabled(true);
    w.addJavascriptInterface(new Object() {
      @JavascriptInterface public void speak(String text) {
        if (tts != null) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "barin-kids-voice");
      }
    }, "Android");
    w.setWebChromeClient(new WebChromeClient());
    w.loadUrl("file:///android_asset/index.html");
    setContentView(w);
  }
  @Override protected void onDestroy() { if(tts != null) { tts.stop(); tts.shutdown(); } super.onDestroy(); }
}

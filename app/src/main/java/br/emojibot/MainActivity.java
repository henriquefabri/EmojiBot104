package br.emojibot;
import android.app.Activity; import android.os.Bundle; import android.content.Intent; import android.provider.Settings; import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(32,64,32,32); TextView t=new TextView(this); t.setText("EmojiBot 104 — protótipo\nAtive o serviço de acessibilidade. Abra o jogo com a raposa e toque em INICIAR na bolha. Toque novamente para parar. A contagem é estimada, não é o placar oficial."); l.addView(t); Button a=new Button(this); a.setText("Abrir acessibilidade"); a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); l.addView(a); setContentView(l); }
}
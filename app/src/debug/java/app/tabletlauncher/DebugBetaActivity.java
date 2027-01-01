package app.tabletlauncher;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

/** Debug-only launcher entry used by instrumented drag, folder and launch tests. */
public class DebugBetaActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView view = new TextView(this);
        view.setText("Demo Beta");
        view.setTextSize(28f);
        view.setGravity(Gravity.CENTER);
        setContentView(view);
    }
}

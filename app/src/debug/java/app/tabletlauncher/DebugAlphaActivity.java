package app.tabletlauncher;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.TextView;

/** Debug-only launcher entry used by instrumented drag, folder and launch tests. */
public class DebugAlphaActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TextView view = new TextView(this);
        view.setText("Demo Alpha");
        view.setTextSize(28f);
        view.setGravity(Gravity.CENTER);
        setContentView(view);
    }
}

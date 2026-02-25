package com.example.hello;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;

/**
 * Hello World activity.
 *
 * When run via ActivityThread on dalvikvm64 / OHOS ART it prints:
 *   I/TextView: setText: "Hello, OpenHarmony!"
 * to stdout (Phase 3b) and later to the OHOS HiLog (Phase 3c).
 */
public class MainActivity extends Activity {

    private static final String TAG = "MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.i(TAG, "Hello from ART on OHOS!");

        TextView tv = new TextView(this);
        tv.setTextSize(24f);
        tv.setText("Hello, OpenHarmony!");

        setContentView(tv);
    }
}

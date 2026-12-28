package com.mylejia.launcher.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

/**
 * Compatibility bridge for the vendor HOME key target.
 * <p>
 * The TV's PhoneWindowManager launches this component explicitly when HOME is pressed.
 * This activity has no UI; it immediately brings Aerial to the foreground and finishes.
 */
public class DesktopActivity extends Activity {
    private static final String AERIAL_PACKAGE = "app.orchard.tv";
    private static final String AERIAL_ACTIVITY = "app.orchard.tv.MainActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Intent launch = getPackageManager().getLaunchIntentForPackage(AERIAL_PACKAGE);
        if (launch == null) {
            launch = new Intent();
            launch.setClassName(AERIAL_PACKAGE, AERIAL_ACTIVITY);
        }
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                | Intent.FLAG_ACTIVITY_CLEAR_TOP
                | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        try {
            startActivity(launch);
        } catch (RuntimeException ignored) {
            // Nothing else to do: finish so HOME never leaves a blank activity.
        }
        finish();
    }
}

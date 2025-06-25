package com.jb.ageofclicking;

import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    
    private static final String TAG = "MAIN_ACTIVITY";

    // TODO: Work still appears to be happening on the main thread causing the application to crash. Need to move entire service onto background thread?
    // TODO: May need to pass the getApplicationContext() to the constructor.
    // TODO: I think I need to start the service from the thread's constructor
    private ClickerThread clickerThread = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(TAG, "Creating main view");

        // Stop app when we find the special EXIT flag
        if (getIntent().getBooleanExtra("EXIT", false)) {
            finish();
        }
        if (clickerThread == null) {
            clickerThread = new ClickerThread(this);
        }

        // Load start menu
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Request permissions needed to draw over other apps
        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivityForResult(intent, 1234);
        }

        // Request accessibility permissions
        try {
            if (Settings.Secure.getInt(getContentResolver(), Settings.Secure.ACCESSIBILITY_ENABLED) == 0) {
                Intent openSettings = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
                openSettings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_HISTORY);
                startActivity(openSettings);
            }
        }
        catch (Settings.SettingNotFoundException e) {
            Log.e(TAG, "Unable to find accessibility setting");
        }
        Log.i(TAG, "Main view has been created");
    }

    public void start(View view) {
        if (Settings.canDrawOverlays(this)) {
            Log.i(TAG, "Start button has been clicked");
            if (!clickerThread.hasStarted()) {
                clickerThread.start();
            }
        }
    }

}
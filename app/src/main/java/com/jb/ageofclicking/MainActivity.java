package com.jb.ageofclicking;

import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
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
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {
    
    private static final String TAG = "MAIN_ACTIVITY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.i(TAG, "Creating main view");

        // Load start menu
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Create the scrolling strategy description views
        StrategyDescriptionAdapter strategyDescriptionAdapter = new StrategyDescriptionAdapter(StrategyDescriptionLibrary.library);
        RecyclerView recyclerView = findViewById(R.id.strategyRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(strategyDescriptionAdapter);

        // Something else?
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
            startActivity(intent);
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

    /**
     * Called when the start button on the main activity is clicked.
     * Launches the clicker service.
     *
     * @param view Not used but required by the onClick listener
     */
    public void start(View view) {
        if (Settings.canDrawOverlays(this)) {
            Log.i(TAG, "Start button has been clicked");
            Intent intent = new Intent(this, ClickerService.class);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            }
            else {
                startService(intent);
            }
        }
    }

    /**
     * Launches the pop up to ask the user if they want to start screen recording.
     *
     * @param view
     */
    public void launchScreenRecorderPopup(View view) {
        MediaProjectionManager mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        Intent intent = mediaProjectionManager.createScreenCaptureIntent();
        startActivityForResult(intent, Constants.SCREEN_CAPTURE_REQUEST);
    }

    /**
     * Handles the result of the screen capture permission request.
     * Starts the <code>ClickerMediaProjection</code> Service if the request
     * was successful.
     *
     * @param requestCode the request code passed to {@code startActivityForResult}
     * @param resultCode  the result code returned by the screen capture activity
     * @param data        the intent holding the screen capture token, passed on to the service
     */
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == Constants.SCREEN_CAPTURE_REQUEST && resultCode == RESULT_OK) {
            Log.i(TAG, "Screen capture request was successful. Launching service");
            
            // Launches the service to handle screen recording
            Intent intent = new Intent(this, ClickerMediaProjectionService.class);
            intent.putExtra("resultCode", resultCode);
            intent.putExtra("data", data);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                startForegroundService(intent);
            }
            else {
                startService(intent);
            }
        }
    }

}
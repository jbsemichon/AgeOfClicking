package com.jb.ageofclicking;

import android.accessibilityservice.AccessibilityService;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.app.NotificationCompat;

import com.jb.ageofclicking.Strategies.BasicStrategy;
import com.jb.ageofclicking.Strategies.DungeonFarmStrategy;

import java.util.Timer;
import java.util.TimerTask;

public class ClickerService extends AccessibilityService implements Constants {

    private static final String TAG = "CLICKER_SERVICE";

    private static final Boolean OREO_OR_AFTER = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;

    // Pick the right window-type
    private static final int SERVICE_TYPE = OREO_OR_AFTER ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
    private static final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        Constants.CLICKER_OVERLAY_HEIGHT_PX,
        SERVICE_TYPE,
        // Ensure touches outside still go to underlying app
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    );

    private boolean isRunning = false;

    private int strategyCount = 0;
    
    private View overlay;
    private WindowManager windowManager;
    private SharedPreferences sharedPreferences;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        return;
    }

    @Override
    public void onInterrupt() {
        Log.e(TAG, "Clicker action was interrupted");
    }

    @Override
    public void onServiceConnected() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "Creating clicker service");
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = LayoutInflater.from(this).inflate(R.layout.service_clicker, null);
        this.sharedPreferences = getApplicationContext().getSharedPreferences(SHARED_STORE_NAME, Context.MODE_PRIVATE);
        // Set overlay's position otherwise it won't appear in the correct place
        params.gravity = Gravity.TOP | Gravity.START;

        // Event listeners to start / stop automatic clicking
        Button repeatStrategyButton = overlay.findViewById(R.id.startRepeatStrategy);
        repeatStrategyButton.setOnClickListener(this::startRepeatClicker);
//
//        Button heroStrategyButton = overlay.findViewById(R.id.startHeroStrategy);
//        heroStrategyButton.setOnClickListener(this::startHeroStrategy);

        Button startClickerButton = overlay.findViewById(R.id.startDungeonStrategy);
        startClickerButton.setOnClickListener(this::startDungeonStrategy);

        Button stopClickerButton = overlay.findViewById(R.id.stopClicker);
        stopClickerButton.setOnClickListener(this::stopClicker);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        windowManager.addView(overlay, params);
        if (OREO_OR_AFTER) {
            // Since we support Oreo+, we have to call startForeground() to promote service to the foreground
            NotificationChannel channel = new NotificationChannel(CLICKER_CHANNEL_ID, "Clicker Channel", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
            Notification clickerNotification = new NotificationCompat.Builder(getApplicationContext(), CLICKER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Age of Clicking")
                .setContentText("Auto clicker in progress")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();

            startForeground(ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE, clickerNotification);
        }
        Log.i(TAG, "Starting clicker service");
        return START_NOT_STICKY;
    }

    /**
     * Called when the clicker's stop button is clicked.
     * Closes the clicker service and returns to the main activity.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void stopClicker(View view) {
        isRunning = false;
        if (overlay != null) {
            windowManager.removeView(overlay);
        }

        // Stop the foreground notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        }
        else {
            stopForeground(true);
        }

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

//    /**
//     * Called when the clicker's start button is clicked.
//     * Launches the chosen strategy.
//     *
//     * @param view Not used but required by the onClick listener.
//     */
//    public void startClicker(View view) {
//        Log.i(TAG, "Strategy running");
//        isRunning = true;
//        basicGameStrategy();
//    }
//
    /**
     * Called when the clicker's start button is clicked.
     * Launches the chosen repeat strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startRepeatClicker(View view) {
        Log.i(TAG, "Starting repeat strategy");
        BasicStrategy strategy = new BasicStrategy(this, this.sharedPreferences);
        new Timer().schedule(
            new TimerTask() {
                @Override
                public void run() {
                    strategy.run();
                }
            },
            1000L
        );
    }
//
//    /**
//     * Called when the clicker's start hero button is clicked.
//     * Launches the hero only strategy.
//     *
//     * @param view Not used but required by the onClick listener.
//     */
//    public void startHeroStrategy(View view) {
//        Log.i(TAG, "Starting hero strategy");
//        isRunning = true;
//        onlyUseHeroStrategy();
//    }

    /**
     * Called when the clicker's start dungeon button is clicked.
     * Launches the farming legends dungeon strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startDungeonStrategy(View view) {
        Log.i(TAG, "Starting dungeon strategy");
        DungeonFarmStrategy strategy = new DungeonFarmStrategy(this, this.sharedPreferences);
        new Timer().schedule(
            new TimerTask() {
                @Override
                public void run() {
                    strategy.run();
                }
            },
            1000L
        );
    }

    public void updateTextField(final int fieldId, final String newText) {
        Log.i(TAG, "Updating field " + fieldId + " with text: " + newText);
        overlay.post(() -> {
            final TextView fieldValue = overlay.findViewById(fieldId);
            fieldValue.setText(newText);
        });
    }

}
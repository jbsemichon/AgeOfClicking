package com.jb.ageofclicking;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;

import androidx.core.app.NotificationCompat;

import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.Thread;

public class ClickerService extends AccessibilityService implements Constants {

    private static final String TAG = "CLICKER_SERVICE";

    private static final Boolean OREO_OR_AFTER = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;

    // Pick the right window-type
    private static final int SERVICE_TYPE = OREO_OR_AFTER ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
    private static final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        SERVICE_TYPE,
        // Ensure touches outside still go to underlying app
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    );

    private View overlay;
    private WindowManager windowManager;
    private final AtomicBoolean runThread = new AtomicBoolean(false);

    // TODO: Work still appears to be happening on the main thread causing the application to crash. Need to move entire service onto background thread?
    private final Runnable clickerRunnable = new Runnable() {
        @Override
        public void run() {
            while(runThread.get()) {
                Log.i("THREAD", "Running strategy");
                basicGameStrategy();
            }
        }
    };

    private final Thread clickerThread = new Thread(clickerRunnable);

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
        Log.i(TAG, "Creating clicker");
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = LayoutInflater.from(this).inflate(R.layout.activity_clicker, null);

//        // Initial position, gravity, etc.
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 300;
        params.y = 850;

        // Event listeners to start / stop automatic clicking
        Button startClickerButton = overlay.findViewById(R.id.startClicker);
        startClickerButton.setOnClickListener(this::startClicker);

        Button stopClickerButton = overlay.findViewById(R.id.stopClicker);
        stopClickerButton.setOnClickListener(this::stopClicker);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        // If you target O+, you must call startForeground() here
        windowManager.addView(overlay, params);
//        if (OREO_OR_AFTER) {
//            NotificationChannel channel = new NotificationChannel(CLICKER_THREAD_CHANNEL_ID, "Clicker Channel", NotificationManager.IMPORTANCE_DEFAULT);
//            NotificationManager notificationManager = getSystemService(NotificationManager.class);
//            notificationManager.createNotificationChannel(channel);
//        }
//        Notification threadNotification = new NotificationCompat.Builder(getApplicationContext(), CLICKER_THREAD_CHANNEL_ID)
//            .setSmallIcon(R.drawable.ic_launcher_foreground)
//            .setContentTitle("Age of Clicking")
//            .setContentText("Auto clicker in progress")
//            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
//            .build();
//
//        startForeground(ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE, threadNotification);
        clickerThread.start();
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        runThread.set(false);
        if (overlay != null) {
            windowManager.removeView(overlay);
        }
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("EXIT", true);
        startActivity(intent);
    }

    public void stopClicker(View view) {
        this.onDestroy();
    }

    public void startClicker(View view) {
        Log.i(TAG, "Thread running before: " + runThread.toString());
        runThread.set(true);
        Log.i(TAG, "Thread running after: " + runThread.toString());
    }

    private void basicGameStrategy() {
        beginGame();
        new Timer().schedule(
            new TimerTask() {
                @Override
                public void run() {
                    clickThirdSkill();
                    spawnHero();
                    endGame();
                }
            },
            60 * 1000
        );
        Log.i(TAG, "Finished basic game strategy");
    }

    private void beginGame() {
        tap(Coordinates.START_GAME_BUTTON_X, Coordinates.START_GAME_BUTTON_Y);
    }

    private void endGame() {
        tap(Coordinates.END_GAME_BUTTON_X, Coordinates.END_GAME_BUTTON_Y);
    }

    private void clickFirstSkill() {
        tap(Coordinates.SKILL_1_X, Coordinates.SKILL_1_Y);
    }

    private void clickSecondSkill() {
        tap(Coordinates.SKILL_2_X, Coordinates.SKILL_2_Y);
    }

    private void clickThirdSkill() {
        tap(Coordinates.SKILL_3_X, Coordinates.SKILL_3_Y);
    }

    private void spawnHero() {
        tap(Coordinates.SPAWN_HERO_X, Coordinates.SPAWN_HERO_Y);
    }

    private void tap(float x, float y) {
        Path tapPath = new Path();
        tapPath.moveTo(x, y);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(tapPath, TAP_DELAY, TAP_DURATION));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Tap gesture succeeded: " + result);
    }

    private void swipe() {
        Path swipePath = new Path();
        swipePath.moveTo(1080, 1200);
        swipePath.lineTo(600, 1200);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(swipePath, 1000, 500));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Swipe gesture succeeded: " + result);
    }

}
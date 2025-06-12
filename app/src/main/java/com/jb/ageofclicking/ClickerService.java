package com.jb.ageofclicking;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;

public class ClickerService extends AccessibilityService {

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
//        params.gravity = Gravity.TOP | Gravity.START;
//        params.x = 100;
//        params.y = 200;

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
        return START_NOT_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (overlay != null) {
            windowManager.removeView(overlay);
        }
        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        intent.putExtra("EXIT", true);
        startActivity(intent);
    }

    public void startClicker(View view) {
        tap(500, 1000, 500);
        swipe();
    }

    public void stopClicker(View view) {
        Log.i("INFO", "Stopping clicker");
        this.onDestroy();
    }

    public void tap(float x, float y, long duration) {
        Path tapPath = new Path();
        tapPath.moveTo(x, y);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(tapPath, 1000, duration));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Tap gesture succeeded: " + result);
    }

    public void swipe() {
        Path swipePath = new Path();
        swipePath.moveTo(1080, 1200);
        swipePath.lineTo(600, 1200);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(swipePath, 1000, 500));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Swipe gesture succeeded: " + result);

    }

}
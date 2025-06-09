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
//        String packageName = event.getPackageName().toString();
//        PackageManager packageManager = this.getPackageManager();
//        try {
//            ApplicationInfo applicationInfo = packageManager.getApplicationInfo(packageName, 0);
//            CharSequence applicationLabel = packageManager.getApplicationLabel(applicationInfo);
//            Log.e(TAG, "App name: " + applicationLabel );
//        }
//        catch (PackageManager.NameNotFoundException e) {
//            Log.e(TAG, "Error creating accessibility service");
//            throw new RuntimeException(e);
//        }
    }

    @Override
    public void onInterrupt() {
        Log.e(TAG, "Clicker action was interrupted");
    }

    @Override
    public void onServiceConnected() {
        super.onServiceConnected();
        Log.i(TAG, "#######################################################");
        Log.i(TAG, "Accessibility connected properly");
        Log.i(TAG, "#######################################################");
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = LayoutInflater.from(this).inflate(R.layout.activity_clicker, null);

//        // Initial position, gravity, etc.
//        params.gravity = Gravity.TOP | Gravity.START;
//        params.x = 100;
//        params.y = 200;

        windowManager.addView(overlay, params);


        // Event listeners to start / stop automatic clicking
        Button startClickerButton = overlay.findViewById(R.id.startClicker);
        startClickerButton.setOnClickListener(this::startClicker);

        Button stopClickerButton = overlay.findViewById(R.id.stopClicker);
        stopClickerButton.setOnClickListener(this::stopClicker);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        // If you target O+, you must call startForeground() here
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (overlay != null) {
            windowManager.removeView(overlay);
        }
    }

    public void startClicker(View view) {
        Log.i("INFO", "Starting clicker");
        tap(500, 1000, 500);
        swipe();
    }

    public void stopClicker(View view) {
        Log.i("INFO", "Stopping clicker");
    }

    public void tap(float x, float y, long duration) {
        Path tapPath = new Path();
        tapPath.moveTo(x, y);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(tapPath, 1000, duration));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Gesture succeeded: " + result);
    }

    public void swipe() {
        Path swipePath = new Path();
        swipePath.moveTo(1080, 1200);
        swipePath.lineTo(600, 1200);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(swipePath, 1000, 500));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Gesture succeeded: " + result);

    }

}
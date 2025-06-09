package com.jb.ageofclicking;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.graphics.Path;
import android.view.accessibility.AccessibilityEvent;

public class Clicker extends AccessibilityService {

    private static final String TAG = "CLICKER";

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

    public void startClicker(View view) {
        Log.i("INFO", "Starting clicker");
        tap(50, 50, 1000);
        return;
    }

    public void stopClicker(View view) {
        Log.i("INFO", "Stopping clicker");
        return;
    }

    public void tap(float x, float y, long duration) {
        Log.i(TAG, "Simulating tap");
        Path tapPath = new Path();
        tapPath.moveTo(x, y);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(tapPath, 0, duration));
        this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Tap Simulated");
    }

}


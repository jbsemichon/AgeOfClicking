package com.jb.ageofclicking;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

public class ClickerService extends Service {

    // Pick the right window-type
    private static final int SERVICE_TYPE = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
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

    private Clicker clicker = new Clicker();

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
        startClickerButton.setOnClickListener(view -> clicker.startClicker(view));

        Button stopClickerButton = overlay.findViewById(R.id.stopClicker);
        stopClickerButton.setOnClickListener(view -> clicker.stopClicker(view));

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

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

}
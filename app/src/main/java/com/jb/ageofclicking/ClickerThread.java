package com.jb.ageofclicking;

import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;

public class ClickerThread extends Thread {

    private static String TAG = "CLICKER_THREAD";

    private final static AtomicBoolean isStrategyRunning = new AtomicBoolean(false);

    private final AtomicBoolean hasStarted = new AtomicBoolean(false);

    private final Context context;

    public ClickerThread(Context context) {
        super();
        this.context = context;
        this.setName(TAG);
    }

    @Override
    public void run() {
        Log.i(TAG, "Started to run");
        hasStarted.set(true);
        Intent intent = new Intent(context, ClickerService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(intent);
        }
        else {
            context.startService(intent);
        }
        Log.i(TAG, "Started the clicker service");
        while (true) {
            while(isStrategyRunning.get()) {
                Log.i(TAG, "Running strategy");
                try {
                    Thread.sleep(2000);
                }
                catch(InterruptedException e ) {
                    Log.e(TAG, "Error when sleeping");
                }
            }
        }
    }

    public boolean hasStarted() {
        return hasStarted.get();
    }

    public static boolean isStrategyRunning() {
        return isStrategyRunning.get();
    }

    public static void startStrategy() {
        isStrategyRunning.set(true);
    }

    public static void stopStrategy() {
        isStrategyRunning.set(false);
    }

}

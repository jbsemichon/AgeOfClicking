package com.jb.ageofclicking;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

public class ClickerService extends AccessibilityService implements Constants {

    private static final String TAG = "CLICKER_SERVICE";

    private static final Boolean OREO_OR_AFTER = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;

    // Pick the right window-type
    private static final int SERVICE_TYPE = OREO_OR_AFTER ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;
    private static final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        Constants.CLICKER_OVERLAY_HEIGHT_PX,
        SERVICE_TYPE,
        // Ensure touches outside still go to underlying app
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    );

    private boolean isRunning = false;
    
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
        Log.i(TAG, "Creating clicker service");
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = LayoutInflater.from(this).inflate(R.layout.service_clicker, null);

        // Set overlay's position otherwise it won't appear in the correct place
        params.gravity = Gravity.TOP | Gravity.START;

        // Event listeners to start / stop automatic clicking
        Button startClickerButton = overlay.findViewById(R.id.startBasicStrategy);
        startClickerButton.setOnClickListener(this::startClicker);

        Button repeatStrategyButton = overlay.findViewById(R.id.startRepeatStrategy);
        repeatStrategyButton.setOnClickListener(this::startRepeatClicker);

        Button stopClickerButton = overlay.findViewById(R.id.stopClicker);
        stopClickerButton.setOnClickListener(this::stopClicker);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        windowManager.addView(overlay, params);
        if (OREO_OR_AFTER) {
            // Since we support Oreo+, we have to call startForeground() otherwise app crashes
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

    /**
     * Called when the clicker's stop button is clicked.
     * Closes the clicker service and returns to the main activity.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void stopClicker(View view) {
        isRunning = false;
        this.onDestroy();
    }

    /**
     * Called when the clicker's start button is clicked.
     * Launches the chosen strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startClicker(View view) {
        Log.i(TAG, "Strategy running");
        isRunning = true;
        runStrategy(this::basicGameStrategy);
    }

    /**
     * Called when the clicker's start button is clicked.
     * Launches the chosen repeat strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startRepeatClicker(View view) {
        Log.i(TAG, "Strategy running");
        isRunning = true;
        runStrategy(this::autoDetectFinalWaveStrategy);
    }

    /**
     * Simplest strategy which waits for all waves to have ended
     * before using the third skill and hero to win the game.
     * Then closes the game and returns to the previous battle.
     * Relies on push skill being in third slot and no additional
     * screen being displayed after game has ended.
     */
    private void basicGameStrategy() {
        beginGame();
        scheduleSteps(new CallableFunction[] { this::clickThirdSkill, this::spawnHero }, Constants.GAME_DURATION);
        scheduleSteps(new CallableFunction[] { this::endGame }, Constants.GAME_DURATION + 12);
        scheduleSteps(new CallableFunction[] { this::clickToPreviousBattle}, Constants.GAME_DURATION + 14);
    }

    /**
     * Waits for the basic game duration before using the third skill
     * and launching the hero. Will auto detect when the game has ended
     * before closing it and returning to the previous battle.
     * Relies on push skill being in third slot and no additional
     * screen being displayed after game has ended.
     */
    private void autoDetectEndStrategy() {
        beginGame();
        scheduleSteps(new CallableFunction[] {
            this::clickThirdSkill,
            this::spawnHero,
            this::detectGameEnd,
            this::endGame,
            this::clickToPreviousBattle,
            () -> runStrategy(this::autoDetectEndStrategy)
        }, Constants.GAME_DURATION);
    }

    /**
     * Auto detects when the final wave is being launched before
     * using the third skill and spawning the hero.
     * Relies on push skill being in third slot and no additional
     * screen being displayed after game has ended.
     */
    private void autoDetectFinalWaveStrategy() {
        beginGame();
        scheduleSteps(new CallableFunction[] {
            this::detectFinalWave,
            this::clickThirdSkill,
            this::spawnHero,
            this::detectGameEnd,
            this::endGame,
            this::clickToPreviousBattle,
            () -> runStrategy(this::autoDetectFinalWaveStrategy)
        }, 5);
    }

    /**
     * Checks if a strategy should be run and then execute is.
     *
     * @param strategy The strategy to execute repeatedly.
     */
    private void runStrategy(CallableFunction strategy) {
        if (!isRunning) {
            return;
        }
        strategy.runAction();
    }

    /**
     * Schedule the given steps to be executed in turn in the future.
     *
     * @param steps Steps to be executed.
     * @param delay Delay before the first step is executed in seconds.
     */
    private void scheduleSteps(CallableFunction[] steps, int delay) {
        new Timer().schedule(
            new TimerTask() {
                @Override
                public void run() {
                for (int i = 0; i < steps.length; i++) {
                    try {
                        steps[i].runAction();
                        Thread.sleep(Constants.DELAY_BETWEEN_STEPS);
                    }
                    catch (Exception e) {
                        Log.i(TAG, "Error executing step: " + i + " of strategy.", e);
                    }
                }
                }
            },
            delay * 1000L
        );
    }

    private void beginGame() {
        tap(Coordinates.START_GAME_BUTTON_X, Coordinates.START_GAME_BUTTON_Y);
    }

    private void endGame() {
        tap(Coordinates.END_GAME_BUTTON_X, Coordinates.END_GAME_BUTTON_Y);
    }

    /**
     * Uses the media projection to detect when the game has ended.
     * Will only return when it detects the game has ended.
     */
    private void detectGameEnd() {
        while (!readPixel(SHARED_STORAGE_PIXEL_KEY_END_GAME).equals(CLOSE_BUTTON_COLOUR));
    }

    /**
     * Uses the media projection to detect when the final wave has started.
     * Will only return when it detects the third wave has started.
     */
    private void detectFinalWave() {
        while (!readPixel(SHARED_STORAGE_PIXEL_KEY_WAVE_ANNOUNCEMENT).equals(FINAL_WAVE_COLOUR));
    }

    /**
     * Uses the media projection to detect when a wave has started.
     * Only returns when the given number of waves have been detected
     * leaving the base.
     *
     * Issue with this method is the screen shakes when damage is dealt
     * therefore it is not reliable beccause the light gate will be
     * broken even when no wave is present and get's stuck because it
     * never detects it closing. Would need to use freeze skill in
     * second slot to make temporarily reliable.
     *
     * @param waveCount Number of waves to detect.
     */
    private void detectWave(int waveCount) {
        final LightGate waveGate = new LightGate(getApplicationContext());
        for (int i = 0; i < waveCount; i++) {
            while(!waveGate.isGateBroken());
            while(waveGate.isGateBroken());
            Log.i(TAG, "Wave " + i + " has left the base");
        }
    }

    /**
     * Reads the pixel stored in the shared storage under the given key.
     * Returns #000000 if the key is invalid or it has no value.
     *
     * @param key Key associated with the pixel value to read.
     * @return String representing the given pixel's colour if the key is valid.
     * #000000 otherwise.
     */
    private String readPixel(String key) {
        SharedPreferences sharedPrefs = getApplicationContext().getSharedPreferences(SHARED_STORE_NAME, Context.MODE_PRIVATE);
        return sharedPrefs.getString(key, "#000000");
    }

    private void clickToPreviousBattle() {
        tap(Coordinates.PREVIOUS_BATTLE_X, Coordinates.PREVIOUS_BATTLE_Y);
    }

    private void clickToNextBattle() {
        tap(Coordinates.NEXT_BATTLE_X, Coordinates.NEXT_BATTLE_Y);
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
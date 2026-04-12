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
import android.widget.TextView;

import androidx.core.app.NotificationCompat;

import java.util.Date;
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
    private final StategySteps steps;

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
        Button repeatStrategyButton = overlay.findViewById(R.id.startRepeatStrategy);
        repeatStrategyButton.setOnClickListener(this::startRepeatClicker);

        Button heroStrategyButton = overlay.findViewById(R.id.startHeroStrategy);
        heroStrategyButton.setOnClickListener(this::startHeroStrategy);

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

    /**
     * Called when the clicker's start button is clicked.
     * Launches the chosen strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startClicker(View view) {
        Log.i(TAG, "Strategy running");
        isRunning = true;
        basicGameStrategy();
    }

    /**
     * Called when the clicker's start button is clicked.
     * Launches the chosen repeat strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startRepeatClicker(View view) {
        Log.i(TAG, "Starting repeat strategy");
        isRunning = true;
        autoDetectEndStrategy();
    }

    /**
     * Called when the clicker's start hero button is clicked.
     * Launches the hero only strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startHeroStrategy(View view) {
        Log.i(TAG, "Starting hero strategy");
        isRunning = true;
        onlyUseHeroStrategy();
    }

    /**
     * Called when the clicker's start dungeon button is clicked.
     * Launches the farming legends dungeon strategy.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void startDungeonStrategy(View view) {
        Log.i(TAG, "Starting dungeon strategy");
        isRunning = true;
        strategyCount = 0;
        updateStrategyCountTextField(strategyCount);
        farmLegendsDungeonStrategy();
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
     * and launching the hero. Will auto-detect when the game has ended
     * before closing it and returning to the previous battle.
     * Relies on push skill being in third slot and no additional
     * screen being displayed after game has ended.
     */
    private void autoDetectEndStrategy() {
        beginGame();
        scheduleSteps(new CallableFunction[] {
            this::clickThirdSkill,
            this::spawnHero,
            this::detectGameEndFullScreen,
            this::clickToPreviousBattle,
            this::autoDetectEndStrategy
        }, Constants.GAME_DURATION);
    }

    /**
     * Auto-detects when the final wave is being launched before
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
            this::detectGameEndPixel,
            this::endGame,
            this::clickToPreviousBattle,
            this::autoDetectFinalWaveStrategy
        }, 5);
    }

    /**
     * Waits for around half of the game duration before
     * spawning the hero and waiting for the game to end.
     */
    private void onlyUseHeroStrategy() {
        beginGame();
        scheduleSteps(new CallableFunction[] {
            this::spawnHero,
            this::detectGameEndPixel,
            this::endGame,
            this::clickToPreviousBattle,
            this::onlyUseHeroStrategy
        }, Constants.GAME_DURATION / 2);
    }

    /**
     * Navigates to the Legends dungeon and continuously enters it,
     * waits for the wave to reach a certain point before using the third
     * skill to clear all enemies. Then leaves the game and repeats.
     * Assumes the third skill can kill enemies on its own. Best to put
     * push skill there.
     * Used to farm skulls when the push skill can kill all but one enemy
     * types so many enemies can be killed quickly without completing the
     * dungeon.
     */
    private void farmLegendsDungeonStrategy() {
        clickToDungeonsMenu();
        clickOnLegendsDungeon();
        farmLegendsDungeonStrategyStepsLoop();
    }

    /**
     * Since the hero farming strategy has some initialisation steps,
     * it can't be executed in a loop. Therefore, group the repeatable steps here.
     */
    private void farmLegendsDungeonStrategyStepsLoop() {
        scheduleSteps(new CallableFunction[] {
            this::startDungeon,
            this::detectWaveCrest,
            this::clickThirdSkill,
            this::leaveBattle,
            this::farmLegendsDungeonStrategyStepsLoop
        }, 1);
    }

    /**
     * Uses the media projection to detect when the game has ended.
     * Will only return when it detects the game has ended.
     */
    private void detectGameEndPixel() {
        updateStepTextField("Detecting the end game pixel");
        while (!readPixelFromSharedStorage(SHARED_STORAGE_PIXEL_KEY_END_GAME).equals(CLOSE_BUTTON_COLOUR));
    }

    /**
     * Will not return until it has found a pixel matching the close
     * button colour and clicked on it.
     */
    private void detectGameEndFullScreen() {
        updateStepTextField("Detecting end game button");
        int[] pixelLocation = findFirstPixelOfColourWithinArea(CLOSE_BUTTON_COLOUR, 400, 200, 1600, 300);
        Log.i(TAG, "Close button found at " + pixelLocation[0] + ", " + pixelLocation[1]);
        tap(pixelLocation[0], pixelLocation[1]);
    }

    /**
     * Uses the media projection to find the location of the first pixel to match the given colour
     * within a bounding box.
     * Will not return until it has found a pixel matching the given.
     *
     * @param colourToFind Colour to search for in the current screen
     * @param startX X corner of the top left corner of the box to search for pixel in
     * @param startY Y corner of the top left corner of the box to search for pixel in
     * @param rangeX Width of the bounding box to search for the pixel in
     * @param rangeY Height of the bounding box to search for the pixel in
     * @return The location of the first pixel of the given colour.
     */
    private int[] findFirstPixelOfColourWithinArea(final String colourToFind, int startX, int rangeX, int startY, int rangeY) {
        Log.d(TAG, "Searching for pixel of colour: " + colourToFind);
        updateStepTextField("Searching for a pixel");
        waitForNewImage();
        int[] pixelLocation = ClickerMediaProjection.lastImage.searchForPixelWithinRange(colourToFind, startX, rangeX, startY, rangeY);
        while (pixelLocation[0] == -1 && pixelLocation[1] == -1) {
            waitForNewImage();
            pixelLocation = ClickerMediaProjection.lastImage.searchForPixelWithinRange(colourToFind, startX, rangeX, startY, rangeY);
        }
        Log.d(TAG, "Found pixel at: (" + pixelLocation[0] + ", " + pixelLocation[1] + ")");
        return pixelLocation;
    }

    /**
     * Uses the media projection to detect when the final wave has started.
     * Will only return when it detects the third wave has started.
     */
    private void detectFinalWave() {
        updateStepTextField("Detecting final wave");
        while (!readPixelFromSharedStorage(SHARED_STORAGE_PIXEL_KEY_WAVE_ANNOUNCEMENT).equals(FINAL_WAVE_COLOUR));
    }

    /**
     * Uses the media projection to detect when a wave has started.
     * Only returns when the given number of waves have been detected
     * leaving the base.
     * Issue with this method is the screen shakes when damage is dealt
     * therefore it is not reliable because the light gate will be
     * broken even when no wave is present and gets stuck because it
     * never detects it closing. Would need to use freeze skill in
     * second slot to make temporarily reliable.
     * Uncomment code to save pixel values in media projection code
     * if you want to use again.
     *
     * @param waveCount Number of waves to detect.
     */
    private void detectPassingWave(int waveCount) {
        final LightGate waveGate = new LightGate(Coordinates.WAVE_GATE_TOP_PIXEL_X, Coordinates.WAVE_GATE_TOP_PIXEL_Y, 300);
        for (int i = 0; i < waveCount; i++) {
            while(!waveGate.isGateBroken());
            while(waveGate.isGateBroken());
            Log.i(TAG, "Wave " + i + " has left the base");
        }
    }

    /**
     * Forces a new image to be read and blocks until
     * a new one has been read.
     */
    private void waitForNewImage() {
        final long newTime = ClickerMediaProjection.forceImageRefresh();
        while (ClickerMediaProjection.getImageLastReadAt() == newTime) {
            pause(Constants.NEW_IMAGE_WAIT_DURATION);
        }
    }

    public void updateTextField(final int fieldId, final String newText) {
        Log.i(TAG, "Updating field " + String.valueOf(fieldId) + " with text: " + newText);
        overlay.post(() -> {
            final TextView fieldValue = overlay.findViewById(fieldId);
            fieldValue.setText(newText);
        });
    }

}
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
            disableSelf(); // This is the preferred way to stop an AccessibilityService
        }
        else {
            stopForeground(true);
            stopSelf();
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
     * Schedule the given steps to be executed in turn in the future.
     * Will check if the strategy should still run before each step.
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
                        if (!isRunning) {
                            return;
                        }
                        steps[i].runAction();
                        Thread.sleep(Constants.DELAY_BETWEEN_STEPS);
                    }
                    catch (Exception e) {
                        Log.i(TAG, "Error executing step: " + i + " of strategy.", e);
                    }
                }
                updateStrategyCountTextField(++strategyCount);
                }
            },
            delay * 1000L
        );
    }

    private void beginGame() {
        updateStepTextField("Starting game");
        tap(Coordinates.START_GAME_BUTTON_X, Coordinates.START_GAME_BUTTON_Y);
    }

    private void endGame() {
        updateStepTextField("Clicking on end game button");
        tap(Coordinates.END_GAME_BUTTON_X, Coordinates.END_GAME_BUTTON_Y);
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
     * Uses the media projection to detect the front of a wave at the light gate's position.
     * Only returns when the light gate has been broken.
     */
    private void detectWaveCrest() {
        updateStepTextField("Detecting wave crest");
        final LightGate waveGate = new LightGate(Coordinates.LEGENDS_GATE_TOP_PIXEL_X, Coordinates.LEGENDS_GATE_TOP_PIXEL_Y, 100);
        Log.d(TAG, "Waiting for light gate to be broken at coordinates: (" + Coordinates.LEGENDS_GATE_TOP_PIXEL_X + ", " + Coordinates.LEGENDS_GATE_TOP_PIXEL_Y + ") of size: " + 100 + "px");
        while(!waveGate.isGateBroken());
        Log.d(TAG, "Light gate broken");
    }

    /**
     * Reads the pixel stored in the shared storage under the given key.
     * Returns #000000 if the key is invalid or has no value.
     *
     * @param key Key associated with the pixel value to read.
     * @return String representing the given pixel's colour if the key is valid.
     * #000000 otherwise.
     */
    private String readPixelFromSharedStorage(String key) {
        updateStepTextField("Reading pixel from shared storage");
        SharedPreferences sharedPrefs = getApplicationContext().getSharedPreferences(SHARED_STORE_NAME, Context.MODE_PRIVATE);
        return sharedPrefs.getString(key, "#000000");
    }

    public void startUpgradingItems(View view) {
        isRunning = true;
        scheduleSteps(new CallableFunction[] {
            this::clickToHeroMenu,
            this::upgradeAllItems
        }, 1);
    }

    /**
     * Upgrades all of a hero's items.
     * First checks which groups of items are upgradeable
     * before checking which items are upgradeable within each group
     * and upgrading them in turn.
     */
    public void upgradeAllItems() {
        String pixel;
        final boolean[] canUpgrade = new boolean[Coordinates.ITEM_LOCATIONS.length];
        waitForNewImage();

        // Find all items that can be upgraded to avoid pauses later
        for (int i = 0; i < Coordinates.ITEM_LOCATIONS.length; i++) {
            pixel = ClickerMediaProjection.lastImage.readPixel(Coordinates.ITEM_LOCATIONS_UPGRADABLE[i][0], Coordinates.ITEM_LOCATIONS_UPGRADABLE[i][1]);
            canUpgrade[i] = pixel.equals(ITEM_UPGRADABLE_COLOUR);
        }

        // Upgrade all upgradable categories
        for (int i = 0; i < Coordinates.ITEM_LOCATIONS.length; i++) {
            if (!canUpgrade[i]) {
                continue;
            }

            // See all items which can be upgraded
            tapWithPause(Coordinates.ITEM_LOCATIONS[i][0], Coordinates.ITEM_LOCATIONS[i][1], Constants.ITEM_UPGRADE_PAUSE);
            waitForNewImage();
            boolean[][] upgradeableItems = new boolean[Coordinates.ITEM_PROGRESS_COORDINATES_X.length][Coordinates.ITEM_PROGRESS_COORDINATES_X[0].length];
            for (int j = 0; j < Coordinates.ITEM_PROGRESS_COORDINATES_X.length; j++) {
                if (j == 2) {
                    swipeWithPause(Coordinates.ITEM_SWIPE_START_X, Coordinates.ITEM_SWIPE_START_Y, Coordinates.ITEM_SWIPE_END_X, Coordinates.ITEM_SWIPE_END_Y, Constants.ITEM_UPGRADE_PAUSE);
                    waitForNewImage();
                }
                for (int k = 0; k < Coordinates.ITEM_PROGRESS_COORDINATES_X[j].length; k++) {
                    if (!isRunning) {
                        return;
                    }
                    pixel = ClickerMediaProjection.lastImage.readPixel(Coordinates.ITEM_PROGRESS_COORDINATES_X[j][k], Coordinates.ITEM_PROGRESS_COORDINATES_Y[j][k]);
                    upgradeableItems[j][k] = pixel.equals(ITEM_EQUIPPED_UPGRADABLE_COLOUR) || pixel.equals(ITEM_NON_EQUIPPED_UPGRADABLE_COLOUR);
                }
            }

            // Close and reopen group
            tapWithPause(Coordinates.ITEM_CLOSE_ALL_BUTTON_X, Coordinates.ITEM_CLOSE_ALL_BUTTON_Y, Constants.ITEM_UPGRADE_PAUSE);
            tapWithPause(Coordinates.ITEM_LOCATIONS[i][0], Coordinates.ITEM_LOCATIONS[i][1], Constants.ITEM_UPGRADE_PAUSE);

            // Upgrade all items in the group
            for (int j = 0; j < Coordinates.ITEM_PROGRESS_COORDINATES_X.length; j++) {
                if (j == 2) {
                    swipeWithPause(Coordinates.ITEM_SWIPE_START_X, Coordinates.ITEM_SWIPE_START_Y, Coordinates.ITEM_SWIPE_END_X, Coordinates.ITEM_SWIPE_END_Y, Constants.ITEM_UPGRADE_PAUSE);
                    waitForNewImage();
                }
                for (int k = 0; k < Coordinates.ITEM_PROGRESS_COORDINATES_X[j].length; k++) {
                    if (!isRunning) {
                        return;
                    }
                    if (upgradeableItems[j][k]) {
                        tapWithPause(Coordinates.ITEM_COORDINATES_X[j][k], Coordinates.ITEM_COORDINATES_Y[j][k], Constants.ITEM_UPGRADE_PAUSE);
                        tapWithPause(Coordinates.ITEM_UPGRADE_BUTTON_X, Coordinates.ITEM_UPGRADE_BUTTON_Y, Constants.ITEM_UPGRADE_PAUSE);
                        tapWithPause(Coordinates.ITEM_CLOSE_BUTTON_X, Coordinates.ITEM_CLOSE_BUTTON_Y, Constants.ITEM_UPGRADE_PAUSE);
                    }
                }
            }
            tapWithPause(Coordinates.ITEM_CLOSE_ALL_BUTTON_X, Coordinates.ITEM_CLOSE_ALL_BUTTON_Y, Constants.ITEM_UPGRADE_PAUSE);
        }
        isRunning = false;
        Log.i(TAG, "All items upgraded");
    }

    private void clickToPreviousBattle() {
        updateStepTextField("Going to previous battle");
        tap(Coordinates.PREVIOUS_BATTLE_X, Coordinates.PREVIOUS_BATTLE_Y);
    }

    private void clickToNextBattle() {
        updateStepTextField("Going to next battle");
        tap(Coordinates.NEXT_BATTLE_X, Coordinates.NEXT_BATTLE_Y);
    }

    private void clickFirstSkill() {
        updateStepTextField("Clicking first skill");
        tap(Coordinates.SKILL_1_X, Coordinates.SKILL_1_Y);
    }

    private void clickSecondSkill() {
        updateStepTextField("Clicking second skill");
        tap(Coordinates.SKILL_2_X, Coordinates.SKILL_2_Y);
    }

    private void clickThirdSkill() {
        updateStepTextField("Clicking third skill");
        tap(Coordinates.SKILL_3_X, Coordinates.SKILL_3_Y);
    }

    private void spawnHero() {
        updateStepTextField("Spawning hero");
        tap(Coordinates.SPAWN_HERO_X, Coordinates.SPAWN_HERO_Y);
    }

    private void clickToHeroMenu() {
        updateStepTextField("Navigating to hero menu");
        tapWithPause(Coordinates.UPGRADES_MENU_X, Coordinates.UPGRADES_MENU_Y, Constants.ITEM_UPGRADE_PAUSE);
        tapWithPause(Coordinates.HERO_MENU_X, Coordinates.HERO_MENU_Y, Constants.ITEM_UPGRADE_PAUSE);
    }

    private void clickToDungeonsMenu() {
        updateStepTextField("Going to dungeons menu");
        tapWithPause(Coordinates.DUNGEONS_MENU_X, Coordinates.DUNGEONS_MENU_Y, Constants.DELAY_BETWEEN_STEPS);
    }

    private void clickOnLegendsDungeon() {
        updateStepTextField("Clicking on legends dungeon");
        tap(Coordinates.LEGENDS_DUNGEON_X, Coordinates.LEGENDS_DUNGEON_Y);
    }

    private void startDungeon() {
        updateStepTextField("Starting dungeon");
        tapWithPause(Coordinates.START_DUNGEON_BUTTON_X, Coordinates.START_DUNGEON_BUTTON_Y, Constants.DUNGEON_START_DELAY);
    }

    /**
     * Clicks the close button in the top left corner (pause icon) and then clicks the
     * end game button in the subsequent pop-up regardless of how many reward types
     * have been gained.
     */
    private void leaveBattle() {
        updateStepTextField("Leaving battle");
        tapWithPause(Coordinates.LEAVE_GAME_BUTTON_X, Coordinates.LEAVE_GAME_BUTTON_Y, 400L);
        final int[] confirmationLocation = findFirstPixelOfColourWithinArea(BLUE_BUTTON_COLOUR, 410, 50, 1290, 50);
        tapWithPause(confirmationLocation[0], confirmationLocation[1], Constants.DUNGEON_START_DELAY);
    }

    private void tap(float x, float y) {
        Path tapPath = new Path();
        tapPath.moveTo(x, y);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(tapPath, TAP_DELAY, TAP_DURATION));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.d(TAG, "Tapped on coordinates: (" + x + ", " + y + ")");
        Log.i(TAG, "Tap gesture succeeded: " + result);
    }

    private void swipe(int startX, int startY, int endX, int endY) {
        Path swipePath = new Path();
        swipePath.moveTo(startX, startY);
        swipePath.lineTo(endX, endY);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(swipePath, 50, 150));
        boolean result = this.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Swipe gesture succeeded: " + result);
    }

    /**
     * Taps the given location then waits the given duration.
     *
     * @param x Coordinate to click
     * @param y Coordinate to click
     * @param pauseDuration To wait after the tap has executed.
     */
    private void tapWithPause(int x, int y, long pauseDuration) {
        tap(x, y);
        pause(pauseDuration);
    }

    private void swipeWithPause(int startX, int startY, int endX, int endY, long pauseDuration) {
        swipe(startX, startY, endX, endY);
        pause(pauseDuration);
    }

    /**
     * Pauses the main thread for the given duration
     *
     * @param duration Duration to pause for in milliseconds
     */
    private void pause(long duration) {
        long currentTime = new Date().getTime();
        while ((new Date().getTime() - currentTime) < duration);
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

    private void updateStepTextField(final String stepValue) {
        Log.i(TAG, "Updating step value: " + stepValue);
        overlay.post(() -> {
            final TextView stepFieldValue = overlay.findViewById(R.id.stepFieldValue);
            stepFieldValue.setText(stepValue);
        });
    }

    private void updateStrategyCountTextField(final int count) {
        Log.i(TAG, "Strategy execution count: " + count);
        overlay.post(() -> {
            final TextView strategyCountValue = overlay.findViewById(R.id.strategyCountValue);
            strategyCountValue.setText(String.valueOf(count));
        });
    }

}
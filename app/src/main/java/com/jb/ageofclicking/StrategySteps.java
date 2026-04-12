package com.jb.ageofclicking;

import android.accessibilityservice.GestureDescription;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.util.Log;

import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class StrategySteps implements Constants {

    public final static String TAG = "STRATEGY_STEPS";

    private final ClickerService gestureService;
    private final SharedPreferences sharedPreferences;

    public StrategySteps(ClickerService gestureService, SharedPreferences sharedPreferences) {
        this.gestureService = gestureService;
        this.sharedPreferences = sharedPreferences;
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
        return sharedPreferences.getString(key, "#000000");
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

    private void tap(final float x, final float y) {
        Path tapPath = new Path();
        tapPath.moveTo(x, y);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(tapPath, TAP_DELAY, TAP_DURATION));
        boolean result = this.gestureService.dispatchGesture(tapBuilder.build(), null, null);
        Log.d(TAG, "Tapped on coordinates: (" + x + ", " + y + ")");
        Log.i(TAG, "Tap gesture succeeded: " + result);
    }

    private void swipe(final int startX, final int startY, final int endX, final int endY) {
        Path swipePath = new Path();
        swipePath.moveTo(startX, startY);
        swipePath.lineTo(endX, endY);
        GestureDescription.Builder tapBuilder = new GestureDescription.Builder();
        tapBuilder.addStroke(new GestureDescription.StrokeDescription(swipePath, 50, 150));
        boolean result = this.gestureService.dispatchGesture(tapBuilder.build(), null, null);
        Log.i(TAG, "Swipe gesture succeeded: " + result);
    }

    private void updateStepTextField(final String stepValue) {
        this.gestureService.updateTextField(R.id.stepFieldValue, stepValue);
    }

    private void updateStrategyCountTextField(final int count) {
        this.gestureService.updateTextField(R.id.strategyCountValue, String.valueOf(count));
    }

}

package com.jb.ageofclicking;

import android.accessibilityservice.GestureDescription;
import android.content.SharedPreferences;
import android.graphics.Path;
import android.util.Log;
import android.view.View;

import com.jb.ageofclicking.exceptions.StrategyStoppedException;

import org.jetbrains.annotations.NotNull;

import java.util.Date;

public class StrategySteps implements BasicSteps, Constants, StrategyStepsInt {

    public final static String TAG = "STRATEGY_STEPS";

    private final ClickerService gestureService;
    private final SharedPreferences sharedPreferences;

    private final StrategyState state;

    // TODO The idea is we'll eventually split the gesture controls from the UI controls since it feels weird logically that the UI is
    // tied to the gesture service. Therefore, we're baking this in from the start to make it easier later.
    private final ClickerService clickerUI;

    public StrategySteps(ClickerService gestureService, SharedPreferences sharedPreferences, StrategyState state) {
        this.gestureService = gestureService;
        this.clickerUI = gestureService;
        this.sharedPreferences = sharedPreferences;
        this.state = state;
    }

    ////////////////////////////////////////////////////////////////////////
    // Basic steps
    ////////////////////////////////////////////////////////////////////////

    public void spawnFirstUnit() {
        updateStepTextField("Spawning first unit");
        tap(Coordinates.FIRST_UNIT_X, Coordinates.FIRST_UNIT_Y);
    }

    public void spawnSecondUnit() {
        updateStepTextField("Spawning first unit");
        tap(Coordinates.SECOND_UNIT_X, Coordinates.SECOND_UNIT_Y);
    }

    public void spawnThirdUnit() {
        updateStepTextField("Spawning third unit");
        tap(Coordinates.THIRD_UNIT_X, Coordinates.THIRD_UNIT_Y);
    }

    public void clickToPreviousBattle() {
        updateStepTextField("Going to previous battle");
        tap(Coordinates.PREVIOUS_BATTLE_X, Coordinates.PREVIOUS_BATTLE_Y);
    }

    public void clickToNextBattle() {
        updateStepTextField("Going to next battle");
        tap(Coordinates.NEXT_BATTLE_X, Coordinates.NEXT_BATTLE_Y);
    }

    public void clickFirstSkill() {
        updateStepTextField("Clicking first skill");
        tap(Coordinates.SKILL_1_X, Coordinates.SKILL_1_Y);
    }

    public void clickSecondSkill() {
        updateStepTextField("Clicking second skill");
        tap(Coordinates.SKILL_2_X, Coordinates.SKILL_2_Y);
    }

    public void clickThirdSkill() {
        updateStepTextField("Clicking third skill");
        tap(Coordinates.SKILL_3_X, Coordinates.SKILL_3_Y);
    }

    public void spawnHero() {
        updateStepTextField("Spawning hero");
        tap(Coordinates.SPAWN_HERO_X, Coordinates.SPAWN_HERO_Y);
    }

    public void clickToHeroMenu() throws StrategyStoppedException {
        updateStepTextField("Navigating to hero menu");
        tapWithPause(Coordinates.UPGRADES_MENU_X, Coordinates.UPGRADES_MENU_Y, Constants.ITEM_UPGRADE_PAUSE);
        tapWithPause(Coordinates.HERO_MENU_X, Coordinates.HERO_MENU_Y, Constants.ITEM_UPGRADE_PAUSE);
    }

    public void clickToBattleMenu() {
        updateStepTextField("Navigating to battle menu");
        tap(Coordinates.BATTLE_MENU_X, Coordinates.BATTLE_MENU_Y);
    }

    public void clickToDungeonsMenu() throws StrategyStoppedException {
        updateStepTextField("Going to dungeons menu");
        tapWithPause(Coordinates.DUNGEONS_MENU_X, Coordinates.DUNGEONS_MENU_Y, Constants.DELAY_BETWEEN_STEPS);
    }

    public void clickOnLegendsDungeon() {
        updateStepTextField("Clicking on legends dungeon");
        tap(Coordinates.LEGENDS_DUNGEON_X, Coordinates.LEGENDS_DUNGEON_Y);
    }

    public void startDungeon() throws StrategyStoppedException  {
        updateStepTextField("Starting dungeon");
        tapWithPause(Coordinates.START_DUNGEON_BUTTON_X, Coordinates.START_DUNGEON_BUTTON_Y, Constants.DUNGEON_START_DELAY);
    }

    public void beginGame() {
        updateStepTextField("Starting game");
        tap(Coordinates.START_GAME_BUTTON_X, Coordinates.START_GAME_BUTTON_Y);
    }

    public void endGame() {
        updateStepTextField("Clicking on end game button");
        tap(Coordinates.END_GAME_BUTTON_X, Coordinates.END_GAME_BUTTON_Y);
    }

    public void skipTimeline() {
        updateStepTextField("Clicking to skip timeline");
        tap(Coordinates.SKIP_TIMELINE_X, Coordinates.SKIP_TIMELINE_Y);
    }

    ////////////////////////////////////////////////////////////////////////
    // Compound steps
    ////////////////////////////////////////////////////////////////////////

    /**
     * Clicks the close button in the top left corner (pause icon) and then clicks the
     * end game button in the subsequent pop-up regardless of how many reward types
     * have been gained.
     */
    public void leaveBattle() throws StrategyStoppedException {
        updateStepTextField("Leaving battle");
        tapWithPause(Coordinates.LEAVE_GAME_BUTTON_X, Coordinates.LEAVE_GAME_BUTTON_Y, 400L);
        final int[] confirmationLocation = findFirstPixelOfColourWithinArea(BLUE_BUTTON_COLOUR, 410, 50, 1290, 50);
        tapWithPause(confirmationLocation[0], confirmationLocation[1], Constants.DUNGEON_START_DELAY);
    }

    /**
     * Reads the screen to detect the red colour of the final wave announcement.
     * Will only return when it detects the third wave has started.
     */
    public void detectFinalWave() throws StrategyStoppedException {
        updateStepTextField("Detecting final wave");
        while (!readPixelFromSharedStorage(SHARED_STORAGE_PIXEL_KEY_WAVE_ANNOUNCEMENT).equals(FINAL_WAVE_COLOUR)) {
            waitBeforeNextCheck();
        }
    }

    /**
     * Searches the screen for the close button once the game has ended
     * and the final menu is visible.
     * Will not return until the close button is found.
     */
    public void detectGameEndFullScreen() throws StrategyStoppedException {
        updateStepTextField("Detecting end game button");
        int[] pixelLocation = findFirstPixelOfColourWithinArea(CLOSE_BUTTON_COLOUR, 400, 200, 1600, 300);
        Log.i(TAG, "Close button found at " + pixelLocation[0] + ", " + pixelLocation[1]);
        tap(pixelLocation[0], pixelLocation[1]);
    }

    /**
     * Creates a light gate at a set position and waits for it to be broken
     */
    public void detectWaveCrest() throws StrategyStoppedException {
        updateStepTextField("Detecting wave crest");
        final LightGate waveGate = new LightGate(Coordinates.LEGENDS_GATE_TOP_PIXEL_X, Coordinates.LEGENDS_GATE_TOP_PIXEL_Y, 100);
        Log.d(TAG, "Waiting for light gate to be broken at coordinates: (" + Coordinates.LEGENDS_GATE_TOP_PIXEL_X + ", " + Coordinates.LEGENDS_GATE_TOP_PIXEL_Y + ") of size: " + 100 + "px");
        while (!waveGate.isGateBroken()) {
            waitBeforeNextCheck();
        }
        Log.d(TAG, "Light gate broken");
    }

    /**
     * Uses the media projection to detect when the game has ended.
     * Will only return when it detects the game has ended.
     */
    public void detectGameEndPixel() throws StrategyStoppedException {
        updateStepTextField("Detecting the end game pixel");
        while (!readPixelFromSharedStorage(SHARED_STORAGE_PIXEL_KEY_END_GAME).equals(CLOSE_BUTTON_COLOUR)) {
            waitBeforeNextCheck();
        }
    }

    /**
     * Clicks on the continue button when navigating to a new timeline.
     * Taps in an arbitrary screen position to skip the animation before
     * waiting for the continue button to appear and clicking on it.
     */
    public void launchNewTimeline() throws StrategyStoppedException {
        updateStepTextField("Launching new timeline");
        tap(Coordinates.ARBITRARY_SCREEN_POSITION_X, Coordinates.ARBITRARY_SCREEN_POSITION_Y);
        waitForColours(
            Coordinates.TIMELINE_CONTINUE_BUTTON_X, Coordinates.TIMELINE_CONTINUE_BUTTON_Y,
            new String[] { Constants.BLUE_BUTTON_COLOUR, Constants.FAINT_BLUE_BUTTON_COLOUR }
        );
        tap(Coordinates.TIMELINE_CONTINUE_BUTTON_X, Coordinates.TIMELINE_CONTINUE_BUTTON_Y);
    }

    ////////////////////////////////////////////////////////////////////////
    // Utilities
    ////////////////////////////////////////////////////////////////////////

    /**
     * @deprecated Need to remove
     * Reads the pixel stored in the shared storage under the given key.
     * Returns #000000 if the key is invalid or has no value.
     *
     * @param key Key associated with the pixel value to read.
     * @return String representing the given pixel's colour if the key is valid.
     * #000000 otherwise.
     */
    private String readPixelFromSharedStorage(String key) {
        return sharedPreferences.getString(key, "#000000");
    }

    /**
     * Forces a new image to be read and blocks until a new one has been read.
     *
     * @throws StrategyStoppedException Thrown if the strategy is stopped
     * whilst waiting for the new image.
     */
    private void forceAndWaitForNewImage() throws StrategyStoppedException {
        final long newTime = ClickerMediaProjection.forceImageRefresh();
        while (ClickerMediaProjection.getImageLastReadAt() == newTime) {
            timedWait(Constants.NEW_IMAGE_WAIT_DURATION);
        }
    }

    /**
     * Finds the location of the first pixel to match the given colour within the given bounding box.
     * Will not return until it has found a pixel matching the given colour.
     *
     * @param colourToFind Colour to search for in the current screen
     * @param startX X corner of the top left corner of the box to search for pixel in
     * @param startY Y corner of the top left corner of the box to search for pixel in
     * @param rangeX Width of the bounding box to search for the pixel in
     * @param rangeY Height of the bounding box to search for the pixel in
     *
     * @throws StrategyStoppedException Thrown if the strategy is stopped whilst paused.
     *
     * @return The location of the first pixel of the given colour.
     */
    private int[] findFirstPixelOfColourWithinArea(final String colourToFind, int startX, int rangeX, int startY, int rangeY) throws StrategyStoppedException {
        Log.d(TAG, "Searching for pixel of colour: " + colourToFind);
        updateStepTextField("Searching for a pixel");
        int[] pixelLocation;
        do {
            forceAndWaitForNewImage();
            pixelLocation = ClickerMediaProjection.lastImage.searchForPixelWithinRange(colourToFind, startX, rangeX, startY, rangeY);
        }
        while (pixelLocation[0] == -1 && pixelLocation[1] == -1);
        Log.d(TAG, "Found pixel at: (" + pixelLocation[0] + ", " + pixelLocation[1] + ")");
        return pixelLocation;
    }

    /**
     * Waits for the pixel at the given location to be one of the given colours.
     * Will block until the pixel turns any of the given colours.
     *
     * @param xPos Pixel's x position
     * @param yPos Pixel's y position
     * @param colours Array of colours to look for
     *
     * @throws StrategyStoppedException Thrown if the strategy is stopped whilst paused.
     */
    private void waitForColours(final int xPos, final int yPos, final String[] colours) throws StrategyStoppedException {
        String pixelColour;
        boolean matchFound = false;
        do {
            forceAndWaitForNewImage();
            pixelColour = ClickerMediaProjection.lastImage.readPixel(xPos, yPos);
            for (String colour: colours) {
                matchFound = matchFound || pixelColour.equals(colour);
            }
            Log.d(TAG, "When waiting for a colour we read: " + pixelColour);
        }
        while(!matchFound);
    }

    public void waitBeforeNextCheck() throws StrategyStoppedException {
        try {
            Thread.sleep(CHECK_INTERVAL);
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        state.waitIfPaused();
    }

    ////////////////////////////////////////////////////////////////////////
    // Gesture controls
    ////////////////////////////////////////////////////////////////////////

    /**
     * Taps the given location then waits the given duration.
     *
     * @param x Coordinate to click
     * @param y Coordinate to click
     * @param pauseDuration To wait after the tap has executed.
     * @throws StrategyStoppedException Thrown if the strategy is stopped during
     * the wait
     */
    private void tapWithPause(int x, int y, long pauseDuration) throws StrategyStoppedException {
        tap(x, y);
        timedWait(pauseDuration);
    }

    private void swipeWithPause(int startX, int startY, int endX, int endY, long pauseDuration) throws StrategyStoppedException {
        swipe(startX, startY, endX, endY);
        timedWait(pauseDuration);
    }

    /**
     * Waits the given duration before returning.
     *
     * @param duration Duration to wait for in milliseconds.
     * @throws StrategyStoppedException Thrown if the strategy is stopped during
     * the wait
     */
    private void timedWait(long duration) throws StrategyStoppedException {
        long currentTime = new Date().getTime();
        while ((new Date().getTime() - currentTime) < duration) {
            waitBeforeNextCheck();
        }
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

    ////////////////////////////////////////////////////////////////////////
    // UI controls
    ////////////////////////////////////////////////////////////////////////

    public void updateStepTextField(final String stepValue) {
        this.clickerUI.updateTextField(R.id.stepFieldValue, stepValue);
    }

    public void updateStrategyCountTextField(final int count) {
        this.clickerUI.updateTextField(R.id.strategyCountValue, String.valueOf(count));
    }

    public void updateAverageTimeTextField(final String averageTime) {
        this.clickerUI.updateTextField(R.id.averageTimeValue, averageTime);
    }

    public void updateStartTimeTextField(final String startTime) {
        this.clickerUI.updateTextField(R.id.startTimeValue, startTime);
    }

    public void updateTextField(final int fieldId, final String fieldValue) {
        this.clickerUI.updateTextField(fieldId, fieldValue);
    }

    public void updateTextField(final int fieldId, final String fieldValue, @NotNull View view) {
        this.clickerUI.updateTextField(fieldId, fieldValue, view);
    }

    ////////////////////////////////////////////////////////////////////////
    // To be replaced
    /////////////////////////////////////////////////////////////////////

    /**
     * @deprecated Doesn't work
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


}

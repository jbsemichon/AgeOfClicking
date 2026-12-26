package com.jb.ageofclicking.Strategies;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.Build;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Starts the first battle and instantly spawns the hero.
 * Waits for the battle to be won and skips the entire timeline
 * before repeating on following timeline.
 */
public class TimelineRushStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Timeline rush",
        """
        Starts the first battle and instantly spawns the hero. Waits for the battle to be won and skips the entire timeline before repeating on following timeline.
        """,
        R.drawable.ic_strategy_timeline_rush,
        TimelineRushStrategy::new
    );

    private static final int TIMELINE_COMPLETION_TROPHY_REWARD = 15;
    private static final int TIMELINE_COMPLETION_POTION_REWARD = 57;

    private static final Boolean OREO_OR_AFTER = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;

    private static final int SERVICE_TYPE = OREO_OR_AFTER ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;

    private static final WindowManager.LayoutParams timelineRushViewParams = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        SERVICE_TYPE,
        // Ensure touches outside still go to underlying app
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    );

    private View timelineRushOverlay;
    private final WindowManager windowManager;
    private final Context clickerContext;

    public TimelineRushStrategy(ClickerService gestureService) {
        super(gestureService);
        this.windowManager = gestureService.getWindowManager();
        this.clickerContext = gestureService.getThemedContext();
        this.strategy = new CallableFunction[] {
            this.strategySteps::beginGame,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndPixel,
            this.strategySteps::endGame,
            this.strategySteps::skipTimeline,
            this.strategySteps::launchNewTimeline,
            this.strategySteps::clickToBattleMenu
        };

        addTimelineRushOverlay();
    }

    private void addTimelineRushOverlay() {
        timelineRushOverlay = LayoutInflater.from(clickerContext).inflate(R.layout.timeline_rush, null);
        timelineRushViewParams.gravity = Gravity.START;
        windowManager.addView(timelineRushOverlay, timelineRushViewParams);
    }

    private void removeTimelineRushOverlay() {
        windowManager.removeView(timelineRushOverlay);
    }

    @Override
    public void stop() {
        removeTimelineRushOverlay();
        super.stop();
    }

    @Override
    public void preSetupHook() {
        this.strategySteps.updateTextField(R.id.trophyCountFieldValue, "-", timelineRushOverlay);
        this.strategySteps.updateTextField(R.id.potionCountFieldValue, "-", timelineRushOverlay);
    }

    @Override
    public void postExecutionHook() {
        this.strategySteps.updateTextField(R.id.trophyCountFieldValue, String.valueOf(this.executionCount * TIMELINE_COMPLETION_TROPHY_REWARD), timelineRushOverlay);
        this.strategySteps.updateTextField(R.id.potionCountFieldValue, String.valueOf(this.executionCount * TIMELINE_COMPLETION_POTION_REWARD), timelineRushOverlay);
    }
}

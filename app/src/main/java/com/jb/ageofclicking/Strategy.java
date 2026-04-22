package com.jb.ageofclicking;

import android.content.SharedPreferences;
import android.util.Log;

import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public abstract class Strategy {

    private static final String TAG = "STRATEGY";

    protected float totalExecutionTime = 0;

    protected int executionCount = 0;

    protected CallableFunction[] strategy = {};

    protected final BasicSteps strategySteps;

    public boolean isPaused = false;
    public boolean isRunning = false;                               // True when the strategy is running. False otherwise
    protected boolean executingSteps = false;                       // True when a strategy is executing individual steps. False otherwise

    protected Strategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        this.strategySteps = new StrategySteps(gestureService, sharedPreferences);
    }

    public void run() {
        isRunning = true;
        while (isRunning) {
            this.updateStrategyCountTextField();
            long currentTime = new Date().getTime();
            this.executingSteps = true;
            this.scheduleSteps(this.strategy, 1);
            while (!this.executingSteps) {}
            long executionTime = new Date().getTime() - currentTime;
            executionCount++;
            totalExecutionTime += executionTime;
        }
    }

    /**
     * Schedule the given steps to be executed in turn in the future.
     * Will check if the strategy should still run before each step.
     *
     * @param steps Steps to be executed.
     * @param delay Delay before the first step is executed in seconds.
     */
    private void scheduleSteps(CallableFunction[] steps, int delay) {
        if (steps.length == 0) {
            Log.e(TAG, "Unable to run strategy because the steps are empty");
            return;
        }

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
                    executingSteps = false;
                }
            },
            delay * 1000L
        );
    }

    public void pause() {
        isPaused = true;
    }

    public void resume() {
        isPaused = false;
    }

    public void updateStrategyCountTextField() {
        this.strategySteps.updateStrategyCountTextField(this.executionCount);
    }

    public void reset() {
        executionCount = 0;
        totalExecutionTime = 0;
    }

    public float getAverageExecutionTime() {
        if (executionCount == 0) {
            return 0;
        }
        return totalExecutionTime / executionCount;
    }

}

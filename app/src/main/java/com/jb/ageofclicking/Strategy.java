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
    protected int delayBetweenRuns = 1;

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
        // Wait for any initialisation steps to complete before starting strategy
        try {
            Thread.sleep(1000L);
        }
        catch(Exception e) {
            Log.e(TAG, "Error when waiting for prerequisites");
        }
        // TODO because of this setup we stay in this loop instead of "creating a new thread" as we did previously with the timer.
        // Probably need to wrap this within its own timer so the button press can return.
        while (isRunning) {
            updateStrategyCountTextField();
            long currentTime = new Date().getTime();
            executingSteps = true;
            try {
                Thread.sleep(delayBetweenRuns * 1000L);
            }
            catch(Exception e) {
                Log.e(TAG, "Error when waiting before executing strategy");
            }
            for (int i = 0; i < this.strategy.length; i++) {
                try {
                    if (!isRunning) {
                        return;
                    }
                    Log.i(TAG, "Executing step: " + i);
                    this.strategy[i].runAction();
                    Thread.sleep(Constants.DELAY_BETWEEN_STEPS);
                }
                catch (Exception e) {
                    Log.i(TAG, "Error executing step: " + i + " of strategy.", e);
                }
            }
            executingSteps = false;
            long executionTime = new Date().getTime() - currentTime;
            executionCount++;
            totalExecutionTime += executionTime;
        }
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

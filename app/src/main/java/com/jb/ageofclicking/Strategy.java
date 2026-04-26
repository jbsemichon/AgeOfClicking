package com.jb.ageofclicking;

import android.content.SharedPreferences;
import android.util.Log;

import java.util.Date;

public abstract class Strategy {

    private static final String TAG = "STRATEGY";

    protected float totalExecutionTime = 0;

    protected int executionCount = 0;
    protected int delayBetweenRuns = 1;

    protected CallableFunction[] setup = {};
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
        executeSteps(this.setup);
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
            executeSteps(this.strategy);
            executingSteps = false;
            long executionTime = new Date().getTime() - currentTime;
            executionCount++;
            totalExecutionTime += executionTime;
        }
    }

    private void executeSteps(CallableFunction[] steps) {
        if (!executingSteps) {
            Log.i(TAG, "Executing strategy");
        }
        else {
            Log.i(TAG, "Running prerequisites");
        }
        for (int i = 0; i < steps.length; i++) {
            try {
                if (!isRunning) {
                    return;
                }
                Log.i(TAG, "Executing step: " + i);
                steps[i].runAction();
                Thread.sleep(Constants.DELAY_BETWEEN_STEPS);
            }
            catch (Exception e) {
                Log.i(TAG, "Error executing step: " + i, e);
            }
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

    public void stop() {
        this.isRunning = false;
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

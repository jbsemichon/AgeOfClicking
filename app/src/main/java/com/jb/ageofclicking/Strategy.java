package com.jb.ageofclicking;

import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import java.text.DateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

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
        updateStartTimeTextField();
        updateAverageExecutionTimeTextField(true);
        preSetupHook();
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
            totalExecutionTime += executionTime;
            executionCount++;
            updateAverageExecutionTimeTextField(false);
            postExecutionHook();
        }
    }

    private void executeSteps(CallableFunction[] steps) {
        if (executingSteps) {
            Log.i(TAG, "Executing strategy");
        }
        else {
            Log.i(TAG, "Running prerequisites");
        }
        while (isPaused) {}
        for (int i = 0; i < steps.length; i++) {
            try {
                if (!isRunning) {
                    return;
                }
                while (isPaused) {}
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
        Log.i(TAG, "Paused strategy");
        isPaused = true;
    }

    public void resume() {
        Log.i(TAG, "Resuming strategy");
        isPaused = false;
    }

    public void updateStrategyCountTextField() {
        this.strategySteps.updateStrategyCountTextField(this.executionCount);
    }

    public void updateAverageExecutionTimeTextField(boolean reset) {
        if (reset) {
            this.strategySteps.updateAverageTimeTextField("-");
            return;
        }
        this.strategySteps.updateAverageTimeTextField(String.valueOf(getAverageExecutionTime()));
    }

    public void updateStartTimeTextField() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            DateFormat df = DateFormat.getTimeInstance();
            this.strategySteps.updateStartTimeTextField(df.format(new Date()));
            return;
        }
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("HH:mm");
        this.strategySteps.updateStartTimeTextField(dtf.format(LocalDateTime.now()));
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

        // Converting from milliseconds to seconds
        float averageExecutionTime = totalExecutionTime / (executionCount * 1000);
        return ((float) Math.round(averageExecutionTime * 100)) / 100;
    }



    ////////////////////////////////////////////////////////////////////////
    // Hooks
    // Can be used to carry out any activity needed such as updating
    // a new overlay or performing clean-up tasks.
    /////////////////////////////////////////////////////////////////////

    /**
     * Hook called right before the setup part of a strategy is
     * executed.
     */
    public void preSetupHook() {}

    /**
     * Hook called after a run of the strategy has been executed.
     */
    public void postExecutionHook() {}

}

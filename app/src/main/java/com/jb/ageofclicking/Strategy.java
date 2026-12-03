package com.jb.ageofclicking;

import android.content.SharedPreferences;
import android.os.Build;
import android.util.Log;

import com.jb.ageofclicking.exceptions.StrategyStoppedException;

import java.text.DateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

public abstract class Strategy {

    private static final String TAG = "STRATEGY";

    protected float totalExecutionTime = 0;

    protected int executionCount = 0;
    protected int delayBetweenRuns = 1;

    protected CallableFunction[] setup = {};
    protected CallableFunction[] strategy = {};

    protected final BasicSteps strategySteps;

    protected boolean executingSteps = false;                       // True when a strategy is executing individual steps. False otherwise
    protected StrategyState state = new StrategyState();

    /**
     * The time the current strategy run started or was resumed
     */
    private long strategyRunStartTime = 0;

    /**
     * Sum of all execution times between the start of a run and any pauses
     */
    private long midRunExecutionPauseTotal = 0;

    protected Strategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        this.strategySteps = new StrategySteps(gestureService, sharedPreferences, state);
    }

    public void run() {
        // Immediately return if the strategy was cancelled
        if (!state.start()) {
            return;
        }

        updateStartTimeTextField();
        updateAverageExecutionTimeTextField(true);
        preSetupHook();
        try {
            executeSteps(this.setup);
        }
        catch (StrategyStoppedException e) {
            return;
        }
        while (!state.isStopped()) {
            updateStrategyCountTextField();
            strategyRunStartTime = new Date().getTime();
            executingSteps = true;
            try {
                Thread.sleep(delayBetweenRuns * 1000L);
                executeSteps(this.strategy);
            }
            catch (StrategyStoppedException e) {
                break;
            }
            catch (Exception e) {
                Log.e(TAG, "Error when waiting before executing strategy");
            }
            executingSteps = false;
            long executionTime = new Date().getTime() - strategyRunStartTime + midRunExecutionPauseTotal;
            totalExecutionTime += executionTime;
            executionCount++;
            midRunExecutionPauseTotal = 0;
            updateAverageExecutionTimeTextField(false);
            postExecutionHook();
        }
    }

    /**
     * Used to execute an array of given steps.
     * Is used to execute the steps defined in the hooks
     * as well as those defined by the strategy itself.
     *
     * @param steps Array of steps which are to be executed.
     */
    private void executeSteps(CallableFunction[] steps) throws StrategyStoppedException {
        if (executingSteps) {
            Log.i(TAG, "Executing strategy");
        }
        else {
            Log.i(TAG, "Running hooks");
        }
        state.checkIfStopped();
        for (int i = 0; i < steps.length; i++) {
            try {
                state.checkIfStopped();
                state.waitIfPaused();
                Log.i(TAG, "Executing step: " + i);
                steps[i].runAction();
                Thread.sleep(Constants.DELAY_BETWEEN_STEPS);
            }
            catch (StrategyStoppedException e) {
                throw e;
            }
            catch (Exception e) {
                Log.i(TAG, "Error executing step: " + i, e);
            }
        }
        state.checkIfStopped();
    }

    public boolean isPaused() {
        return state.isPaused();
    }

    public void pause() {
        Log.i(TAG, "Paused strategy");
        state.pause();
        if (executingSteps) {
            midRunExecutionPauseTotal += new Date().getTime() - strategyRunStartTime;
        }
    }

    public void resume() {
        Log.i(TAG, "Resuming strategy");
        state.resume();
        strategyRunStartTime = new Date().getTime();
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
        state.stop();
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

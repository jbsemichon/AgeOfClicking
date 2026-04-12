package com.jb.ageofclicking;

import java.util.Date;

public abstract class Strategy {

    protected float totalExecutionTime = 0;

    protected int executionCount = 0;

    public boolean isPaused = false;

    public boolean isRunning = false;

    public void run() {
        isRunning = true;
        while (isRunning) {
            long currentTime = new Date().getTime();
            strategy();
            long executionTime = new Date().getTime() - currentTime;
            executionCount++;
            totalExecutionTime += executionTime;
        }
    }

    protected abstract void strategy();

    public void pause() {
        isPaused = true;
    }

    public void resume() {
        isPaused = false;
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

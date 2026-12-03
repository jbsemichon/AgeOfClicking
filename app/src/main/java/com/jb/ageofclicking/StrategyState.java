package com.jb.ageofclicking;

import android.util.Log;

import com.jb.ageofclicking.exceptions.StrategyStoppedException;

import java.util.concurrent.atomic.AtomicReference;

public final class StrategyState {

    private static final String TAG = "STRATEGY_STATE";

    public enum Status { NOT_STARTED, RUNNING, PAUSED, STOPPED }

    private final AtomicReference<Status> status = new AtomicReference<>(Status.NOT_STARTED);

    public boolean isStopped() { return status.get() == Status.STOPPED; }

    public boolean isPaused() { return status.get() == Status.PAUSED; }

    public boolean pause() { return status.compareAndSet(Status.RUNNING, Status.PAUSED); }

    public boolean resume() { return status.compareAndSet(Status.PAUSED, Status.RUNNING); }

    public boolean start() { return status.compareAndSet(Status.NOT_STARTED, Status.RUNNING); }

    public void stop() { status.set(Status.STOPPED); }

    public void waitIfPaused() throws StrategyStoppedException {
        while (isPaused()) {
            try {
                Thread.sleep(10);
            }
            catch (InterruptedException e) {
                Log.e(TAG, "Interrupted whilst waiting for pause", e);
                Thread.currentThread().interrupt();
            }
            checkIfStopped();
        }
        checkIfStopped();
    }

    public boolean checkIfStopped() throws StrategyStoppedException {
        if (isStopped()) {
            throw new StrategyStoppedException("Strategy stopped");
        }
        return true;
    }

}

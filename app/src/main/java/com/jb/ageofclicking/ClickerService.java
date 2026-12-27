package com.jb.ageofclicking;

import android.accessibilityservice.AccessibilityService;
import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.PixelFormat;
import android.os.Build;
import android.util.Log;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.TextView;

import androidx.core.app.NotificationCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import org.jetbrains.annotations.NotNull;

import java.util.Timer;
import java.util.TimerTask;

import lombok.Getter;

@SuppressLint("AccessibilityPolicy")
public class ClickerService extends AccessibilityService implements Constants {

    private static final String TAG = "CLICKER_SERVICE";

    private static final Boolean OREO_OR_AFTER = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O;

    // Pick the right window-type
    private static final int SERVICE_TYPE = OREO_OR_AFTER ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY : WindowManager.LayoutParams.TYPE_PHONE;

    private final WindowManager.LayoutParams strategySelectLayoutParams = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.MATCH_PARENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        SERVICE_TYPE,
        // Ensure touches outside still go to underlying app
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    );

    private final WindowManager.LayoutParams runningStrategyLayoutParams = new WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        SERVICE_TYPE,
        // Ensure touches outside still go to underlying app
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
        PixelFormat.TRANSLUCENT
    );

    @Getter
    private View overlay;

    @Getter
    private WindowManager windowManager;

    @Getter
    private final Context themedContext = new ContextThemeWrapper(this, R.style.Theme_AgeOfClicking);

    private Strategy currentStrategy;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        return;
    }

    @Override
    public void onInterrupt() {
        Log.e(TAG, "Clicker action was interrupted");
    }

    @Override
    public void onServiceConnected() {
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "Creating clicker service");
        launchStrategySelectionView(false);
    }

    @Override
    public int onStartCommand(Intent i, int flags, int id) {
        windowManager.addView(overlay, strategySelectLayoutParams);

        if (OREO_OR_AFTER) {
            // Since we support Oreo+, we have to call startForeground() to promote service to the foreground
            NotificationChannel channel = new NotificationChannel(CLICKER_CHANNEL_ID, "Clicker Channel", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
            Notification clickerNotification = new NotificationCompat.Builder(getApplicationContext(), CLICKER_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle("Age of Clicking")
                .setContentText("Auto clicker in progress")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build();

            startForeground(ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE, clickerNotification);
        }
        Log.i(TAG, "Starting clicker service");
        return START_NOT_STICKY;
    }

    private void launchStrategySelectionView(boolean addView) {
        if (overlay != null) {
            windowManager.removeView(overlay);
        }

        // Display the strategy options
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = LayoutInflater.from(themedContext).inflate(R.layout.strategy_select_view, null);

        // Set overlay's position otherwise it won't appear in the correct place
        strategySelectLayoutParams.gravity = Gravity.TOP | Gravity.START;

        // Event listeners to start / stop automatic clicking
        Button backButton = overlay.findViewById(R.id.backButton);
        backButton.setOnClickListener(this::stopClicker);

        // Create the grid of available strategies
        int spanCount = 2;
        StrategySelectAdapter strategySelectAdapter = new StrategySelectAdapter(this, StrategyLibrary.availableStrategies);
        RecyclerView recyclerView = overlay.findViewById(R.id.strategySelectStrategyList);
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, spanCount);
        gridLayoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                boolean isLastItem = position == strategySelectAdapter.getItemCount() - 1;
                return isLastItem ? spanCount - (position % spanCount) : 1;
            }
        });
        recyclerView.setLayoutManager(gridLayoutManager);
        recyclerView.setAdapter(strategySelectAdapter);
        recyclerView.addItemDecoration(new StrategySelectSpaceDecoration(spanCount, getResources().getDimensionPixelSize(R.dimen.strategySelectCardHorizontalMargin)));

        if (addView) {
            windowManager.addView(overlay, strategySelectLayoutParams);
        }
    }

    private void launchStrategyRunningView(boolean addView) {
        if (overlay != null) {
            windowManager.removeView(overlay);
        }

        // Display the strategy options
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        overlay = LayoutInflater.from(themedContext).inflate(R.layout.running_strategy_view, null);

        // Set overlay's position otherwise it won't appear in the correct place
        runningStrategyLayoutParams.gravity = Gravity.TOP | Gravity.START;

        Button pauseClickerButton = overlay.findViewById(R.id.pausePlayButton);
        pauseClickerButton.setOnClickListener(this::pauseStrategy);

        Button stopClickerButton = overlay.findViewById(R.id.stopButton);
        stopClickerButton.setOnClickListener(this::stopStrategy);

        updateTextField(R.id.strategyStartTime, R.id.statisticTitle, "Started");
        updateTextField(R.id.strategyAverageTime, R.id.statisticTitle, "Average (s)");
        updateTextField(R.id.strategyCount, R.id.statisticTitle, "Count");

        if (addView) {
            windowManager.addView(overlay, runningStrategyLayoutParams);
        }
    }

    /**
     * Called when the clicker's stop button is clicked.
     * Closes the clicker service and returns to the main activity.
     *
     * @param view Not used but required by the onClick listener.
     */
    public void stopClicker(View view) {
        if (currentStrategy != null) {
            currentStrategy.stop();
        }
        if (overlay != null) {
            windowManager.removeView(overlay);
        }

        // Stop the foreground notification
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_REMOVE);
        }
        else {
            stopForeground(true);
        }

        Intent intent = new Intent(getApplicationContext(), MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(intent);
    }

    public void stopStrategy(View view) {
        currentStrategy.stop();
        currentStrategy = null;
        launchStrategySelectionView(true);
    }

    public void pauseStrategy(View view) {
        MaterialButton button = (MaterialButton) view;

        if (currentStrategy.isPaused()) {
            currentStrategy.resume();
            button.setIconResource(R.drawable.ic_pause);
            updateTextField(R.id.stepHeading, "Step", overlay);
        }
        else {
            currentStrategy.pause();
            button.setIconResource(R.drawable.ic_play);
            updateTextField(R.id.stepHeading, "Paused", overlay);
        }
    }

    /**
     * Button handler for when one of the clicker's start strategy buttons is clicked.
     * Launches the running strategy view and starts the passed strategy.
     *
     * @param view Not used but required by the onClick listener.
     * @param strategy The strategy to run.
     */
    public void startStrategy(View view, Strategy strategy) {
        Log.i(TAG, "Starting strategy");
        launchStrategyRunningView(true);
        currentStrategy = strategy;
        new Timer().schedule(
            new TimerTask() {
                @Override
                public void run() {
                    strategy.run();
                }
            },
            1000L
        );
    }
    
    public void updateTextField(final int viewId, final String newText) {
        updateTextField(viewId, newText, overlay);
    }
    public void updateTextField(final int parentViewId, final int childViewId, final String newText) {
        updateTextField(childViewId, newText, overlay.findViewById(parentViewId));
    }

    public void updateTextField(final int fieldId, final String newText, @NotNull View view) {
        Log.i(TAG, "Updating field " + fieldId + " with text: " + newText);
        view.post(() -> {
            final TextView fieldValue = view.findViewById(fieldId);

            if (fieldValue == null) {
                Log.e(TAG, "Trying to set field: " + fieldId + " with message: \"" + newText + "\" when field is null");
                return;
            }
            fieldValue.setText(newText);
        });
    }
}
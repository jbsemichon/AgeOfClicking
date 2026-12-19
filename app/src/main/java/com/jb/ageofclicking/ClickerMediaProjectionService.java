package com.jb.ageofclicking;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import java.nio.ByteBuffer;

/**
 * Handles all the operations related to recording, capturing and storing the
 * screen.
 */
public class ClickerMediaProjectionService extends Service implements Constants, Coordinates {

    private static final String TAG = "MEDIA_PROJECTION";

    private static final int NOTIFICATION_ID = 123;

    private MediaProjection currentProjection;
    private MediaProjectionManager mediaProjectionManager;

    private ImageReader imageReader;
    private VirtualDisplay virtualDisplay;

    private ImageStore imageStore = ImageStore.getInstance();

    @Override
    public void onCreate() {
        super.onCreate();
        mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(MEDIA_PROJECTION_CHANNEL_ID, "Media Projection Channel", NotificationManager.IMPORTANCE_DEFAULT);
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }

    private Notification createNotification() {
        return new NotificationCompat.Builder(getApplicationContext(), MEDIA_PROJECTION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Age of Clicking")
            .setContentText("Screen Recording Active")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Check if this was started by the system as capture permissions can't be reused
        if (intent == null) {
            stopSelf();
            return START_NOT_STICKY;
        }

        int resultCode = intent.getIntExtra("resultCode", -1);
        Intent data = intent.getParcelableExtra("data");
    
        if (data == null) {
            Log.e(TAG, "Passed intent is null :(");
            return START_NOT_STICKY;
        }

        // Stop any running projection before starting a new one
        stopProjection();
        
        final MediaProjection projection = mediaProjectionManager.getMediaProjection(resultCode, data);
        currentProjection = projection;
        projection.registerCallback(new MediaProjection.Callback() {
            @Override
            public void onStop() {
                if (projection != currentProjection) {
                    return;
                }
                super.onStop();
                Log.i(TAG, "MediaProjection stopped (callback)");
                stopProjection();
                stopSelf(); // Stop the service if the projection is stopped by external factors
            }
        }, new Handler(Looper.getMainLooper()));

        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenW = metrics.widthPixels;
        int screenH = metrics.heightPixels;
        int screenDpi = metrics.densityDpi;

        // Create ImageReader to receive screen images
        imageReader = ImageReader.newInstance(screenW, screenH, PixelFormat.RGBA_8888, 2);

        // Feed its surface into a VirtualDisplay
        virtualDisplay = currentProjection.createVirtualDisplay(
            "ScreenCapture",
            screenW, screenH, screenDpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader.getSurface(), null, null
        );

        // Listen for the next available Image
        imageReader.setOnImageAvailableListener(
            this::onImageAvailable,
            new Handler(Looper.getMainLooper())
        );
        return START_NOT_STICKY;
    }

    private synchronized void onImageAvailable(ImageReader reader) {
        Image image = reader.acquireLatestImage();
        if (image == null) {
            Log.i(TAG, "Couldn't read image");
            return;
        }

        // Convert to full‐screen Bitmap
        Image.Plane plane = image.getPlanes()[0];
        ByteBuffer buffer = plane.getBuffer();
        int pixelStride = plane.getPixelStride();
        int rowStride = plane.getRowStride();
        int rowPadding = rowStride - pixelStride * image.getWidth();

        Bitmap fullBmp = Bitmap.createBitmap(
            image.getWidth() + rowPadding / pixelStride,
            image.getHeight(),
            Bitmap.Config.ARGB_8888
        );
        fullBmp.copyPixelsFromBuffer(buffer);
        image.close();

        imageStore.setImage(new ScreenImage(fullBmp));
    }

    private void stopProjection() {
        if (virtualDisplay != null) {
            virtualDisplay.release();
            virtualDisplay = null;
        }
        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }
        MediaProjection oldProjection = currentProjection;
        currentProjection = null;
        if (oldProjection != null) {
            oldProjection.stop();
        }
        imageStore.clear();
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

}

package com.jb.ageofclicking;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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
import java.util.Date;

public class ClickerMediaProjection extends Service implements Constants, Coordinates {

    public static final ScreenImage lastImage = new ScreenImage();

    private static final String TAG = "MEDIA_PROJECTION";

    private static final int NOTIFICATION_ID = 123;

    private static long imageLastReadAt = new Date().getTime();

    private MediaProjection mediaProjection;
    private MediaProjectionManager mediaProjectionManager;

    private ImageReader imageReader;
    private VirtualDisplay virtualDisplay;

    private MediaProjection.Callback mediaProjectionCallback;

    @Override
    public void onCreate() {
        super.onCreate();
        mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());

        // Define your MediaProjection.Callback
        mediaProjectionCallback = new MediaProjection.Callback() {
            @Override
            public void onStop() {
            super.onStop();
            Log.i(TAG, "MediaProjection stopped (callback)");
            stopProjection();
            stopSelf(); // Stop the service if the projection is stopped by external factors
            }
        };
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
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setContentTitle("Age of Clicking")
            .setContentText("Screen Recording Active")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        int resultCode = intent.getIntExtra("resultCode", -1);
        Intent data = intent.getParcelableExtra("data");
    
        if (data == null) {
            Log.e(TAG, "Passed intent is null :(");
            return START_STICKY;
        }
        
        mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data);

        DisplayMetrics metrics = getResources().getDisplayMetrics();
        int screenW = metrics.widthPixels;
        int screenH = metrics.heightPixels;
        int screenDpi = metrics.densityDpi;

        // Create ImageReader to receive screen images
        imageReader = ImageReader.newInstance(screenW, screenH, PixelFormat.RGBA_8888, 2);

        mediaProjection.registerCallback(mediaProjectionCallback, null);
        // Feed its surface into a VirtualDisplay
        virtualDisplay = mediaProjection.createVirtualDisplay(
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
        return START_STICKY;
    }

    private synchronized void onImageAvailable(ImageReader reader) {
        Image image = reader.acquireLatestImage();
        long currentTime = new Date().getTime();
        if (image == null) {
            Log.i(TAG, "Couldn't read image");
            return;
        }
        if ((currentTime - imageLastReadAt) < IMAGE_CHECK_INTERVAL) {
            image.close();
            return;
        }

        imageLastReadAt = currentTime;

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

        ClickerMediaProjection.lastImage.setImage(fullBmp);
        ClickerMediaProjection.lastImage.readAndSavePixel(getApplicationContext(), SHARED_STORAGE_PIXEL_KEY_END_GAME, END_GAME_BUTTON_X, END_GAME_BUTTON_Y);
        ClickerMediaProjection.lastImage.readAndSavePixel(getApplicationContext(), SHARED_STORAGE_PIXEL_KEY_WAVE_ANNOUNCEMENT, WAVE_ANNOUNCEMENT_X, WAVE_ANNOUNCEMENT_Y);
//        ClickerMediaProjection.lastImage.readAndSavePixel(getApplicationContext(), SHARED_STORAGE_PIXEL_KEY_ITEM_UPGRADE_BUTTON, ITEM_UPGRADE_BUTTON_X, ITEM_UPGRADE_BUTTON_Y);

//        long pixel = fullBmp.getPixel(END_GAME_BUTTON_X, END_GAME_BUTTON_Y);
//        savePixelToStorage(SHARED_STORAGE_PIXEL_KEY_END_GAME, String.format("#%06X", (0xFFFFFF & pixel)));
//        pixel = fullBmp.getPixel(WAVE_ANNOUNCEMENT_X, WAVE_ANNOUNCEMENT_Y);
//        savePixelToStorage(SHARED_STORAGE_PIXEL_KEY_WAVE_ANNOUNCEMENT, String.format("#%06X", (0xFFFFFF & pixel)));
//        pixel = fullBmp.getPixel(ITEM_UPGRADE_BUTTON_X, ITEM_UPGRADE_BUTTON_Y);
//        savePixelToStorage(SHARED_STORAGE_PIXEL_KEY_ITEM_UPGRADE_BUTTON, String.format("#%06X", (0xFFFFFF & pixel)));

//        for (int i = 0; i < LightGate.COLUMN_SIZE; i++) {
//            pixel = fullBmp.getPixel(WAVE_GATE_TOP_PIXEL_X, WAVE_GATE_TOP_PIXEL_Y + i);
//            savePixelToStorage(LightGate.PIXEL_COLUMN_PREFIX + i, String.format("#%06X", (0xFFFFFF & pixel)));
//        }

//        fullBmp.recycle();
    }

    /**
     * Resets the last time an image was read to force the image to be
     * refreshed next time it is available.
     *
     * @return The current time in milliseconds. Can be used to check
     * a newer image has been read.
     */
    public static synchronized long forceImageRefresh() {
        return ClickerMediaProjection.imageLastReadAt = new Date().getTime();
    }

    public static synchronized long getImageLastReadAt() {
        return ClickerMediaProjection.imageLastReadAt;
    }

    private void stopProjection() {
        if (virtualDisplay != null) {
            virtualDisplay.release();
            virtualDisplay = null;
        }
        if (mediaProjection != null) {
            mediaProjection.stop();
            mediaProjection = null;
        }
        if (imageReader != null) {
            imageReader.close();
            imageReader = null;
        }
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

}

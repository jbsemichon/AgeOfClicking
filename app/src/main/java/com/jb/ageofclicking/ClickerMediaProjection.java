package com.jb.ageofclicking;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;
import androidx.core.app.ServiceCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;

public class ClickerMediaProjection extends Service implements Constants {

    private static final String TAG = "MEDIA_PROJECTION";

    public static final String ACTION_START = "com.jb.ageofclicking.ACTION_START";
    public static final String ACTION_STOP = "com.jb.ageofclicking.ACTION_STOP";
    public static final String EXTRA_RESULT_CODE = "com.jb.ageofclicking.EXTRA_RESULT_CODE";
    public static final String EXTRA_DATA = "com.jb.ageofclicking.EXTRA_DATA";

    private static final int NOTIFICATION_ID = 123;
    private static final int SCREEN_CAPTURE_REQUEST = 1111;

    private MediaProjection mediaProjection;
    private MediaProjectionManager mediaProjectionManager;

    private Bitmap latestImage;
    private ImageReader imageReader;
    private VirtualDisplay virtualDisplay;
    private MediaProjection projection;

    @Override
    public void onCreate() {
        super.onCreate();
        mediaProjectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
        createNotificationChannel();
        startForeground(NOTIFICATION_ID, createNotification());

        // Create capture intent
        Log.i(TAG, "About to launch intent");
        Intent intent = mediaProjectionManager.createScreenCaptureIntent();
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        Log.i(TAG, "Launched intent");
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

//    @Override
//    public int onStartCommand(Intent intent, int flags, int startId) {
//        String action = intent.getAction();
//        if (ACTION_START.equals(action)) {
//            int resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, -1);
//            Intent data = intent.getParcelableExtra(EXTRA_DATA);
//
//            if (resultCode != 0 && data != null) {
//                Log.d(TAG, "Starting foreground service with projection");
//                startForegroundServiceWithProjection(resultCode, data);
//                // TODO: Initialize your ImageReader and VirtualDisplay here
//                // startCapture();
//            }
//        }
//        else if (ACTION_STOP.equals(action)) {
//            Log.d(TAG, "Stopping projection and service");
//            stopProjection();
//            stopSelf();
//        }
//        return START_NOT_STICKY;
//    }
//
//    private void startForegroundServiceWithProjection(int resultCode, Intent data) {
//        Notification notification = createNotification();
//
//        try {
//            int foregroundServiceType = 0;
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) { // Android 11+
//                foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION;
//            }
//            else if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) { // Android 10
//                // For Android Q, the manifest declaration is enough,
//                // and this specific constant wasn't available for ServiceCompat.startForeground
//                // However, the system still enforces the manifest type.
//                // We can pass 0 or rely on the manifest.
//                // For clarity and future-proofing, using the specific type when available is better.
//                // If targeting Q specifically and using older ServiceCompat, you might just call startForeground.
//                // With modern ServiceCompat, it handles it.
//                foregroundServiceType = ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION; // This constant IS available from API 29
//            }
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
//                ServiceCompat.startForeground(
//                    this,
//                    NOTIFICATION_ID,
//                    notification,
//                    foregroundServiceType
//                );
//            }
//            else {
//                // For versions older than Q, this specific foreground service type is not required
//                startForeground(NOTIFICATION_ID, notification);
//            }
//            Log.d(TAG, "startForeground called successfully.");
//
//            mediaProjection = mediaProjectionManager.getMediaProjection(resultCode, data);
//            if (mediaProjection == null) {
//                Log.e(TAG, "MediaProjection is null after getMediaProjection.");
//                stopSelf();
//                return;
//            }
//
//            // Optional: Register a callback to know when projection stops
//            mediaProjection.registerCallback(new MediaProjection.Callback() {
//                @Override
//                public void onStop() {
//                    super.onStop();
//                    Log.d(TAG, "MediaProjection stopped callback received.");
//                    // You might want to stop the service or clean up resources here
//                    // stopSelf(); // Or handle cleanup differently
//                }
//            }, null);
//
//            Log.d(TAG, "MediaProjection obtained.");
//            // TODO: Setup ImageReader, VirtualDisplay, and start capturing frames
//            // setupImageReaderAndVirtualDisplay();
//
//        }
//        catch (Exception e) {
//            Log.e(TAG, "Error starting foreground service or media projection", e);
//            stopSelf();
//        }
//    }
//
//    private void stopProjection() {
//        if (mediaProjection != null) {
//            mediaProjection.stop();
//            mediaProjection = null;
//            Log.d(TAG, "MediaProjection explicitly stopped.");
//        }
//        // TODO: Release ImageReader and VirtualDisplay here
//        // if (imageReader != null) {
//        //     imageReader.close();
//        //     imageReader = null;
//        // }
//        // if (virtualDisplay != null) {
//        //     virtualDisplay.release();
//        //     virtualDisplay = null;
//        // }
//    }
//
//    private void startCapture(Intent data) {
//        MediaProjectionManager projectionManager = (MediaProjectionManager) getSystemService(Context.MEDIA_PROJECTION_SERVICE);
//        projection = projectionManager.getMediaProjection(RESULT_OK, data);
//
//        // Create an ImageReader that matches screen size
//        imageReader = ImageReader.newInstance(800, 2000, PixelFormat.RGBA_8888, 2);
//
//        // Feed the ImageReader’s surface into a virtual display
//        virtualDisplay = projection.createVirtualDisplay(
//            "ScreenCapture",
//            800, 2000, Resources.getSystem().getDisplayMetrics().densityDpi,
//            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
//            imageReader.getSurface(), null, null
//        );
//
//        imageReader.setOnImageAvailableListener(this::imageAvailableListener, new Handler(Looper.getMainLooper()));
//    }
//
//    private void imageAvailableListener(ImageReader reader) {
//        Image img = reader.acquireLatestImage();
//        if (img == null) {
//            Log.i(TAG, "Image is null");
//            return;
//        }
//
//        // Convert Image to Bitmap
//        Image.Plane plane = img.getPlanes()[0];
//        ByteBuffer buffer = plane.getBuffer();
//        int pixelStride = plane.getPixelStride();
//        int rowStride = plane.getRowStride();
//        int rowPadding = rowStride - pixelStride * 800;
//
//        Bitmap fullBmp = Bitmap.createBitmap(
//            800 + rowPadding / pixelStride,
//            2000, Bitmap.Config.ARGB_8888
//        );
//        fullBmp.copyPixelsFromBuffer(buffer);
//        latestImage = Bitmap.createBitmap(fullBmp);
//
////        // Define the portion you want
////        int cropLeft   = 100;
////        int cropTop    = 200;
////        int cropWidth  = 500;
////        int cropHeight = 300;
////
////        // Crop it
////        Bitmap regionBmp = Bitmap.createBitmap(fullBmp, cropLeft, cropTop, cropWidth, cropHeight);
//
//        // Close all open resources
//        img.close();
//        fullBmp.recycle();
//        if (virtualDisplay != null) {
//            virtualDisplay.release();
//        }
//        if (projection != null) {
//            projection.stop();
//        }
//        if (imageReader != null) {
//            imageReader.close();
//        }
//
//        saveBitmap(latestImage);
//
////         regionBmp now holds your screen snippet
////        runOnUiThread(() -> showImage(regionBmp));
//    }
//
//    private void saveBitmap(Bitmap bmp) {
//        // 1. Create a file in Pictures/
//        File directory = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
//        if (directory != null && !directory.exists()) {
//            directory.mkdirs();
//        }
//        File file = new File(directory, "screencap_" + System.currentTimeMillis() + ".png");
//
//        // 2. Compress & write
//        try (FileOutputStream out = new FileOutputStream(file)) {
//            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
//        }
//        catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

}

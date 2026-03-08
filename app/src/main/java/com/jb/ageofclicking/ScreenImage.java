package com.jb.ageofclicking;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;

/**
 * Utility class to handle common operations on Bitmap images
 * of the screen.
 * Thread safe so that an image will not be updated during
 * the reading of the previus image.
 */
public class ScreenImage implements Constants {

    private Bitmap image;

    public ScreenImage() {}

    public synchronized void setImage(Bitmap image) {
        if (this.image != null) {
            this.image.recycle();
        }
        this.image = image;
    }

    public synchronized String readPixel(int x, int y) {
        return String.format("#%06X", (0xFFFFFF & image.getPixel(x, y)));
    }

    /**
     * Reads a column of pixels from the screen image start at the given x and y coordinates
     * and goes down the number of pixels. Returns the value of all the pixels.
     *
     * @param startX Of column to read pixel values
     * @param startY Of column to read pixel values
     * @param pixelCount Number of pixels to read
     * @return Array of all the pixel values.
     */
    public synchronized final String[] readPixelColumn(int startX, int startY, int pixelCount) {
        final String[] pixels = new String[pixelCount];
        for (int i = 0; i < pixelCount; i++) {
            pixels[i] = this.readPixel(startX, startY + i);
        }
        return pixels;
    }

    public synchronized void readAndSavePixel(Context context, String key, int x, int y) {
        savePixelToStorage(context, key, readPixel(x, y));
    }

    /**
     * Finds the location of the first occurrence of a pixel
     * with the given colour in the full screen image.
     *
     * @param colour Colour to find
     * @return The [x, y] coordinates of the pixel with a
     * matching colour. [-1, -1] is returned if no matching
     * pixel was found.
     */
    public synchronized int[] getFirstPixelLocation(String colour) {
        // Values have been determined by trial and error
        for (int x = 400; x < 600; x++) {
            for (int y = 1600; y < 1900; y++) {
                if (readPixel(x, y).equals(colour)) {
                    return new int[] { x, y };
                }
            }
        }
        return new int[] { -1, -1 };
    }

    /**
     * Saves the given pixel to the shared storage under the given key.
     *
     * @param context Application context to fetch shared storage
     * @param key To save the pixel under
     * @param pixel Value to save
     */
    private synchronized void savePixelToStorage(Context context, String key, String pixel) {
        SharedPreferences sharedPrefs = context.getSharedPreferences(SHARED_STORE_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedPrefs.edit();
        editor.putString(key, pixel);
        editor.apply();
    }

}

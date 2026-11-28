package com.jb.ageofclicking;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;

/**
 * Utility class to handle common operations on Bitmap images
 * of the screen.
 * Thread safe so that an image will not be updated during
 * the reading of the previous image.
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

    /**
     * Reads a pixel from the screen at the given location.
     *
     * @param x Pixel's x location
     * @param y Pixel's y location
     * @return The colour of the given pixel in hex format. Includes
     * a leading '#' (hash) symbol.
     */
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

    public synchronized int[] searchForCloseCrossButton() {
        // Values have been determined by trial and error
        return searchForPixelWithinRange(CLOSE_BUTTON_COLOUR, 400, 200, 1600, 300);
    }

    public synchronized int[] searchForLeaveYesPopupButton() {
        // Values have been determined by trial and error
        return searchForPixelWithinRange(CLOSE_BUTTON_COLOUR, 400, 200, 1600, 300);
    }

    /**
     * Finds the location of the first occurrence of a pixel with the given colour in
     * the given range of pixels.
     *
     * @param colour Colour to find
     * @param startX X corner of the top left corner of the box to search for pixel in
     * @param startY Y corner of the top left corner of the box to search for pixel in
     * @param rangeX Width of the bounding box to search for the pixel in
     * @param rangeY Height of the bounding box to search for the pixel in
     * @return The [x, y] coordinates of the pixel with a matching colour.
     * [-1, -1] is returned if no matching pixel was found.
     */
    public synchronized int[] searchForPixelWithinRange(String colour, int startX, int rangeX, int startY, int rangeY) {
        for (int x = startX; x < startX + rangeX; x++) {
            for (int y = startY; y < startY + rangeY; y++) {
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

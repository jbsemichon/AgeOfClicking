package com.jb.ageofclicking;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;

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

    public synchronized void readAndSavePixel(Context context, String key, int x, int y) {
        savePixelToStorage(context, key, readPixel(x, y));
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

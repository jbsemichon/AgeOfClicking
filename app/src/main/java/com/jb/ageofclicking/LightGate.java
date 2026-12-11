package com.jb.ageofclicking;

import android.util.Log;

import lombok.NonNull;

/**
 * Acts as a light gate to detect change in a given column of pixels.
 */
public class LightGate implements Constants {

    private final ImageStore imageStore = ImageStore.getInstance();

    public static final String TAG = "LIGHT_GATE";

    private final String[] initialPixelValues;

    private final int topLeftX;
    private final int topLeftY;
    private final int gateHeight;

    /**
     * The LightGate defines a column of pixels which are to be monitored.
     * The base values of the pixels are
     *
     * @param x Coordinate of the top left corner of the light gate
     * @param y Coordinate of the top left of the light gate
     * @param gateHeight Height of the light gate in pixels
     */
    public LightGate(int x, int y, int gateHeight, @NonNull ScreenImage initialImage) {
        this.topLeftX = x;
        this.topLeftY = y;
        this.gateHeight = gateHeight;
        this.initialPixelValues = initialImage.readPixelColumn(this.topLeftX, this.topLeftY, this.gateHeight);
    }

    /**
     * Detects if the light gate has been broken.
     * Change is detected when any of the pixels monitored by the light gate
     * currently have a different value.
     *
     * @return True if the light gate has been broken. False otherwise.
     */
    public boolean isGateBroken() {
        final ScreenImage lastReadImage = imageStore.getImage();
        final String[] currentPixelValues = lastReadImage.readPixelColumn(this.topLeftX, this.topLeftY, this.gateHeight);
        for (int i = 0; i < this.gateHeight; i++) {
            if (!this.initialPixelValues[i].equals(currentPixelValues[i])) {
                Log.d(TAG, "Light gate was broken at pixel (" + this.topLeftX + ", " + (this.topLeftY + i) + ")");
                Log.d(TAG, "Original value was: " + this.initialPixelValues[i] + ". Current value is: " + currentPixelValues[i]);
                return true;
            }
        }
        return false;
    }

}

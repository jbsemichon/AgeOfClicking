package com.jb.ageofclicking;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.util.Log;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Acts as a light gate to detect change in a given column of pixels.
 */
public class LightGate implements Constants {

    public static final String TAG = "LIGHT_GATE";
    public static final int COLUMN_SIZE = 300;                                          // Height of the light gate in pixels

    public static final String PIXEL_COLUMN_PREFIX = "WAVE_GATE_COLUMN_";

    private final String[] initialPixelValues;

    private final int topLeftX;
    private final int topLeftY;

    /**
     * The LightGate defines a column of pixels which are to be monitored.
     * The base values of the pixels are
     *
     * @param x Coordinate of the top left corner of the light gate
     * @param y Coordinate of the top left of the light gate
     */
    public LightGate(int x, int y) {
        this.topLeftX = x;
        this.topLeftY = y;
        this.initialPixelValues = ClickerMediaProjection.lastImage.readPixelColumn(this.topLeftX, this.topLeftY, LightGate.COLUMN_SIZE);
    }

    /**
     * Detects if the light gate has been broken.
     * Change is detected when any of the pixels monitored by the light gate
     * currently have a different value.
     *
     * @return True if the light gate has been broken. False otherwise.
     */
    public boolean isGateBroken() {
        final String[] currentPixelValues = ClickerMediaProjection.lastImage.readPixelColumn(this.topLeftX, this.topLeftY, LightGate.COLUMN_SIZE);
        for (int i = 0; i < LightGate.COLUMN_SIZE; i++) {
            if (!this.initialPixelValues[i].equals(currentPixelValues[i])) {
                return true;
            }
        }
        return false;
    }

}

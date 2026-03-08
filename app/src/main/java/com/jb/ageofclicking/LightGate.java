package com.jb.ageofclicking;

import android.content.Context;
import android.content.SharedPreferences;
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

    private final List<String> initialPixelValues;
    private final SharedPreferences sharedPrefs;

    public LightGate(Context context) {
        sharedPrefs = context.getSharedPreferences(SHARED_STORE_NAME, Context.MODE_PRIVATE);
        ArrayList<String> modifiablePixels = new ArrayList<>(LightGate.COLUMN_SIZE);
        for (int i = 0; i < LightGate.COLUMN_SIZE; i++) {
            modifiablePixels.add(i, sharedPrefs.getString(PIXEL_COLUMN_PREFIX + i, "#000000"));
        }
        initialPixelValues = Collections.unmodifiableList(modifiablePixels);
    }

    /**
     * Detects if the light gate has been broken.
     * Change is detected when any of the pixels monitored by the light gate
     * currently have a different value.
     *
     * @return True if the light gate has been broken. False otherwise.
     */
    public boolean isGateBroken() {
        for (int i = 0; i < LightGate.COLUMN_SIZE; i++) {
            if (!sharedPrefs.getString(PIXEL_COLUMN_PREFIX + i, "#000000").equals(initialPixelValues.get(i))) {
                return true;
            }
        }
        return false;
    }

}

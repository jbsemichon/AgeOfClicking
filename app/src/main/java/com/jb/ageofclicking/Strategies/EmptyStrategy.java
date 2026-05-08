package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Strategy;

public class EmptyStrategy extends Strategy {

    public EmptyStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
    }
}

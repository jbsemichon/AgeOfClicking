package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Strategy;

/**
 * Spawns the hero, waits for it to win the game
 * before returning to the same battle and restarting.
 */
public class HeroOnlyStrategy extends Strategy {

    public HeroOnlyStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);

        this.strategy = new CallableFunction[] {
            this.strategySteps::beginGame,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndFullScreen,
            this.strategySteps::clickToPreviousBattle,
            this.strategySteps::beginGame
        };
    }
}

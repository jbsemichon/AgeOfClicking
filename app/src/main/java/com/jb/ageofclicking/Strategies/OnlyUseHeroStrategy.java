package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Constants;
import com.jb.ageofclicking.Strategy;

/**
 * Waits for around half of the game duration before
 * spawning the hero and waiting for the game to end.
 */
public class OnlyUseHeroStrategy extends Strategy {

    public OnlyUseHeroStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
        this.delayBetweenRuns = Constants.GAME_DURATION / 2;

        this.setup = new CallableFunction[] {
            this.strategySteps::beginGame
        };

        this.strategy = new CallableFunction[] {
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndPixel,
            this.strategySteps::endGame,
            this.strategySteps::clickToPreviousBattle,
        };

    }

}

package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Constants;
import com.jb.ageofclicking.Strategy;

/**
 * Waits for the basic game duration before using the third skill
 * and launching the hero. Will auto-detect when the game has ended
 * before closing it and returning to the previous battle.
 * Relies on push skill being in third slot and no additional
 * screen being displayed after game has ended.
 */
public class BasicStrategy extends Strategy {

    public BasicStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
        this.delayBetweenRuns = Constants.GAME_DURATION;

        this.setup = new CallableFunction[] {
            this.strategySteps::beginGame
        };

        this.strategy = new CallableFunction[] {
            this.strategySteps::clickThirdSkill,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndFullScreen,
            this.strategySteps::clickToPreviousBattle,
            this.strategySteps::beginGame
        };

    }

}



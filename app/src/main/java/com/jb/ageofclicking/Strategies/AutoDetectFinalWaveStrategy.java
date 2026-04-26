package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Constants;
import com.jb.ageofclicking.Strategy;

/**
 * Auto-detects when the final wave is being launched before
 * using the third skill and spawning the hero.
 * Relies on push skill being in third slot and no additional
 * screen being displayed after game has ended.
 */
public class AutoDetectFinalWaveStrategy extends Strategy {

    public AutoDetectFinalWaveStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
        this.delayBetweenRuns = 5;

        this.setup = new CallableFunction[] {
            this.strategySteps::beginGame
        };

        this.strategy = new CallableFunction[] {
            this.strategySteps::detectFinalWave,
            this.strategySteps::clickThirdSkill,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndPixel,
            this.strategySteps::endGame,
            this.strategySteps::clickToPreviousBattle
        };

    }

}

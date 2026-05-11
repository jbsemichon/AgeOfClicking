package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Strategy;

/**
 * Starts the first battle and instantly spawns the hero.
 * Waits for the battle to be won and skips the entire timeline
 * before repeating on following timeline.
 */
public class TimelineRushStrategy extends Strategy {

    public TimelineRushStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
        this.strategy = new CallableFunction[] {
            this.strategySteps::beginGame,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndPixel,
            this.strategySteps::endGame,
            this.strategySteps::skipTimeline,
            this.strategySteps::launchNewTimeline,
            this.strategySteps::clickToBattleMenu
        };
    }

}

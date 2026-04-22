package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Strategy;

public class DungeonFarmStrategy extends Strategy {

    public DungeonFarmStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
        this.strategy = new CallableFunction[] {
            this.strategySteps::startDungeon,
            this.strategySteps::detectWaveCrest,
            this.strategySteps::clickThirdSkill,
            this.strategySteps::leaveBattle
        };
    }

    //    /**
//     * Since the hero farming strategy has some initialisation steps,
//     * it can't be executed in a loop. Therefore, group the repeatable steps here.
//     */
//    private void farmLegendsDungeonStrategyStepsLoop() {
//        scheduleSteps(new CallableFunction[] {
//            this::startDungeon,
//            this::detectWaveCrest,
//            this::clickThirdSkill,
//            this::leaveBattle,
//            this::farmLegendsDungeonStrategyStepsLoop
//        }, 1);
//    }


}

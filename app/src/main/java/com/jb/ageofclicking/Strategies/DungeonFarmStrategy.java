package com.jb.ageofclicking.Strategies;

import android.content.SharedPreferences;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Strategy;

public class DungeonFarmStrategy extends Strategy {

    public DungeonFarmStrategy(ClickerService gestureService, SharedPreferences sharedPreferences) {
        super(gestureService, sharedPreferences);
        this.strategySteps.clickToDungeonsMenu();
        this.strategySteps.clickOnLegendsDungeon();
        this.strategy = new CallableFunction[] {
            this.strategySteps::startDungeon,
            this.strategySteps::detectWaveCrest,
            this.strategySteps::clickThirdSkill,
            this.strategySteps::leaveBattle
        };
    }

}

package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Constants;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Waits for the basic game duration before using the third skill
 * and launching the hero. Will auto-detect when the game has ended
 * before closing it and returning to the previous battle.
 * Relies on push skill being in third slot and no additional
 * screen being displayed after game has ended.
 */



public class BasicStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Basic",
        """
        Waits for the basic game duration before using the third skill and launching the hero. Will auto-detect when the game has ended before closing it and returning to the previous battle. Relies on push skill being in third slot and no additional screen being displayed after game has ended.
        """,
        R.drawable.ic_strategy_basic,
        BasicStrategy::new
    );

    public BasicStrategy(ClickerService gestureService) {
        super(gestureService);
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



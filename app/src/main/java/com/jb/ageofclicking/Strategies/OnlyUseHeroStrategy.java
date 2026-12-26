package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.Constants;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Waits for around half of the game duration before
 * spawning the hero and waiting for the game to end.
 */
public class OnlyUseHeroStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Only use hero",
        """
        Waits for around half of the game duration before spawning the hero and waiting for the game to end.
        """,
        R.drawable.ic_strategy_only_use_hero,
        OnlyUseHeroStrategy::new
    );

    public OnlyUseHeroStrategy(ClickerService gestureService) {
        super(gestureService);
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

package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Spawns the hero, waits for it to win the game
 * before returning to the same battle and restarting.
 */
public class HeroOnlyStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Hero only",
        """
        Spawns the hero, waits for it to win the game before returning to the same battle and restarting.
        """,
        R.drawable.ic_strategy_hero_only,
        HeroOnlyStrategy::new
    );

    public HeroOnlyStrategy(ClickerService gestureService) {
        super(gestureService);

        this.strategy = new CallableFunction[] {
            this.strategySteps::beginGame,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndFullScreen,
            this.strategySteps::clickToPreviousBattle,
            this.strategySteps::beginGame
        };
    }
}

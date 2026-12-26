package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Spawns one basic unit (assumes all units are unlocked)
 * before clicking on every skill and launching the hero.
 * Waits for the game to end before returning to the same
 * battle and restarting.
 */
public class AllSkillsStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "All skills",
        """
        Spawns one basic unit (assumes all units are unlocked) before clicking on every skill and launching the hero. Waits for the game to end before returning to the same battle and restarting.
        """,
        R.drawable.ic_strategy_all_skills,
        AllSkillsStrategy::new
    );

    public AllSkillsStrategy(ClickerService gestureService) {
        super(gestureService);
        this.delayBetweenRuns = 1;

        this.setup = new CallableFunction[] {
            this.strategySteps::beginGame
        };

        this.strategy = new CallableFunction[] {
            this.strategySteps::spawnFirstUnit,
            this.strategySteps::clickFirstSkill,
            this.strategySteps::clickSecondSkill,
            this.strategySteps::clickThirdSkill,
            this.strategySteps::spawnHero,
            this.strategySteps::detectGameEndFullScreen,
            this.strategySteps::clickToPreviousBattle,
            this.strategySteps::beginGame
        };

    }
}

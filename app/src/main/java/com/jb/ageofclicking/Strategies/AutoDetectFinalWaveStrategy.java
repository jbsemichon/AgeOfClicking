package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Auto-detects when the final wave is being launched before
 * using the third skill and spawning the hero.
 * Relies on push skill being in third slot and no additional
 * screen being displayed after game has ended.
 */
public class AutoDetectFinalWaveStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Auto detect final wave",
        """
        Auto-detects when the final wave is being launched before using the third skill and spawning the hero. Relies on push skill being in third slot and no additional screen being displayed after game has ended.
        """,
        R.drawable.ic_strategy_auto_detect_final_wave,
        AutoDetectFinalWaveStrategy::new
    );

    public AutoDetectFinalWaveStrategy(ClickerService gestureService) {
        super(gestureService);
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

package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.CallableFunction;
import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

/**
 * Navigates to the Legends dungeon and continuously enters it,
 * waits for the wave to reach a certain point before using the third
 * skill to clear all enemies. Then leaves the game and repeats.
 * Assumes the third skill can kill enemies on its own. Best to put
 * push skill there.
 * Used to farm skulls when the push skill can kill all but one enemy
 * types so many enemies can be killed quickly without completing the
 * dungeon.
 */
public class DungeonFarmStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Dungeon farm",
        """
        Navigates to the Legends dungeon and continuously enters it, waits for the wave to reach a certain point before using the third skill to clear all enemies. Then leaves the game and repeats. Assumes the third skill can kill enemies on its own. Best to put push skill there. Used to farm skulls when the push skill can kill all but one enemy types so many enemies can be killed quickly without completing the dungeon.
        """,
        R.drawable.ic_strategy_dungeon_farm,
        DungeonFarmStrategy::new
    );

    public DungeonFarmStrategy(ClickerService gestureService) {
        super(gestureService);

        this.setup = new CallableFunction[] {
            this.strategySteps::clickToDungeonsMenu,
            this.strategySteps::clickOnLegendsDungeon
        };

        this.strategy = new CallableFunction[] {
            this.strategySteps::startDungeon,
            this.strategySteps::detectWaveCrest,
            this.strategySteps::clickThirdSkill,
            this.strategySteps::leaveBattle
        };
    }

}

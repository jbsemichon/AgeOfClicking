package com.jb.ageofclicking;

import com.jb.ageofclicking.Strategies.AllSkillsStrategy;
import com.jb.ageofclicking.Strategies.AutoDetectFinalWaveStrategy;
import com.jb.ageofclicking.Strategies.BasicStrategy;
import com.jb.ageofclicking.Strategies.DungeonFarmStrategy;
import com.jb.ageofclicking.Strategies.EmptyStrategy;
import com.jb.ageofclicking.Strategies.HeroOnlyStrategy;
import com.jb.ageofclicking.Strategies.OnlyUseHeroStrategy;
import com.jb.ageofclicking.Strategies.TimelineRushStrategy;

public class StrategyLibrary {

    public static final StrategyDetails[] library = {
        AllSkillsStrategy.strategyDetails,
        AutoDetectFinalWaveStrategy.strategyDetails,
        BasicStrategy.strategyDetails,
        DungeonFarmStrategy.strategyDetails,
        EmptyStrategy.strategyDetails,
        HeroOnlyStrategy.strategyDetails,
        OnlyUseHeroStrategy.strategyDetails,
        TimelineRushStrategy.strategyDetails
    };

    public static final StrategyDetails[] availableStrategies = {
        BasicStrategy.strategyDetails,
        DungeonFarmStrategy.strategyDetails,
        AllSkillsStrategy.strategyDetails,
        TimelineRushStrategy.strategyDetails,
        EmptyStrategy.strategyDetails,
    };

}

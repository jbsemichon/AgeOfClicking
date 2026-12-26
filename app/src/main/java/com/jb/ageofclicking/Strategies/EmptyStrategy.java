package com.jb.ageofclicking.Strategies;

import com.jb.ageofclicking.ClickerService;
import com.jb.ageofclicking.R;
import com.jb.ageofclicking.Strategy;
import com.jb.ageofclicking.StrategyDetails;

public class EmptyStrategy extends Strategy {

    public static StrategyDetails strategyDetails = new StrategyDetails(
        "Empty",
        """
        Does nothing. Very useful for testing ;)
        """,
        R.drawable.ic_strategy_empty,
        EmptyStrategy::new
    );

    public EmptyStrategy(ClickerService gestureService) {
        super(gestureService);
    }
}

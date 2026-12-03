package com.jb.ageofclicking;

import com.jb.ageofclicking.exceptions.StrategyStoppedException;

public interface CallableFunction {

    void runAction() throws StrategyStoppedException;

}

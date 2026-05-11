package com.jb.ageofclicking;

import android.util.Log;

public interface BasicSteps {

    ////////////////////////////////////////////////////////////////////////
    // UI controls
    ////////////////////////////////////////////////////////////////////////

    void updateStepTextField(final String stepValue);
    void updateStrategyCountTextField(final int count);
    void updateStartTimeTextField(final String startTime);
    void updateAverageTimeTextField(final String averageTime);

    ////////////////////////////////////////////////////////////////////////
    // Basic steps
    ////////////////////////////////////////////////////////////////////////

    void spawnFirstUnit();
    void spawnSecondUnit();
    void spawnThirdUnit();
    void clickToPreviousBattle();
    void clickToNextBattle();
    void clickFirstSkill();
    void clickSecondSkill();
    void clickThirdSkill();
    void spawnHero();
    void clickToHeroMenu();
    void clickToDungeonsMenu();
    void clickToBattleMenu();
    void clickOnLegendsDungeon();
    void startDungeon();
    void beginGame();
    void endGame();
    void skipTimeline();

    ////////////////////////////////////////////////////////////////////////
    // Compound steps
    ////////////////////////////////////////////////////////////////////////

    void leaveBattle();
    void detectFinalWave();
    void detectGameEndFullScreen();
    void detectWaveCrest();
    void detectGameEndPixel();
    void launchNewTimeline();

}

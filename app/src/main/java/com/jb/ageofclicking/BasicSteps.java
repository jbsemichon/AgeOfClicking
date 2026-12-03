package com.jb.ageofclicking;

import android.view.View;

import com.jb.ageofclicking.exceptions.StrategyStoppedException;

import org.jetbrains.annotations.NotNull;

public interface BasicSteps {

    ////////////////////////////////////////////////////////////////////////
    // UI controls
    ////////////////////////////////////////////////////////////////////////

    void updateStepTextField(final String stepValue);
    void updateStrategyCountTextField(final int count);
    void updateStartTimeTextField(final String startTime);
    void updateAverageTimeTextField(final String averageTime);
    void updateTextField(final int fieldId, final String fieldValue);
    void updateTextField(final int fieldId, final String fieldValue, @NotNull View view);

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
    void clickToHeroMenu() throws StrategyStoppedException;
    void clickToDungeonsMenu() throws StrategyStoppedException;
    void clickToBattleMenu();
    void clickOnLegendsDungeon();
    void startDungeon() throws StrategyStoppedException;
    void beginGame();
    void endGame();
    void skipTimeline();

    ////////////////////////////////////////////////////////////////////////
    // Compound steps
    ////////////////////////////////////////////////////////////////////////

    void leaveBattle() throws StrategyStoppedException;
    void detectFinalWave() throws StrategyStoppedException;
    void detectGameEndFullScreen() throws StrategyStoppedException;
    void detectWaveCrest() throws StrategyStoppedException;
    void detectGameEndPixel() throws StrategyStoppedException;
    void launchNewTimeline() throws StrategyStoppedException;

}

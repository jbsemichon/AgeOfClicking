package com.jb.ageofclicking.Strategies;

public class PlaceholderStrategy {


    // TODO Need to move these into there respective classes.
    // Storing here for now to clear up the clicker service.

//    /**
//     * Simplest strategy which waits for all waves to have ended
//     * before using the third skill and hero to win the game.
//     * Then closes the game and returns to the previous battle.
//     * Relies on push skill being in third slot and no additional
//     * screen being displayed after game has ended.
//     */
//    private void basicGameStrategy() {
//        beginGame();
//        scheduleSteps(new CallableFunction[] { this::clickThirdSkill, this::spawnHero }, Constants.GAME_DURATION);
//        scheduleSteps(new CallableFunction[] { this::endGame }, Constants.GAME_DURATION + 12);
//        scheduleSteps(new CallableFunction[] { this::clickToPreviousBattle}, Constants.GAME_DURATION + 14);
//    }
//
//    /**
//     * Waits for the basic game duration before using the third skill
//     * and launching the hero. Will auto-detect when the game has ended
//     * before closing it and returning to the previous battle.
//     * Relies on push skill being in third slot and no additional
//     * screen being displayed after game has ended.
//     */
//    private void autoDetectEndStrategy() {
//        beginGame();
//        scheduleSteps(new CallableFunction[] {
//            this::clickThirdSkill,
//            this::spawnHero,
//            this::detectGameEndFullScreen,
//            this::clickToPreviousBattle,
//            this::autoDetectEndStrategy
//        }, Constants.GAME_DURATION);
//    }
//
//    /**
//     * Auto-detects when the final wave is being launched before
//     * using the third skill and spawning the hero.
//     * Relies on push skill being in third slot and no additional
//     * screen being displayed after game has ended.
//     */
//    private void autoDetectFinalWaveStrategy() {
//        beginGame();
//        scheduleSteps(new CallableFunction[] {
//            this::detectFinalWave,
//            this::clickThirdSkill,
//            this::spawnHero,
//            this::detectGameEndPixel,
//            this::endGame,
//            this::clickToPreviousBattle,
//            this::autoDetectFinalWaveStrategy
//        }, 5);
//    }
//
//    /**
//     * Waits for around half of the game duration before
//     * spawning the hero and waiting for the game to end.
//     */
//    private void onlyUseHeroStrategy() {
//        beginGame();
//        scheduleSteps(new CallableFunction[] {
//            this::spawnHero,
//            this::detectGameEndPixel,
//            this::endGame,
//            this::clickToPreviousBattle,
//            this::onlyUseHeroStrategy
//        }, Constants.GAME_DURATION / 2);
//    }
//
//    /**
//     * Navigates to the Legends dungeon and continuously enters it,
//     * waits for the wave to reach a certain point before using the third
//     * skill to clear all enemies. Then leaves the game and repeats.
//     * Assumes the third skill can kill enemies on its own. Best to put
//     * push skill there.
//     * Used to farm skulls when the push skill can kill all but one enemy
//     * types so many enemies can be killed quickly without completing the
//     * dungeon.
//     */
//    private void farmLegendsDungeonStrategy() {
//        clickToDungeonsMenu();
//        clickOnLegendsDungeon();
//        farmLegendsDungeonStrategyStepsLoop();
//    }
//

}

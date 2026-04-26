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

}

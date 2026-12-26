package com.jb.ageofclicking;

public record StrategyDetails(String title, String description, int iconId, Factory factory) {

    @FunctionalInterface
    public interface Factory {
        Strategy create(ClickerService clickerService);
    }
}

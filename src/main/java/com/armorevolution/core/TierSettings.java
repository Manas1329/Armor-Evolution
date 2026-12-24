package com.armorevolution.core;

public final class TierSettings {
    public final int minTypes, maxTypes;
    public final double minBudget, maxBudget;

    public TierSettings(int minTypes, int maxTypes, double minBudget, double maxBudget) {
        this.minTypes = minTypes;
        this.maxTypes = maxTypes;
        this.minBudget = minBudget;
        this.maxBudget = maxBudget;
    }
}

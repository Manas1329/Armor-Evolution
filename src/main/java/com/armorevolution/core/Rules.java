package com.armorevolution.core;

/** Progression numbers shared by server logic and (synced) client display. */
public final class Rules {
    public int maxTier = 5;
    public int mandatoryDiamonds = 4;
    public int[] xpRequired = {512, 1024, 2048, 4096, 8192};
    public double armorPerTier = 1.0D;
    public double toughnessPerTier = 1.0D;
    public String[] whitelist = {
        "minecraft:diamond_helmet", "minecraft:diamond_chestplate",
        "minecraft:diamond_leggings", "minecraft:diamond_boots"
    };

    public int required(int level) {
        return XpMath.required(xpRequired, level);
    }

    public boolean isWhitelisted(String registryName) {
        for (String name : whitelist) {
            if (name.trim().equals(registryName)) return true;
        }
        return false;
    }
}

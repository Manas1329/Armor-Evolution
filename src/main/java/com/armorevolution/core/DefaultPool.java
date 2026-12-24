package com.armorevolution.core;

/** Default balancing data. Everything here can be overridden in the config file. */
public final class DefaultPool {
    private DefaultPool() {}

    /** id,meta,minTier,maxTier(0=none),minCount,maxCount,costPerItem */
    public static final String[] ENTRIES = {
        "minecraft:iron_ingot,0,1,3,32,128,1",
        "minecraft:gold_ingot,0,1,3,16,64,2",
        "minecraft:diamond,0,1,0,2,16,8",
        "minecraft:emerald,0,1,4,4,32,3",
        "minecraft:obsidian,0,1,4,8,48,2",
        "minecraft:iron_block,0,2,4,4,24,9",
        "minecraft:gold_block,0,2,4,2,16,18",
        "minecraft:quartz,0,3,0,32,128,1",
        "minecraft:netherbrick,0,3,4,32,128,0.5",
        "minecraft:magma_cream,0,3,0,8,32,4",
        "minecraft:blaze_rod,0,3,0,8,32,6",
        "minecraft:emerald_block,0,3,0,2,24,27",
        "minecraft:diamond_block,0,3,0,1,10,72",
        "minecraft:ghast_tear,0,3,0,3,12,16",
        "minecraft:skull,1,4,0,1,3,80",
        "minecraft:ender_pearl,0,4,0,8,32,6",
        "minecraft:ender_eye,0,4,0,8,32,10",
        "minecraft:chorus_fruit,0,4,0,16,64,2",
        "minecraft:dragon_breath,0,4,0,3,12,20",
        "minecraft:shulker_shell,0,4,0,2,12,32",
        "minecraft:end_crystal,0,4,0,2,8,48",
        "minecraft:nether_star,0,5,0,1,2,256"
    };

    public static final int[] MIN_TYPES = {3, 4, 5, 6, 7};
    public static final int[] MAX_TYPES = {3, 5, 6, 8, 9};
    public static final double[] MIN_BUDGET = {100, 220, 450, 850, 1500};
    public static final double[] MAX_BUDGET = {140, 300, 600, 1100, 2000};
}

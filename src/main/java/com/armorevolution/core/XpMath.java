package com.armorevolution.core;

/** XP arithmetic. No Minecraft types, so it can be unit tested. */
public final class XpMath {
    private XpMath() {}

    /** XP = ceil(durability actually lost * multiplier). */
    public static int gain(int durabilityLost, double multiplier) {
        if (durabilityLost <= 0 || !(multiplier > 0)) return 0;
        double xp = Math.ceil(durabilityLost * multiplier - 1.0E-9);
        return xp >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) xp;
    }

    /** Adds XP without ever passing the threshold (no overflow XP). */
    public static int add(int current, int gain, int required) {
        long total = (long) Math.max(0, current) + Math.max(0, gain);
        return (int) Math.min(total, Math.max(0, required));
    }

    /** Threshold for level -> level+1. Levels past the table keep doubling. */
    public static int required(int[] table, int level) {
        if (table == null || table.length == 0) table = new int[] {512};
        int index = Math.max(0, level);
        if (index < table.length) return Math.max(1, table[index]);
        long value = Math.max(1, table[table.length - 1]);
        for (int i = table.length - 1; i < index && value < Integer.MAX_VALUE; i++) value *= 2;
        return (int) Math.min(value, Integer.MAX_VALUE);
    }
}

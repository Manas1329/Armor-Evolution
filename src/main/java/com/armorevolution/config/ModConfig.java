package com.armorevolution.config;

import com.armorevolution.core.DefaultPool;
import com.armorevolution.core.Rules;
import com.armorevolution.core.TierSettings;
import java.io.File;
import net.minecraftforge.common.config.Configuration;

/** Loads config/armorevolution.cfg. Changes take effect after a game restart. */
public final class ModConfig {
    private ModConfig() {}

    public static final Rules rules = new Rules();
    public static double xpMultiplier = 4.0D;
    public static double minimumDamage = 1.0D;
    public static String[] ignoredDamageTypes = {"cactus", "inFire", "lava", "hotFloor"};
    public static boolean randomizedRecipes = true;
    public static boolean showTooltips = true;
    public static boolean raiseArmorCap = true;
    public static double quantityMultiplier = 1.0D;
    public static String[] materialPool = DefaultPool.ENTRIES;
    private static int[] minTypes = DefaultPool.MIN_TYPES;
    private static int[] maxTypes = DefaultPool.MAX_TYPES;
    private static double[] minBudget = DefaultPool.MIN_BUDGET;
    private static double[] maxBudget = DefaultPool.MAX_BUDGET;

    public static void load(File file) {
        Configuration cfg = new Configuration(file);
        cfg.load();

        xpMultiplier = cfg.get("experience", "xpMultiplier", xpMultiplier,
                "XP = ceil(armor durability lost * this value)", 0.01D, 1000.0D).getDouble();
        minimumDamage = cfg.get("experience", "minimumDamage", minimumDamage,
                "Hits weaker than this (before armor) give no XP", 0.0D, 1000.0D).getDouble();
        ignoredDamageTypes = cfg.get("experience", "ignoredDamageTypes", ignoredDamageTypes,
                "Damage types that never give XP (anti-farming)").getStringList();

        rules.maxTier = cfg.get("progression", "maxTier", rules.maxTier, "Highest tier", 1, 20).getInt();
        rules.xpRequired = cfg.get("progression", "xpRequired", rules.xpRequired,
                "XP for tier 0->1, 1->2, ... Tiers past the end of the list keep doubling").getIntList();
        rules.armorPerTier = cfg.get("progression", "armorPerTier", rules.armorPerTier,
                "Armor points per tier per piece", 0.0D, 100.0D).getDouble();
        rules.toughnessPerTier = cfg.get("progression", "toughnessPerTier", rules.toughnessPerTier,
                "Armor toughness per tier per piece", 0.0D, 100.0D).getDouble();
        rules.whitelist = cfg.get("progression", "armorWhitelist", rules.whitelist,
                "Registry names of armor items that can evolve").getStringList();
        raiseArmorCap = cfg.get("progression", "raiseArmorCap", raiseArmorCap,
                "Vanilla caps armor at 30 and toughness at 20; true lifts both caps").getBoolean();

        randomizedRecipes = cfg.get("recipes", "randomized", randomizedRecipes,
                "false: every piece of the same type and tier asks for the same materials").getBoolean();
        quantityMultiplier = cfg.get("recipes", "quantityMultiplier", quantityMultiplier,
                "Scales all material quantities and budgets", 0.05D, 4.0D).getDouble();
        minTypes = cfg.get("recipes", "minTypes", minTypes, "Fewest ingredient types, per tier").getIntList();
        maxTypes = cfg.get("recipes", "maxTypes", maxTypes, "Most ingredient types, per tier").getIntList();
        minBudget = cfg.get("recipes", "minBudget", minBudget, "Lowest total difficulty, per tier").getDoubleList();
        maxBudget = cfg.get("recipes", "maxBudget", maxBudget, "Highest total difficulty, per tier").getDoubleList();
        materialPool = cfg.get("recipes", "materialPool", materialPool,
                "id,meta,minTier,maxTier(0=none),minCount,maxCount,costPerItem").getStringList();

        showTooltips = cfg.get("client", "showTooltips", showTooltips, "Show evolution info on armor").getBoolean();

        if (cfg.hasChanged()) cfg.save();
    }

    /** Settings for the recipe that upgrades to targetTier (1-based). */
    public static TierSettings tierSettings(int targetTier) {
        int i = Math.max(0, targetTier - 1);
        // Tiers beyond the configured lists get 25% more budget each.
        int extra = Math.max(0, i - (Math.min(minBudget.length, maxBudget.length) - 1));
        double scale = Math.pow(1.25D, extra);
        return new TierSettings(pick(minTypes, i, 3), pick(maxTypes, i, 3),
                pick(minBudget, i, 100) * scale, pick(maxBudget, i, 140) * scale);
    }

    private static int pick(int[] a, int i, int fallback) {
        return a.length == 0 ? fallback : a[Math.min(i, a.length - 1)];
    }

    private static double pick(double[] a, int i, double fallback) {
        return a.length == 0 ? fallback : a[Math.min(i, a.length - 1)];
    }
}

package com.armorevolution.config;

import com.armorevolution.core.DefaultPool;
import com.armorevolution.core.Rules;
import com.armorevolution.core.TierSettings;
import java.io.File;
import net.minecraftforge.common.config.Configuration;

/**
 * Manages server/gameplay config (armorevolution.cfg) and client/appearance config
 * (armorevolution-client.cfg) using Forge 1.12.2's Configuration API.
 */
public final class ModConfig {
    private ModConfig() {}

    private static File serverFile;
    private static File clientFile;

    public static final Rules rules = new Rules();

    // Preset
    public static String activePreset = "Standard"; // Casual, Standard, Hardcore, Custom

    // General (Server)
    public static boolean enableMod = true;
    public static boolean enableXpProgression = true;
    public static boolean enableWorkstation = true;
    public static boolean randomizedRecipes = true;

    // Appearance (Client)
    public static boolean darkTheme = true;
    public static String accentColor = "Blue"; // Blue, Cyan, Purple, Green, Gold
    public static boolean showTooltips = true;
    public static boolean showDetailedStats = true;
    public static boolean showXpNotifications = true;
    public static boolean showUpgradeParticles = true;
    public static boolean showUpgradeSound = true;
    public static boolean showXpGainParticles = false;

    // Experience (Server)
    public static double xpMultiplier = 1.0D;
    public static int minXpPerHit = 1;
    public static int maxXpPerHit = 100;
    public static double minimumDamage = 1.0D;
    public static boolean xpFromExplosions = true;
    public static boolean xpFromFireLava = true;
    public static boolean xpFromFall = false;
    public static boolean xpFromEnvironmental = false;
    public static boolean xpFromPlayerAttacks = false;
    public static boolean stopXpAtCap = true;
    public static boolean allowXpOverflow = false;
    public static String[] ignoredDamageTypes = {"cactus", "hotFloor"};

    // Evolution (Server)
    public static boolean repairAfterUpgrade = true;
    public static boolean preserveEnchantments = true;
    public static boolean preserveCustomNames = true;
    public static boolean allowBeyondDefaultCap = false;
    public static boolean raiseArmorCap = true;

    // Recipes (Server)
    public static String recipeDifficulty = "Normal"; // Easy, Normal, Hard
    public static double quantityMultiplier = 0.65D;
    public static int minIngredientTypes = 3;
    public static int maxIngredientTypes = 9;
    public static boolean allowAdditionalDiamonds = true;
    public static boolean allowDiamondBlocks = true;
    public static boolean allowNetherMaterials = true;
    public static boolean allowEndMaterials = true;
    public static boolean allowBossMaterials = true;
    public static String[] materialPool = DefaultPool.ENTRIES;
    private static int[] minTypes = DefaultPool.MIN_TYPES;
    private static int[] maxTypes = DefaultPool.MAX_TYPES;
    private static double[] minBudget = DefaultPool.MIN_BUDGET;
    private static double[] maxBudget = DefaultPool.MAX_BUDGET;

    // Compatibility (Server)
    public static boolean enableModdedArmor = false;
    public static boolean allowAllArmor = false;
    public static boolean requireDiamondMaterial = true;
    public static boolean trackPiecesIndependently = true;

    // Effects & Notifications (Client)
    public static boolean playReinforcementSound = true;
    public static boolean showReinforcementParticles = true;
    public static boolean showXpGainNotifications = true;
    public static boolean showSuccessNotification = true;
    public static boolean showFailedNotification = true;

    // Advanced (Server)
    public static boolean debugLogging = false;
    public static boolean xpDetailsInChat = false;
    public static boolean enableAdminCommands = true;
    public static int commandPermissionLevel = 2;
    public static boolean allowCustomPools = true;

    public static void load(File suggestedServerFile) {
        serverFile = suggestedServerFile;
        clientFile = new File(suggestedServerFile.getParentFile(), "armorevolution-client.cfg");
        reload();
    }

    public static void reload() {
        if (serverFile != null) {
            Configuration cfg = new Configuration(serverFile);
            cfg.load();

            activePreset = cfg.getString("activePreset", "general", activePreset,
                    "Active progression preset: Casual, Standard, Hardcore, or Custom");
            enableMod = cfg.getBoolean("enableMod", "general", enableMod,
                    "Master toggle for Armor Evolution");
            enableXpProgression = cfg.getBoolean("enableXpProgression", "general", enableXpProgression,
                    "Allow armor to gain XP from qualifying hits");
            enableWorkstation = cfg.getBoolean("enableWorkstation", "general", enableWorkstation,
                    "Allow using the Armory workstation");
            randomizedRecipes = cfg.getBoolean("randomizedRecipes", "general", randomizedRecipes,
                    "Generate randomized material recipes per armor piece and tier");

            xpMultiplier = cfg.get("experience", "xpMultiplier", xpMultiplier,
                    "Multiplier for armor XP gained per qualifying hit", 0.1D, 10.0D).getDouble();
            minXpPerHit = cfg.getInt("minXpPerHit", "experience", minXpPerHit, 0, 1000,
                    "Minimum XP awarded per qualifying hit");
            maxXpPerHit = cfg.getInt("maxXpPerHit", "experience", maxXpPerHit, 1, 10000,
                    "Maximum XP awarded per qualifying hit");
            minimumDamage = cfg.get("experience", "minimumDamage", minimumDamage,
                    "Hits weaker than this (before armor) give no XP", 0.0D, 1000.0D).getDouble();
            xpFromExplosions = cfg.getBoolean("xpFromExplosions", "experience", xpFromExplosions,
                    "Grant XP from explosion damage");
            xpFromFireLava = cfg.getBoolean("xpFromFireLava", "experience", xpFromFireLava,
                    "Grant XP from fire and lava damage");
            xpFromFall = cfg.getBoolean("xpFromFall", "experience", xpFromFall,
                    "Grant XP from fall damage");
            xpFromEnvironmental = cfg.getBoolean("xpFromEnvironmental", "experience", xpFromEnvironmental,
                    "Grant XP from environmental damage (cactus, hot floor, etc.)");
            xpFromPlayerAttacks = cfg.getBoolean("xpFromPlayerAttacks", "experience", xpFromPlayerAttacks,
                    "Grant XP from PvP player attacks");
            stopXpAtCap = cfg.getBoolean("stopXpAtCap", "experience", stopXpAtCap,
                    "Stop awarding XP once the tier requirement is reached");
            allowXpOverflow = cfg.getBoolean("allowXpOverflow", "experience", allowXpOverflow,
                    "Allow XP to overflow past the tier cap");
            ignoredDamageTypes = cfg.getStringList("ignoredDamageTypes", "experience", ignoredDamageTypes,
                    "Damage types that never give XP");

            rules.maxTier = cfg.getInt("maxTier", "evolution", rules.maxTier, 1, 20, "Highest evolution tier");
            rules.xpRequired = cfg.get("evolution", "xpRequired", rules.xpRequired,
                    "XP for tier 0->1, 1->2, ...").getIntList();
            rules.armorPerTier = cfg.get("evolution", "armorPerTier", rules.armorPerTier,
                    "Armor points per tier per piece", 0.0D, 100.0D).getDouble();
            rules.toughnessPerTier = cfg.get("evolution", "toughnessPerTier", rules.toughnessPerTier,
                    "Armor toughness per tier per piece", 0.0D, 100.0D).getDouble();
            repairAfterUpgrade = cfg.getBoolean("repairAfterUpgrade", "evolution", repairAfterUpgrade,
                    "Restore full durability after reinforcement");
            preserveEnchantments = cfg.getBoolean("preserveEnchantments", "evolution", preserveEnchantments,
                    "Preserve enchantments after reinforcement");
            preserveCustomNames = cfg.getBoolean("preserveCustomNames", "evolution", preserveCustomNames,
                    "Preserve custom item names after reinforcement");
            allowBeyondDefaultCap = cfg.getBoolean("allowBeyondDefaultCap", "evolution", allowBeyondDefaultCap,
                    "Allow upgrades beyond the default tier cap");
            raiseArmorCap = cfg.getBoolean("raiseArmorCap", "evolution", raiseArmorCap,
                    "Lift vanilla armor (30) and toughness (20) attribute caps");

            rules.mandatoryDiamonds = cfg.getInt("mandatoryDiamonds", "recipes", rules.mandatoryDiamonds, 0, 64,
                    "Mandatory diamonds required in the dedicated diamond slot");
            recipeDifficulty = cfg.getString("recipeDifficulty", "recipes", recipeDifficulty,
                    "Recipe difficulty preset: Easy, Normal, Hard");
            quantityMultiplier = cfg.get("recipes", "quantityMultiplier", quantityMultiplier,
                    "Scales all material quantities and budgets", 0.1D, 4.0D).getDouble();
            minIngredientTypes = cfg.getInt("minIngredientTypes", "recipes", minIngredientTypes, 1, 9,
                    "Global minimum ingredient types");
            maxIngredientTypes = cfg.getInt("maxIngredientTypes", "recipes", maxIngredientTypes, 1, 9,
                    "Global maximum ingredient types");
            allowAdditionalDiamonds = cfg.getBoolean("allowAdditionalDiamonds", "recipes", allowAdditionalDiamonds,
                    "Allow randomized recipes to also request diamonds");
            allowDiamondBlocks = cfg.getBoolean("allowDiamondBlocks", "recipes", allowDiamondBlocks,
                    "Allow randomized recipes to request diamond blocks");
            allowNetherMaterials = cfg.getBoolean("allowNetherMaterials", "recipes", allowNetherMaterials,
                    "Allow Nether materials in recipe generation");
            allowEndMaterials = cfg.getBoolean("allowEndMaterials", "recipes", allowEndMaterials,
                    "Allow End materials in recipe generation");
            allowBossMaterials = cfg.getBoolean("allowBossMaterials", "recipes", allowBossMaterials,
                    "Allow boss-drop materials in recipe generation");
            minTypes = cfg.get("recipes", "minTypes", minTypes, "Fewest ingredient types, per tier").getIntList();
            maxTypes = cfg.get("recipes", "maxTypes", maxTypes, "Most ingredient types, per tier").getIntList();
            minBudget = cfg.get("recipes", "minBudget", minBudget, "Lowest total difficulty, per tier").getDoubleList();
            maxBudget = cfg.get("recipes", "maxBudget", maxBudget, "Highest total difficulty, per tier").getDoubleList();
            materialPool = cfg.getStringList("materialPool", "recipes", materialPool,
                    "id,meta,minTier,maxTier(0=none),minCount,maxCount,costPerItem");

            enableModdedArmor = cfg.getBoolean("enableModdedArmor", "compatibility", enableModdedArmor,
                    "Allow modded armor items listed in the whitelist");
            allowAllArmor = cfg.getBoolean("allowAllArmor", "compatibility", allowAllArmor,
                    "Allow all armor items (not recommended without balancing)");
            requireDiamondMaterial = cfg.getBoolean("requireDiamondMaterial", "compatibility", requireDiamondMaterial,
                    "Require diamond armor material for evolution");
            trackPiecesIndependently = cfg.getBoolean("trackPiecesIndependently", "compatibility",
                    trackPiecesIndependently, "Track XP and tier per armor piece");
            rules.whitelist = cfg.getStringList("armorWhitelist", "compatibility", rules.whitelist,
                    "Registry names of armor items that can evolve");

            debugLogging = cfg.getBoolean("debugLogging", "advanced", debugLogging,
                    "Enable verbose debug logging");
            xpDetailsInChat = cfg.getBoolean("xpDetailsInChat", "advanced", xpDetailsInChat,
                    "Print detailed XP gain calculations in chat");
            enableAdminCommands = cfg.getBoolean("enableAdminCommands", "advanced", enableAdminCommands,
                    "Enable /armorevolution administrative commands");
            commandPermissionLevel = cfg.getInt("commandPermissionLevel", "advanced", commandPermissionLevel, 0, 4,
                    "Required OP permission level for /armorevolution");
            allowCustomPools = cfg.getBoolean("allowCustomPools", "advanced", allowCustomPools,
                    "Allow custom material pool entries");

            if (cfg.hasChanged()) cfg.save();
        }

        if (clientFile != null) {
            Configuration ccfg = new Configuration(clientFile);
            ccfg.load();

            darkTheme = ccfg.getBoolean("darkTheme", "appearance", darkTheme,
                    "Use Dark Theme (true) or Light Theme (false) in Armory and Config GUIs");
            accentColor = ccfg.getString("accentColor", "appearance", accentColor,
                    "GUI accent colour: Blue, Cyan, Purple, Green, Gold");
            showTooltips = ccfg.getBoolean("showTooltips", "appearance", showTooltips,
                    "Show evolution info tooltips on armor");
            showDetailedStats = ccfg.getBoolean("showDetailedStats", "appearance", showDetailedStats,
                    "Show detailed armor and toughness statistics in the Armory GUI");
            showXpNotifications = ccfg.getBoolean("showXpNotifications", "appearance", showXpNotifications,
                    "Show XP gain notifications");
            showUpgradeParticles = ccfg.getBoolean("showUpgradeParticles", "appearance", showUpgradeParticles,
                    "Show particles on reinforcement");
            showUpgradeSound = ccfg.getBoolean("showUpgradeSound", "appearance", showUpgradeSound,
                    "Play sound on reinforcement");
            showXpGainParticles = ccfg.getBoolean("showXpGainParticles", "appearance", showXpGainParticles,
                    "Show particles when armor gains XP");

            playReinforcementSound = ccfg.getBoolean("playReinforcementSound", "effects", playReinforcementSound,
                    "Play reinforcement sound on successful upgrade");
            showReinforcementParticles = ccfg.getBoolean("showReinforcementParticles", "effects",
                    showReinforcementParticles, "Show reinforcement particles");
            showXpGainNotifications = ccfg.getBoolean("showXpGainNotifications", "effects",
                    showXpGainNotifications, "Show XP gain notifications");
            showSuccessNotification = ccfg.getBoolean("showSuccessNotification", "effects",
                    showSuccessNotification, "Show successful upgrade notification");
            showFailedNotification = ccfg.getBoolean("showFailedNotification", "effects",
                    showFailedNotification, "Show failed upgrade notification");

            if (ccfg.hasChanged()) ccfg.save();
        }
    }

    public static void save() {
        if (serverFile != null) {
            Configuration cfg = new Configuration(serverFile);
            cfg.load();
            cfg.get("general", "activePreset", activePreset).set(activePreset);
            cfg.get("general", "enableMod", enableMod).set(enableMod);
            cfg.get("general", "enableXpProgression", enableXpProgression).set(enableXpProgression);
            cfg.get("general", "enableWorkstation", enableWorkstation).set(enableWorkstation);
            cfg.get("general", "randomizedRecipes", randomizedRecipes).set(randomizedRecipes);

            cfg.get("experience", "xpMultiplier", xpMultiplier).set(xpMultiplier);
            cfg.get("experience", "minXpPerHit", minXpPerHit).set(minXpPerHit);
            cfg.get("experience", "maxXpPerHit", maxXpPerHit).set(maxXpPerHit);
            cfg.get("experience", "xpFromExplosions", xpFromExplosions).set(xpFromExplosions);
            cfg.get("experience", "xpFromFireLava", xpFromFireLava).set(xpFromFireLava);
            cfg.get("experience", "xpFromFall", xpFromFall).set(xpFromFall);
            cfg.get("experience", "xpFromEnvironmental", xpFromEnvironmental).set(xpFromEnvironmental);
            cfg.get("experience", "xpFromPlayerAttacks", xpFromPlayerAttacks).set(xpFromPlayerAttacks);
            cfg.get("experience", "stopXpAtCap", stopXpAtCap).set(stopXpAtCap);
            cfg.get("experience", "allowXpOverflow", allowXpOverflow).set(allowXpOverflow);

            cfg.get("evolution", "maxTier", rules.maxTier).set(rules.maxTier);
            cfg.get("evolution", "armorPerTier", rules.armorPerTier).set(rules.armorPerTier);
            cfg.get("evolution", "toughnessPerTier", rules.toughnessPerTier).set(rules.toughnessPerTier);
            cfg.get("evolution", "repairAfterUpgrade", repairAfterUpgrade).set(repairAfterUpgrade);
            cfg.get("evolution", "preserveEnchantments", preserveEnchantments).set(preserveEnchantments);
            cfg.get("evolution", "preserveCustomNames", preserveCustomNames).set(preserveCustomNames);

            cfg.get("recipes", "mandatoryDiamonds", rules.mandatoryDiamonds).set(rules.mandatoryDiamonds);
            cfg.get("recipes", "recipeDifficulty", recipeDifficulty).set(recipeDifficulty);
            cfg.get("recipes", "quantityMultiplier", quantityMultiplier).set(quantityMultiplier);
            cfg.get("recipes", "allowAdditionalDiamonds", allowAdditionalDiamonds).set(allowAdditionalDiamonds);
            cfg.get("recipes", "allowDiamondBlocks", allowDiamondBlocks).set(allowDiamondBlocks);
            cfg.get("recipes", "allowNetherMaterials", allowNetherMaterials).set(allowNetherMaterials);
            cfg.get("recipes", "allowEndMaterials", allowEndMaterials).set(allowEndMaterials);
            cfg.get("recipes", "allowBossMaterials", allowBossMaterials).set(allowBossMaterials);

            cfg.get("compatibility", "enableModdedArmor", enableModdedArmor).set(enableModdedArmor);
            cfg.get("compatibility", "allowAllArmor", allowAllArmor).set(allowAllArmor);
            cfg.get("compatibility", "requireDiamondMaterial", requireDiamondMaterial).set(requireDiamondMaterial);

            cfg.get("advanced", "debugLogging", debugLogging).set(debugLogging);
            cfg.get("advanced", "xpDetailsInChat", xpDetailsInChat).set(xpDetailsInChat);
            cfg.get("advanced", "enableAdminCommands", enableAdminCommands).set(enableAdminCommands);
            cfg.get("advanced", "commandPermissionLevel", commandPermissionLevel).set(commandPermissionLevel);
            cfg.save();
        }

        if (clientFile != null) {
            Configuration ccfg = new Configuration(clientFile);
            ccfg.load();
            ccfg.get("appearance", "darkTheme", darkTheme).set(darkTheme);
            ccfg.get("appearance", "accentColor", accentColor).set(accentColor);
            ccfg.get("appearance", "showTooltips", showTooltips).set(showTooltips);
            ccfg.get("appearance", "showDetailedStats", showDetailedStats).set(showDetailedStats);
            ccfg.get("appearance", "showXpNotifications", showXpNotifications).set(showXpNotifications);
            ccfg.get("appearance", "showUpgradeParticles", showUpgradeParticles).set(showUpgradeParticles);
            ccfg.get("appearance", "showUpgradeSound", showUpgradeSound).set(showUpgradeSound);
            ccfg.get("appearance", "showXpGainParticles", showXpGainParticles).set(showXpGainParticles);

            ccfg.get("effects", "playReinforcementSound", playReinforcementSound).set(playReinforcementSound);
            ccfg.get("effects", "showReinforcementParticles", showReinforcementParticles).set(showReinforcementParticles);
            ccfg.get("effects", "showXpGainNotifications", showXpGainNotifications).set(showXpGainNotifications);
            ccfg.get("effects", "showSuccessNotification", showSuccessNotification).set(showSuccessNotification);
            ccfg.get("effects", "showFailedNotification", showFailedNotification).set(showFailedNotification);
            ccfg.save();
        }
    }

    /** Applies a gameplay preset without overwriting client appearance preferences. */
    public static void applyPreset(String preset) {
        activePreset = preset;
        if ("Casual".equalsIgnoreCase(preset)) {
            xpMultiplier = 2.0D;
            quantityMultiplier = 0.5D;
            rules.mandatoryDiamonds = 2;
            recipeDifficulty = "Easy";
        } else if ("Hardcore".equalsIgnoreCase(preset)) {
            xpMultiplier = 0.5D;
            quantityMultiplier = 1.5D;
            rules.mandatoryDiamonds = 6;
            recipeDifficulty = "Hard";
        } else if ("Standard".equalsIgnoreCase(preset)) {
            xpMultiplier = 1.0D;
            quantityMultiplier = 0.65D;
            rules.mandatoryDiamonds = 4;
            recipeDifficulty = "Normal";
        }
    }

    public static void resetToDefaults() {
        applyPreset("Standard");
        enableMod = true;
        enableXpProgression = true;
        enableWorkstation = true;
        randomizedRecipes = true;
        rules.maxTier = 5;
        rules.armorPerTier = 1.0D;
        rules.toughnessPerTier = 1.0D;
        repairAfterUpgrade = true;
        preserveEnchantments = true;
        preserveCustomNames = true;
        allowAdditionalDiamonds = true;
        allowDiamondBlocks = true;
        allowNetherMaterials = true;
        allowEndMaterials = true;
        allowBossMaterials = true;
        darkTheme = true;
        accentColor = "Blue";
        showTooltips = true;
        showDetailedStats = true;
        playReinforcementSound = true;
        save();
    }

    /** Settings for the recipe that upgrades to targetTier (1-based). */
    public static TierSettings tierSettings(int targetTier) {
        int i = Math.max(0, targetTier - 1);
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

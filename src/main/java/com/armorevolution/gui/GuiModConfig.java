package com.armorevolution.gui;

import com.armorevolution.config.ModConfig;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class GuiModConfig extends GuiScreen {
    private static final String[] TABS = {
        "General", "Appearance", "Experience", "Evolution",
        "Recipes", "Compatibility", "Effects", "Advanced"
    };
    private static final String[] PRESETS = {"Standard", "Casual", "Hardcore", "Custom"};
    private static final String[] ACCENTS = {"Blue", "Cyan", "Purple", "Green", "Gold"};
    private static final String[] DIFFICULTIES = {"Easy", "Normal", "Hard"};

    private final GuiScreen parent;
    private int activeTab = 0;

    private static final int ID_APPLY = 100;
    private static final int ID_CANCEL = 101;
    private static final int ID_RESET = 102;
    private static final int ID_PRESET = 103;
    private static final int ID_TAB_BASE = 200;
    private static final int ID_OPT_BASE = 300;

    private final List<String> optionTooltips = new ArrayList<String>();
    private final List<GuiButton> optionButtons = new ArrayList<GuiButton>();

    public GuiModConfig(GuiScreen parent) {
        this.parent = parent;
    }

    @Override
    public void initGui() {
        buttonList.clear();
        optionButtons.clear();
        optionTooltips.clear();

        int tabW = Math.min(82, (width - 24) / 4);
        for (int i = 0; i < TABS.length; i++) {
            int row = i / 4;
            int col = i % 4;
            GuiButton tab = new GuiButton(ID_TAB_BASE + i, 12 + col * (tabW + 2), 26 + row * 22, tabW, 20, TABS[i]);
            tab.enabled = (i != activeTab);
            buttonList.add(tab);
        }

        int y = 78;
        int x = width / 2 - 140;
        int w = 280;

        if (activeTab == 0) { // General
            addOption(x, y, w, "Enable Armor Evolution: " + onOff(ModConfig.enableMod),
                    "Master toggle for Armor Evolution.");
            addOption(x, y + 24, w, "Enable XP Progression: " + onOff(ModConfig.enableXpProgression),
                    "Allow armor to gain XP from qualifying hits.");
            addOption(x, y + 48, w, "Enable Armory Workstation: " + onOff(ModConfig.enableWorkstation),
                    "Allow opening and using the Armory block.");
            addOption(x, y + 72, w, "Randomized Recipes: " + onOff(ModConfig.randomizedRecipes),
                    "Generate randomized material recipes per armor piece and tier.");
        } else if (activeTab == 1) { // Appearance
            addOption(x, y, w, "Theme: " + (ModConfig.darkTheme ? "Dark" : "Light"),
                    "Switch between Dark Steel and Light Stone themes.");
            addOption(x, y + 24, w, "Accent Colour: " + ModConfig.accentColor,
                    "Choose GUI accent colour (Blue, Cyan, Purple, Green, Gold).");
            addOption(x, y + 48, w, "Show Armor Tooltips: " + onOff(ModConfig.showTooltips),
                    "Show evolution tier, XP, and bonuses on armor tooltips.");
            addOption(x, y + 72, w, "Show Detailed Stats: " + onOff(ModConfig.showDetailedStats),
                    "Show current and next-tier armor/toughness in the Armory GUI.");
        } else if (activeTab == 2) { // Experience
            addOption(x, y, w, String.format("XP Multiplier: %.1fx", ModConfig.xpMultiplier),
                    "Scales XP gained per qualifying hit (0.1x to 10.0x).");
            addOption(x, y + 24, w, "XP from Explosions: " + onOff(ModConfig.xpFromExplosions),
                    "Grant armor XP when taking explosion damage.");
            addOption(x, y + 48, w, "XP from Fire/Lava: " + onOff(ModConfig.xpFromFireLava),
                    "Grant armor XP when taking fire or lava damage.");
            addOption(x, y + 72, w, "XP from Fall Damage: " + onOff(ModConfig.xpFromFall),
                    "Grant armor XP when taking fall damage.");
            addOption(x, y + 96, w, "Stop XP at Cap: " + onOff(ModConfig.stopXpAtCap),
                    "Stop awarding XP once the tier requirement is reached.");
        } else if (activeTab == 3) { // Evolution
            addOption(x, y, w, "Max Evolution Tier: " + ModConfig.rules.maxTier,
                    "Maximum tier an armor piece can reach (1-10).");
            addOption(x, y + 24, w, String.format("Armor per Tier: +%.1f", ModConfig.rules.armorPerTier),
                    "Bonus armor points added per tier, per piece.");
            addOption(x, y + 48, w, String.format("Toughness per Tier: +%.1f", ModConfig.rules.toughnessPerTier),
                    "Bonus armor toughness added per tier, per piece.");
            addOption(x, y + 72, w, "Repair After Upgrade: " + onOff(ModConfig.repairAfterUpgrade),
                    "Restore full durability when reinforcing armor.");
            addOption(x, y + 96, w, "Preserve Enchantments: " + onOff(ModConfig.preserveEnchantments),
                    "Keep existing enchantments after reinforcement.");
        } else if (activeTab == 4) { // Recipes
            addOption(x, y, w, "Recipe Difficulty: " + ModConfig.recipeDifficulty,
                    "Preset difficulty: Easy, Normal, or Hard.");
            addOption(x, y + 24, w, "Mandatory Diamonds: " + ModConfig.rules.mandatoryDiamonds,
                    "Fixed diamonds required in the dedicated diamond slot.");
            addOption(x, y + 48, w, String.format("Quantity Multiplier: %.2fx", ModConfig.quantityMultiplier),
                    "Scales randomized material quantities (0.25x to 2.0x).");
            addOption(x, y + 72, w, "Allow Nether Materials: " + onOff(ModConfig.allowNetherMaterials),
                    "Include Nether materials in randomized recipes.");
            addOption(x, y + 96, w, "Allow End Materials: " + onOff(ModConfig.allowEndMaterials),
                    "Include End materials in randomized recipes.");
        } else if (activeTab == 5) { // Compatibility
            addOption(x, y, w, "Enable Modded Armor: " + onOff(ModConfig.enableModdedArmor),
                    "Allow modded armor items listed in the whitelist.");
            addOption(x, y + 24, w, "Allow All Armor: " + onOff(ModConfig.allowAllArmor),
                    "Allow all armor items (not recommended without balancing).");
            addOption(x, y + 48, w, "Require Diamond Material: " + onOff(ModConfig.requireDiamondMaterial),
                    "Require diamond armor material for evolution.");
        } else if (activeTab == 6) { // Effects
            addOption(x, y, w, "Play Reinforcement Sound: " + onOff(ModConfig.playReinforcementSound),
                    "Play anvil sound when reinforcement succeeds.");
            addOption(x, y + 24, w, "Show Reinforcement Particles: " + onOff(ModConfig.showReinforcementParticles),
                    "Show visual particles on reinforcement.");
            addOption(x, y + 48, w, "Show XP Notifications: " + onOff(ModConfig.showXpGainNotifications),
                    "Show compact XP gain notifications.");
        } else if (activeTab == 7) { // Advanced
            addOption(x, y, w, "Debug Logging: " + onOff(ModConfig.debugLogging),
                    "Enable verbose debug logging in the console/log.");
            addOption(x, y + 24, w, "Enable Admin Commands: " + onOff(ModConfig.enableAdminCommands),
                    "Enable /armorevolution administrative commands.");
            addOption(x, y + 48, w, "Command Permission Level: " + ModConfig.commandPermissionLevel,
                    "Required OP level (0-4) for /armorevolution.");
        }

        int bottomY = height - 30;
        buttonList.add(new GuiButton(ID_PRESET, 12, bottomY, 105, 20, "Preset: " + ModConfig.activePreset));
        buttonList.add(new GuiButton(ID_RESET, 122, bottomY, 95, 20, "Reset Defaults"));
        buttonList.add(new GuiButton(ID_CANCEL, width - 150, bottomY, 68, 20, "Cancel"));
        buttonList.add(new GuiButton(ID_APPLY, width - 78, bottomY, 66, 20, "Apply"));
    }

    private void addOption(int x, int y, int w, String label, String tooltip) {
        GuiButton btn = new GuiButton(ID_OPT_BASE + optionButtons.size(), x, y, w, 20, label);
        buttonList.add(btn);
        optionButtons.add(btn);
        optionTooltips.add(tooltip);
    }

    private static String onOff(boolean val) {
        return val ? "ON" : "OFF";
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        if (button.id >= ID_TAB_BASE && button.id < ID_TAB_BASE + TABS.length) {
            activeTab = button.id - ID_TAB_BASE;
            initGui();
            return;
        }
        if (button.id == ID_CANCEL) {
            ModConfig.reload();
            mc.displayGuiScreen(parent);
            return;
        }
        if (button.id == ID_APPLY) {
            ModConfig.save();
            mc.displayGuiScreen(parent);
            return;
        }
        if (button.id == ID_RESET) {
            ModConfig.resetToDefaults();
            initGui();
            return;
        }
        if (button.id == ID_PRESET) {
            int idx = (Arrays.asList(PRESETS).indexOf(ModConfig.activePreset) + 1) % PRESETS.length;
            ModConfig.applyPreset(PRESETS[idx]);
            initGui();
            return;
        }
        if (button.id >= ID_OPT_BASE) {
            handleOptionClick(button.id - ID_OPT_BASE);
            initGui();
        }
    }

    private void handleOptionClick(int idx) {
        if (activeTab == 0) {
            if (idx == 0) ModConfig.enableMod = !ModConfig.enableMod;
            else if (idx == 1) ModConfig.enableXpProgression = !ModConfig.enableXpProgression;
            else if (idx == 2) ModConfig.enableWorkstation = !ModConfig.enableWorkstation;
            else if (idx == 3) ModConfig.randomizedRecipes = !ModConfig.randomizedRecipes;
            ModConfig.activePreset = "Custom";
        } else if (activeTab == 1) {
            if (idx == 0) ModConfig.darkTheme = !ModConfig.darkTheme;
            else if (idx == 1) {
                int next = (Arrays.asList(ACCENTS).indexOf(ModConfig.accentColor) + 1) % ACCENTS.length;
                ModConfig.accentColor = ACCENTS[next];
            } else if (idx == 2) ModConfig.showTooltips = !ModConfig.showTooltips;
            else if (idx == 3) ModConfig.showDetailedStats = !ModConfig.showDetailedStats;
        } else if (activeTab == 2) {
            if (idx == 0) {
                ModConfig.xpMultiplier = ModConfig.xpMultiplier >= 5.0D ? 0.5D : ModConfig.xpMultiplier + 0.5D;
            } else if (idx == 1) ModConfig.xpFromExplosions = !ModConfig.xpFromExplosions;
            else if (idx == 2) ModConfig.xpFromFireLava = !ModConfig.xpFromFireLava;
            else if (idx == 3) ModConfig.xpFromFall = !ModConfig.xpFromFall;
            else if (idx == 4) ModConfig.stopXpAtCap = !ModConfig.stopXpAtCap;
            ModConfig.activePreset = "Custom";
        } else if (activeTab == 3) {
            if (idx == 0) ModConfig.rules.maxTier = ModConfig.rules.maxTier >= 10 ? 1 : ModConfig.rules.maxTier + 1;
            else if (idx == 1) ModConfig.rules.armorPerTier = ModConfig.rules.armorPerTier >= 3.0D ? 0.5D : ModConfig.rules.armorPerTier + 0.5D;
            else if (idx == 2) ModConfig.rules.toughnessPerTier = ModConfig.rules.toughnessPerTier >= 3.0D ? 0.5D : ModConfig.rules.toughnessPerTier + 0.5D;
            else if (idx == 3) ModConfig.repairAfterUpgrade = !ModConfig.repairAfterUpgrade;
            else if (idx == 4) ModConfig.preserveEnchantments = !ModConfig.preserveEnchantments;
            ModConfig.activePreset = "Custom";
        } else if (activeTab == 4) {
            if (idx == 0) {
                int next = (Arrays.asList(DIFFICULTIES).indexOf(ModConfig.recipeDifficulty) + 1) % DIFFICULTIES.length;
                ModConfig.recipeDifficulty = DIFFICULTIES[next];
            } else if (idx == 1) {
                ModConfig.rules.mandatoryDiamonds = ModConfig.rules.mandatoryDiamonds >= 8 ? 0 : ModConfig.rules.mandatoryDiamonds + 1;
            } else if (idx == 2) {
                ModConfig.quantityMultiplier = ModConfig.quantityMultiplier >= 2.0D ? 0.25D : ModConfig.quantityMultiplier + 0.25D;
            } else if (idx == 3) ModConfig.allowNetherMaterials = !ModConfig.allowNetherMaterials;
            else if (idx == 4) ModConfig.allowEndMaterials = !ModConfig.allowEndMaterials;
            ModConfig.activePreset = "Custom";
        } else if (activeTab == 5) {
            if (idx == 0) ModConfig.enableModdedArmor = !ModConfig.enableModdedArmor;
            else if (idx == 1) ModConfig.allowAllArmor = !ModConfig.allowAllArmor;
            else if (idx == 2) ModConfig.requireDiamondMaterial = !ModConfig.requireDiamondMaterial;
        } else if (activeTab == 6) {
            if (idx == 0) ModConfig.playReinforcementSound = !ModConfig.playReinforcementSound;
            else if (idx == 1) ModConfig.showReinforcementParticles = !ModConfig.showReinforcementParticles;
            else if (idx == 2) ModConfig.showXpGainNotifications = !ModConfig.showXpGainNotifications;
        } else if (activeTab == 7) {
            if (idx == 0) ModConfig.debugLogging = !ModConfig.debugLogging;
            else if (idx == 1) ModConfig.enableAdminCommands = !ModConfig.enableAdminCommands;
            else if (idx == 2) ModConfig.commandPermissionLevel = (ModConfig.commandPermissionLevel + 1) % 5;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int bg = ModConfig.darkTheme ? 0xFF1A1D24 : 0xFFD8DCE4;
        int header = ModConfig.darkTheme ? 0xFF232730 : 0xFFC2C8D4;
        int titleColor = ModConfig.darkTheme ? 0xFFE6ECF5 : 0xFF1E222A;
        drawRect(0, 0, width, height, bg);
        drawRect(0, 0, width, 22, header);
        drawCenteredString(fontRenderer, "Armor Evolution Configuration", width / 2, 7, titleColor);

        super.drawScreen(mouseX, mouseY, partialTicks);

        for (int i = 0; i < optionButtons.size(); i++) {
            GuiButton btn = optionButtons.get(i);
            if (btn.isMouseOver()) {
                drawHoveringText(optionTooltips.get(i), mouseX, mouseY);
                break;
            }
        }
    }
}

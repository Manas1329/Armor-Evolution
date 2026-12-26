package com.armorevolution.gui;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.armor.ArmorData;
import com.armorevolution.container.ContainerArmory;
import com.armorevolution.core.PaymentPlanner;
import com.armorevolution.core.Requirement;
import com.armorevolution.core.Rules;
import com.armorevolution.network.ClientRules;
import com.armorevolution.progression.UpgradeLogic;
import com.armorevolution.recipes.RecipeManager;
import com.armorevolution.util.Format;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.ItemStackHandler;

public class GuiArmory extends GuiContainer {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(ArmorEvolution.MODID, "textures/gui/armory.png");
    private static final int TITLE_COLOR = 0xE6ECF5;
    private static final int TEXT_LIGHT = 0xC8D0DC;
    private static final int TEXT_MUTED = 0x8A94A6;
    private static final int ACCENT_CYAN = 0x4FC3F7;
    private static final int RED = 0xFFFF5555;
    private static final int YELLOW = 0xFFFFCC44;
    private static final int GREEN = 0xFF55DD77;

    private final ContainerArmory container;
    private GuiButton button;

    public GuiArmory(ContainerArmory container) {
        super(container);
        this.container = container;
        this.xSize = 256;
        this.ySize = 234;
    }

    @Override
    public void initGui() {
        super.initGui();
        button = addButton(new GuiButton(ContainerArmory.BUTTON_REINFORCE, guiLeft + 130, guiTop + 33, 68, 20,
                I18n.format("armorevolution.gui.reinforce")));
        updateScreen();
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        button.enabled = UpgradeLogic.evaluate(container.getTile().getInventory(), ClientRules.get())
                == UpgradeLogic.Status.READY;
    }

    @Override
    protected void actionPerformed(GuiButton pressed) throws IOException {
        if (pressed.id == ContainerArmory.BUTTON_REINFORCE) {
            mc.playerController.sendEnchantPacket(inventorySlots.windowId, ContainerArmory.BUTTON_REINFORCE);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        super.drawScreen(mouseX, mouseY, partialTicks);
        if (!renderIngredientTooltip(mouseX, mouseY)) {
            renderHoveredToolTip(mouseX, mouseY);
        }
    }

    private boolean renderIngredientTooltip(int mouseX, int mouseY) {
        Rules rules = ClientRules.get();
        ItemStackHandler inv = container.getTile().getInventory();
        ItemStack armor = inv.getStackInSlot(UpgradeLogic.ARMOR);
        if (!ArmorData.isReady(armor, rules)) return false;
        List<Requirement> recipe = ArmorData.getRecipe(armor, rules);
        if (recipe == null) return false;

        // Mandatory diamond slot tooltip (empty, partial, or full)
        if (isPointInRegion(17, 46, 16, 16, mouseX, mouseY)) {
            int have = inv.getStackInSlot(UpgradeLogic.DIAMOND).getCount();
            int need = UpgradeLogic.MANDATORY_DIAMONDS;
            int remaining = Math.max(0, need - have);
            List<String> tip = new ArrayList<String>();
            tip.add(new ItemStack(Items.DIAMOND).getDisplayName());
            tip.add(I18n.format("armorevolution.gui.mandatory"));
            tip.add("Required: " + need);
            tip.add("Inserted: " + have);
            tip.add("Remaining: " + remaining);
            if (remaining == 0) tip.add("\u00A7aRequirement satisfied");
            drawHoveringText(tip, mouseX, mouseY);
            return true;
        }

        // 3x3 grid tooltips (empty, partial, or full)
        String[] keys = UpgradeLogic.gridKeys(inv);
        int[] counts = UpgradeLogic.gridCounts(inv);
        for (int i = 0; i < recipe.size() && i < 9; i++) {
            int slotX = 60 + (i % 3) * 18;
            int slotY = 17 + (i / 3) * 18;
            if (isPointInRegion(slotX, slotY, 16, 16, mouseX, mouseY)) {
                Requirement r = recipe.get(i);
                Item item = RecipeManager.item(r.id);
                if (item == null) return false;
                int have = PaymentPlanner.supplied(keys, counts, r.key());
                int remaining = Math.max(0, r.count - have);
                List<String> tip = new ArrayList<String>();
                tip.add(new ItemStack(item, 1, r.meta).getDisplayName());
                tip.add("Required: " + r.count);
                tip.add("Inserted: " + have);
                tip.add("Remaining: " + remaining);
                if (remaining == 0) tip.add("\u00A7aRequirement satisfied");
                drawHoveringText(tip, mouseX, mouseY);
                return true;
            }
        }
        return false;
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        Rules rules = ClientRules.get();
        ItemStackHandler inv = container.getTile().getInventory();
        ItemStack armor = inv.getStackInSlot(UpgradeLogic.ARMOR);
        boolean finished = armor.isEmpty();
        if (finished) armor = inv.getStackInSlot(UpgradeLogic.OUTPUT);

        fontRenderer.drawString(I18n.format("tile.armorevolution.armory.name"), 8, 6, TITLE_COLOR);

        // Ghost ingredient slots & slot status highlights
        drawGhostAndSlotStates(inv, armor, rules);

        // Static Tier Counter & Armor Name / Empty State
        boolean hasArmor = ArmorData.isSupported(armor, rules);
        if (hasArmor) {
            int level = ArmorData.getLevel(armor, rules);
            boolean maxed = ArmorData.isMaxed(armor, rules);
            String tier = I18n.format("armorevolution.gui.tier", level, rules.maxTier);
            int tierWidth = fontRenderer.getStringWidth(tier);
            fontRenderer.drawString(fontRenderer.trimStringToWidth(armor.getDisplayName(), 230 - tierWidth),
                    12, 78, TITLE_COLOR);
            fontRenderer.drawString(tier, 244 - tierWidth, 78, ACCENT_CYAN);

            // Static XP Bar (blue, below 3x3 grid)
            int required = ArmorData.getRequiredXp(armor, rules);
            int xp = maxed ? required : ArmorData.getXp(armor, rules);
            drawXpBar(xp, required, maxed);

            // Armor Statistics
            String bonus = I18n.format("armorevolution.gui.bonus",
                    Format.number(level * rules.armorPerTier), Format.number(level * rules.toughnessPerTier));
            fontRenderer.drawString(bonus, 12, 106, TEXT_LIGHT);
            if (!maxed) {
                String next = I18n.format("armorevolution.gui.next",
                        Format.number((level + 1) * rules.armorPerTier),
                        Format.number((level + 1) * rules.toughnessPerTier));
                fontRenderer.drawString(next, 12, 117, ACCENT_CYAN);
            }
        } else {
            String tier = I18n.format("armorevolution.gui.tier", "-", rules.maxTier);
            int tierWidth = fontRenderer.getStringWidth(tier);
            fontRenderer.drawString(I18n.format("armorevolution.status.no_armor"), 12, 78, TEXT_MUTED);
            fontRenderer.drawString(tier, 244 - tierWidth, 78, TEXT_MUTED);
            drawXpBar(0, 0, false);
        }

        // Status Line
        UpgradeLogic.Status status = UpgradeLogic.evaluate(inv, rules);
        String key = status.name().toLowerCase(java.util.Locale.ROOT);
        if (status == UpgradeLogic.Status.NO_ARMOR && finished && !armor.isEmpty()) key = "done";
        if (hasArmor || "done".equals(key)) {
            int statusColor = (status == UpgradeLogic.Status.READY || "done".equals(key)) ? GREEN : RED;
            fontRenderer.drawString(I18n.format("armorevolution.status." + key), 12, 131, statusColor);
        }
    }

    private void drawXpBar(int xp, int required, boolean maxed) {
        int barX = 12;
        int barY = 91;
        int barW = 232;
        int barH = 11;
        drawRect(barX, barY, barX + barW, barY + barH, 0xFF141820);
        if (required > 0) {
            int fillW = maxed ? (barW - 2) : (int) ((long) (barW - 2) * Math.min(xp, required) / required);
            if (fillW > 0) {
                drawRect(barX + 1, barY + 1, barX + 1 + fillW, barY + barH - 1,
                        maxed ? 0xFF3FA0FF : 0xFF2878D8);
            }
        }
        String xpText = required <= 0 ? "XP 0 / 0"
                : (maxed ? "MAX" : "XP " + Format.number(xp) + " / " + Format.number(required));
        drawCenteredString(fontRenderer, xpText, barX + barW / 2, barY + 2, 0xFFFFFF);
    }

    private void drawGhostAndSlotStates(ItemStackHandler inv, ItemStack armor, Rules rules) {
        if (!ArmorData.isReady(armor, rules)) return;
        List<Requirement> recipe = ArmorData.getRecipe(armor, rules);
        if (recipe == null) return;

        // Mandatory diamond slot (17, 46)
        ItemStack diamonds = inv.getStackInSlot(UpgradeLogic.DIAMOND);
        if (diamonds.isEmpty()) {
            drawGhostItem(new ItemStack(Items.DIAMOND), 17, 46, UpgradeLogic.MANDATORY_DIAMONDS);
        } else {
            int color = diamonds.getCount() >= UpgradeLogic.MANDATORY_DIAMONDS ? GREEN : YELLOW;
            drawSlotBorder(17, 46, color);
        }

        // 3x3 grid slots
        String[] keys = UpgradeLogic.gridKeys(inv);
        int[] counts = UpgradeLogic.gridCounts(inv);
        for (int i = 0; i < 9; i++) {
            int slotX = 60 + (i % 3) * 18;
            int slotY = 17 + (i / 3) * 18;
            ItemStack inSlot = inv.getStackInSlot(UpgradeLogic.GRID_START + i);
            if (inSlot.isEmpty()) {
                if (i < recipe.size()) {
                    Requirement r = recipe.get(i);
                    Item item = RecipeManager.item(r.id);
                    if (item != null) {
                        drawGhostItem(new ItemStack(item, 1, r.meta), slotX, slotY, r.count);
                    }
                }
            } else {
                Requirement matched = findRequirement(recipe, UpgradeLogic.key(inSlot));
                if (matched == null) {
                    drawSlotBorder(slotX, slotY, RED);
                } else {
                    int have = PaymentPlanner.supplied(keys, counts, matched.key());
                    drawSlotBorder(slotX, slotY, have >= matched.count ? GREEN : YELLOW);
                }
            }
        }
    }

    private static Requirement findRequirement(List<Requirement> recipe, String key) {
        if (key == null) return null;
        for (Requirement r : recipe) {
            if (r.key().equals(key)) return r;
        }
        return null;
    }

    private void drawSlotBorder(int x, int y, int color) {
        drawRect(x - 1, y - 1, x + 17, y, color);
        drawRect(x - 1, y + 16, x + 17, y + 17, color);
        drawRect(x - 1, y, x, y + 16, color);
        drawRect(x + 16, y, x + 17, y + 16, color);
    }

    private void drawGhostItem(ItemStack stack, int x, int y, int count) {
        RenderHelper.enableGUIStandardItemLighting();
        GlStateManager.enableDepth();
        itemRender.renderItemAndEffectIntoGUI(stack, x, y);
        RenderHelper.disableStandardItemLighting();

        // Fade overlay to make it look like a ghost placeholder
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        drawRect(x, y, x + 16, y + 16, 0x8820242C);

        // Required quantity in bottom-right corner
        String text = String.valueOf(count);
        GlStateManager.pushMatrix();
        GlStateManager.translate(x + 16 - fontRenderer.getStringWidth(text) * 0.75F, y + 10, 200.0F);
        GlStateManager.scale(0.75F, 0.75F, 1.0F);
        fontRenderer.drawStringWithShadow(text, 0, 0, 0xFFE0E6F0);
        GlStateManager.popMatrix();
        GlStateManager.enableDepth();
    }
}

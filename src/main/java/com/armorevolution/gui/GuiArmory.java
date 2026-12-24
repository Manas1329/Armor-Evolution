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
    private static final int TEXT = 0x404040;
    private static final int RED = 0xAA0000;
    private static final int YELLOW = 0x8A6D00;
    private static final int GREEN = 0x007A00;
    private static final int LIST_X = 8;
    private static final int LIST_Y = 106;
    private static final int CELL_W = 48;
    private static final int CELL_H = 17;

    private final ContainerArmory container;
    private GuiButton button;

    /** One ingredient cell: icon plus have/need. */
    private static final class Line {
        final ItemStack icon;
        final int have, need;
        final boolean mandatory;

        Line(ItemStack icon, int have, int need, boolean mandatory) {
            this.icon = icon;
            this.have = have;
            this.need = need;
            this.mandatory = mandatory;
        }
    }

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
        renderHoveredToolTip(mouseX, mouseY);

        List<Line> lines = lines();
        for (int i = 0; i < lines.size(); i++) {
            int x = guiLeft + LIST_X + (i % 5) * CELL_W;
            int y = guiTop + LIST_Y + (i / 5) * CELL_H;
            if (mouseX >= x && mouseX < x + CELL_W && mouseY >= y && mouseY < y + 16) {
                Line line = lines.get(i);
                List<String> tip = new ArrayList<String>();
                tip.add(line.icon.getDisplayName());
                if (line.mandatory) tip.add(I18n.format("armorevolution.gui.mandatory"));
                String state = line.have >= line.need ? "complete" : line.have > 0 ? "partial" : "missing";
                tip.add(I18n.format("armorevolution.gui." + state, line.have, line.need));
                drawHoveringText(tip, mouseX, mouseY);
            }
        }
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

        fontRenderer.drawString(I18n.format("tile.armorevolution.armory.name"), 8, 6, TEXT);

        if (ArmorData.isSupported(armor, rules)) {
            int level = ArmorData.getLevel(armor, rules);
            boolean maxed = ArmorData.isMaxed(armor, rules);
            String tier = I18n.format("armorevolution.gui.tier", level, rules.maxTier);
            int tierWidth = fontRenderer.getStringWidth(tier);
            fontRenderer.drawString(fontRenderer.trimStringToWidth(armor.getDisplayName(), 232 - tierWidth),
                    8, 74, TEXT);
            fontRenderer.drawString(tier, 248 - tierWidth, 74, TEXT);

            int required = ArmorData.getRequiredXp(armor, rules);
            int xp = maxed ? required : ArmorData.getXp(armor, rules);
            drawRect(8, 84, 248, 93, 0xFF373737);
            drawRect(9, 85, 9 + (int) (238L * xp / required), 92, maxed ? 0xFF9B30C0 : 0xFF2E9E2E);
            String xpText = maxed ? "MAX" : "XP " + Format.number(xp) + " / " + Format.number(required);
            drawCenteredString(fontRenderer, xpText, 128, 85, 0xFFFFFF);

            String bonus = I18n.format("armorevolution.gui.bonus",
                    Format.number(level * rules.armorPerTier), Format.number(level * rules.toughnessPerTier));
            if (!maxed) {
                bonus += "  " + I18n.format("armorevolution.gui.next",
                        Format.number((level + 1) * rules.armorPerTier),
                        Format.number((level + 1) * rules.toughnessPerTier));
            }
            fontRenderer.drawString(bonus, 8, 96, TEXT);
        }

        drawMaterials();

        UpgradeLogic.Status status = UpgradeLogic.evaluate(inv, rules);
        String key = status.name().toLowerCase(java.util.Locale.ROOT);
        if (status == UpgradeLogic.Status.NO_ARMOR && finished && !armor.isEmpty()) key = "done";
        fontRenderer.drawString(I18n.format("armorevolution.status." + key), 8, 141,
                status == UpgradeLogic.Status.READY || "done".equals(key) ? GREEN : RED);
    }

    private void drawMaterials() {
        List<Line> lines = lines();
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            int x = LIST_X + (i % 5) * CELL_W;
            int y = LIST_Y + (i / 5) * CELL_H;
            RenderHelper.enableGUIStandardItemLighting();
            itemRender.renderItemAndEffectIntoGUI(line.icon, x, y);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableLighting();
            int color = line.have >= line.need ? GREEN : line.have > 0 ? YELLOW : RED;
            // Small text so "128/128" fits next to the icon.
            GlStateManager.pushMatrix();
            GlStateManager.translate(x + 17, y + 6, 0);
            GlStateManager.scale(0.75F, 0.75F, 1.0F);
            fontRenderer.drawString(Math.min(line.have, line.need) + "/" + line.need, 0, 0, color);
            GlStateManager.popMatrix();
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    /** Mandatory diamonds first, then the stored recipe. Empty until XP is full. */
    private List<Line> lines() {
        List<Line> lines = new ArrayList<Line>();
        Rules rules = ClientRules.get();
        ItemStackHandler inv = container.getTile().getInventory();
        ItemStack armor = inv.getStackInSlot(UpgradeLogic.ARMOR);
        if (!ArmorData.isReady(armor, rules)) return lines;
        List<Requirement> recipe = ArmorData.getRecipe(armor, rules);
        if (recipe == null) return lines;

        ItemStack diamonds = inv.getStackInSlot(UpgradeLogic.DIAMOND);
        lines.add(new Line(new ItemStack(Items.DIAMOND), diamonds.getCount(),
                UpgradeLogic.MANDATORY_DIAMONDS, true));
        String[] keys = UpgradeLogic.gridKeys(inv);
        int[] counts = UpgradeLogic.gridCounts(inv);
        for (Requirement r : recipe) {
            Item item = RecipeManager.item(r.id);
            if (item == null) continue;
            lines.add(new Line(new ItemStack(item, 1, r.meta),
                    PaymentPlanner.supplied(keys, counts, r.key()), r.count, false));
        }
        return lines;
    }
}

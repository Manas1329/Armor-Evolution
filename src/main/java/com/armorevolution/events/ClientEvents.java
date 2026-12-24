package com.armorevolution.events;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.armor.ArmorData;
import com.armorevolution.config.ModConfig;
import com.armorevolution.core.Rules;
import com.armorevolution.init.ModBlocks;
import com.armorevolution.network.ClientRules;
import com.armorevolution.util.Format;
import java.util.List;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = ArmorEvolution.MODID, value = Side.CLIENT)
public final class ClientEvents {
    private ClientEvents() {}

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(Item.getItemFromBlock(ModBlocks.ARMORY), 0,
                new ModelResourceLocation(ModBlocks.ARMORY.getRegistryName(), "inventory"));
    }

    @SubscribeEvent
    public static void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        ClientRules.set(null);
    }

    /** Appends lines only; existing tooltip text is left alone. */
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        Rules rules = ClientRules.get();
        if (!ModConfig.showTooltips || !ArmorData.isSupported(stack, rules)) return;

        List<String> tip = event.getToolTip();
        int level = ArmorData.getLevel(stack, rules);
        tip.add(TextFormatting.GOLD + I18n.format("armorevolution.tooltip.tier", level, rules.maxTier));
        if (level > 0) {
            tip.add(TextFormatting.BLUE + I18n.format("armorevolution.tooltip.armor",
                    Format.number(level * rules.armorPerTier)));
            tip.add(TextFormatting.BLUE + I18n.format("armorevolution.tooltip.toughness",
                    Format.number(level * rules.toughnessPerTier)));
        }
        if (ArmorData.isMaxed(stack, rules)) {
            tip.add(TextFormatting.LIGHT_PURPLE + I18n.format("armorevolution.tooltip.max"));
            return;
        }
        int xp = ArmorData.getXp(stack, rules);
        int required = ArmorData.getRequiredXp(stack, rules);
        tip.add(TextFormatting.GRAY + I18n.format("armorevolution.tooltip.xp",
                Format.number(xp), Format.number(required)));
        int filled = (int) (20L * xp / required);
        StringBuilder bar = new StringBuilder(TextFormatting.GREEN.toString());
        for (int i = 0; i < 20; i++) {
            if (i == filled) bar.append(TextFormatting.DARK_GRAY);
            bar.append('|');
        }
        tip.add(bar.append(' ').append(TextFormatting.GRAY).append(100L * xp / required).append('%').toString());
        if (xp >= required) {
            tip.add(TextFormatting.GREEN + I18n.format("armorevolution.tooltip.available"));
        }
    }
}

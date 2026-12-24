package com.armorevolution.init;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.blocks.BlockArmory;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = ArmorEvolution.MODID)
public final class ModBlocks {
    public static final Block ARMORY = new BlockArmory();

    private ModBlocks() {}

    @SubscribeEvent
    public static void registerBlocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().register(ARMORY);
    }

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(new ItemBlock(ARMORY).setRegistryName(ARMORY.getRegistryName()));
    }
}

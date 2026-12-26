package com.armorevolution;

import com.armorevolution.armor.ArmorAttributes;
import com.armorevolution.command.CommandArmorEvolution;
import com.armorevolution.config.ModConfig;
import com.armorevolution.network.NetworkHandler;
import com.armorevolution.proxy.CommonProxy;
import com.armorevolution.tileentity.TileArmory;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import org.apache.logging.log4j.Logger;

@Mod(modid = ArmorEvolution.MODID, name = ArmorEvolution.NAME, version = ArmorEvolution.VERSION,
        acceptedMinecraftVersions = "[1.12.2]", guiFactory = "com.armorevolution.gui.ModGuiFactory")
public class ArmorEvolution {
    public static final String MODID = "armorevolution";
    public static final String NAME = "Armor Evolution";
    public static final String VERSION = "1.0.1";
    public static final int GUI_ARMORY = 0;

    @Mod.Instance(MODID)
    public static ArmorEvolution instance;

    @SidedProxy(clientSide = "com.armorevolution.proxy.ClientProxy",
            serverSide = "com.armorevolution.proxy.CommonProxy")
    public static CommonProxy proxy;

    public static Logger logger;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        ModConfig.load(event.getSuggestedConfigurationFile());
        if (ModConfig.raiseArmorCap) ArmorAttributes.raiseVanillaCaps();
        NetworkHandler.register();
        GameRegistry.registerTileEntity(TileArmory.class, new ResourceLocation(MODID, "armory"));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        // Items of all mods exist now, so pool entries can be resolved.
        com.armorevolution.recipes.RecipeManager.buildPool();
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        event.registerServerCommand(new CommandArmorEvolution());
    }
}

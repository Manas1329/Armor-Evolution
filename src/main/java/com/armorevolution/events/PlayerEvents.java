package com.armorevolution.events;

import com.armorevolution.ArmorEvolution;
import com.armorevolution.armor.ArmorAttributes;
import com.armorevolution.config.ModConfig;
import com.armorevolution.network.MessageSyncRules;
import com.armorevolution.network.NetworkHandler;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

@Mod.EventBusSubscriber(modid = ArmorEvolution.MODID)
public final class PlayerEvents {
    private PlayerEvents() {}

    @SubscribeEvent
    public static void onTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.world.isRemote) {
            ArmorAttributes.update(event.player);
        }
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            NetworkHandler.CHANNEL.sendTo(new MessageSyncRules(ModConfig.rules), (EntityPlayerMP) event.player);
        }
    }
}

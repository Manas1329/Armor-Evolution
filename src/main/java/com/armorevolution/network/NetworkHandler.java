package com.armorevolution.network;

import com.armorevolution.ArmorEvolution;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class NetworkHandler {
    public static final SimpleNetworkWrapper CHANNEL =
            NetworkRegistry.INSTANCE.newSimpleChannel(ArmorEvolution.MODID);

    private NetworkHandler() {}

    public static void register() {
        CHANNEL.registerMessage(MessageSyncRules.Handler.class, MessageSyncRules.class, 0, Side.CLIENT);
    }
}

package com.skillful.network;

import com.skillful.Skillful;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Skillful.MODID);

    public static void init() {
        INSTANCE.registerMessage(MessageSyncSkills.Handler.class, MessageSyncSkills.class, 0, Side.CLIENT);
        INSTANCE.registerMessage(MessageInvest.Handler.class, MessageInvest.class, 1, Side.SERVER);
    }
}

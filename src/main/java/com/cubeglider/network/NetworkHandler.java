package com.cubeglider.network;

import com.cubeglider.CubeGlider;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(CubeGlider.MODID);

    public static void init() {
        INSTANCE.registerMessage(MessageGlideRequest.Handler.class, MessageGlideRequest.class, 0, Side.SERVER);
        INSTANCE.registerMessage(MessageGlideState.Handler.class, MessageGlideState.class, 1, Side.CLIENT);
        INSTANCE.registerMessage(MessageStamina.Handler.class, MessageStamina.class, 2, Side.CLIENT);
    }
}

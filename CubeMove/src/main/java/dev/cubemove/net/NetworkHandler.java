package dev.cubemove.net;

import dev.cubemove.CubeMove;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class NetworkHandler {
    public static SimpleNetworkWrapper CHANNEL;

    public static void init() {
        CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(CubeMove.MODID);
        CHANNEL.registerMessage(PacketRollStart.Handler.class, PacketRollStart.class, 0, Side.SERVER);
        CHANNEL.registerMessage(PacketRollSync.Handler.class, PacketRollSync.class, 1, Side.CLIENT);
    }
}

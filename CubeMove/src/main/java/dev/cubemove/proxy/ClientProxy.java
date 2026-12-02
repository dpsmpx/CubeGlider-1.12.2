package dev.cubemove.proxy;

import dev.cubemove.client.ClientHandler;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit(FMLPreInitializationEvent event) {
        ClientRegistry.registerKeyBinding(ClientHandler.KEY_ROLL);
        MinecraftForge.EVENT_BUS.register(new ClientHandler());
    }

    @Override
    public void onRollSync(final int entityId, final float yaw) {
        Minecraft.getMinecraft().addScheduledTask(new Runnable() {
            @Override
            public void run() {
                ClientHandler.onRemoteRoll(entityId, yaw);
            }
        });
    }
}

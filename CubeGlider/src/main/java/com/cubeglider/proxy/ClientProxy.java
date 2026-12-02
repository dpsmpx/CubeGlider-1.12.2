package com.cubeglider.proxy;

import com.cubeglider.client.ClientEvents;
import com.cubeglider.client.ClientGliderState;
import com.cubeglider.client.LayerGlider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraftforge.common.MinecraftForge;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    @Override
    public void init() {
        // Both skin types ("default" and "slim") get the glider layer.
        for (RenderPlayer renderer : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            renderer.addLayer(new LayerGlider());
        }
    }

    @Override
    public void handleGlideState(final int entityId, final boolean gliding) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            Minecraft mc = Minecraft.getMinecraft();
            ClientGliderState.ensureSession(mc);
            if (mc.world == null || mc.player == null) {
                return;
            }
            if (entityId == mc.player.getEntityId()) {
                // The server only tells us about ourselves when it refuses or ends our glide.
                if (!gliding) {
                    ClientGliderState.stopLocal(mc.player, false);
                    ClientGliderState.jumpReleased = false;
                }
                return;
            }
            boolean wasGliding = ClientGliderState.isGliding(entityId);
            ClientGliderState.setGliding(entityId, gliding);
            if (gliding && !wasGliding) {
                Entity entity = mc.world.getEntityByID(entityId);
                if (entity != null) {
                    ClientGliderState.playDeploySound(entity);
                }
            }
        });
    }

    @Override
    public void handleStamina(final float stamina) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            Minecraft mc = Minecraft.getMinecraft();
            ClientGliderState.ensureSession(mc);
            if (mc.player != null && mc.world != null) {
                ClientGliderState.stamina = stamina;
            }
        });
    }
}

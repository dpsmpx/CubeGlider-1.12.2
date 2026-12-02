package com.cwchar;

import java.util.UUID;
import com.cwchar.client.ClientData;
import com.cwchar.client.GuiCharacterCreation;
import com.cwchar.client.LayerCharacter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class ClientProxy extends CommonProxy {
    // A login packet may arrive before the local player and terrain screen are ready.
    private volatile boolean pendingOpen;
    @Override
    public void init() {
        for (RenderPlayer r : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            r.addLayer(new LayerCharacter(r));
        }
        MinecraftForge.EVENT_BUS.register(this);
    }

    @Override
    public void openCreationGui() {
        Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(() -> pendingOpen = true);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !pendingOpen) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.player.isDead) return;
        if (mc.currentScreen instanceof GuiCharacterCreation) {
            pendingOpen = false;
            return;
        }
        if (mc.currentScreen != null) return;
        pendingOpen = false;
        mc.displayGuiScreen(new GuiCharacterCreation());
    }

    @Override
    public void onSync(UUID id, CharacterData data) {
        Minecraft.getMinecraft().addScheduledTask(() -> ClientData.put(id, data));
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent e) {
        pendingOpen = false;
        ClientData.clear();
    }
}

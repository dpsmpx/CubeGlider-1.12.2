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

public class ClientProxy extends CommonProxy {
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
        mc.addScheduledTask(() -> { if (mc.player != null) mc.displayGuiScreen(new GuiCharacterCreation()); });
    }

    @Override
    public void onSync(UUID id, CharacterData data) {
        Minecraft.getMinecraft().addScheduledTask(() -> ClientData.put(id, data));
    }

    @SubscribeEvent
    public void onDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent e) {
        ClientData.clear();
    }
}

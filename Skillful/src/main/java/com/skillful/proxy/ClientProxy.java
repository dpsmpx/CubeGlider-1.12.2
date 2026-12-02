package com.skillful.proxy;

import com.skillful.ClientSkillData;
import com.skillful.client.ClientEvents;
import com.skillful.client.KeyBindings;
import com.skillful.network.MessageSyncSkills;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;

public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() {
        ClientRegistry.registerKeyBinding(KeyBindings.OPEN);
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
    }

    @Override
    public void handleSync(final MessageSyncSkills message) {
        Minecraft.getMinecraft().addScheduledTask(() -> {
            ClientSkillData.apply(message);
        });
    }
}

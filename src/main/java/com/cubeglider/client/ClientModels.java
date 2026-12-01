package com.cubeglider.client;

import com.cubeglider.CubeGlider;
import com.cubeglider.ModItems;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = CubeGlider.MODID, value = Side.CLIENT)
public final class ClientModels {
    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        ModelLoader.setCustomModelResourceLocation(ModItems.GLIDER, 0,
                new ModelResourceLocation(ModItems.GLIDER.getRegistryName(), "inventory"));
    }
}

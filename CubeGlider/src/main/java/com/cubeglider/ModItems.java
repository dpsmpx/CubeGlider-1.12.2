package com.cubeglider;

import com.cubeglider.item.ItemGlider;
import net.minecraft.item.Item;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = CubeGlider.MODID)
public class ModItems {
    public static final Item GLIDER = new ItemGlider();

    @SubscribeEvent
    public static void registerItems(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(GLIDER);
    }

}

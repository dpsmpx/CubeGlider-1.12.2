package com.skillful;

import com.skillful.network.NetworkHandler;
import com.skillful.proxy.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;

@Mod(modid = Skillful.MODID, name = Skillful.NAME, version = Skillful.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class Skillful {
    public static final String MODID = "skillful";
    public static final String NAME = "Skillful";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "com.skillful.proxy.ClientProxy", serverSide = "com.skillful.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        SkillfulConfig.load(event.getSuggestedConfigurationFile());
        SkillsCapability.register();
        NetworkHandler.init();
        MinecraftForge.EVENT_BUS.register(new SkillEvents());
        proxy.preInit();
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        PlacedBlocks.clear();
    }
}

package com.cubeglider;

import com.cubeglider.network.NetworkHandler;
import com.cubeglider.proxy.CommonProxy;
import com.cubeglider.server.GliderServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;

@Mod(modid = CubeGlider.MODID, name = CubeGlider.NAME, version = CubeGlider.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class CubeGlider {
    public static final String MODID = "cubeglider";
    public static final String NAME = "Cube Glider";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "com.cubeglider.proxy.ClientProxy", serverSide = "com.cubeglider.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GliderConfig.load(event.getSuggestedConfigurationFile());
        NetworkHandler.init();
        MinecraftForge.EVENT_BUS.register(new GliderServer());
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init();
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        GliderServer.clear();
    }
}

package com.cwchar;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;

@Mod(modid = CWCharacter.MODID, name = "Cube Character Creation", version = "1.0.0", acceptedMinecraftVersions = "[1.12.2]")
public class CWCharacter {
    public static final String MODID = "cwchar";

    @SidedProxy(clientSide = "com.cwchar.ClientProxy", serverSide = "com.cwchar.CommonProxy")
    public static CommonProxy proxy;

    @EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Network.init();
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
    }

    @EventHandler
    public void init(FMLInitializationEvent e) {
        proxy.init();
    }

    @EventHandler
    public void serverStarting(FMLServerStartingEvent e) {
        e.registerServerCommand(new CommandCharacter());
    }
}

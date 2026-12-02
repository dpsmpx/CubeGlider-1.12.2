package dev.cubemove;

import dev.cubemove.net.NetworkHandler;
import dev.cubemove.proxy.CommonProxy;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = CubeMove.MODID, name = CubeMove.NAME, version = CubeMove.VERSION, acceptedMinecraftVersions = "[1.12.2]")
public class CubeMove {
    public static final String MODID = "cubemove";
    public static final String NAME = "Cube Move";
    public static final String VERSION = "1.0.0";

    @SidedProxy(clientSide = "dev.cubemove.proxy.ClientProxy", serverSide = "dev.cubemove.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CubeConfig.load(event.getSuggestedConfigurationFile());
        NetworkHandler.init();
        MinecraftForge.EVENT_BUS.register(new CommonEvents());
        proxy.preInit(event);
    }
}

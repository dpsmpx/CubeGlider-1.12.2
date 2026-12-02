package dev.cubemove.tools;

import dev.cubemove.CubeMove;
import dev.cubemove.CubeConfig;
import dev.cubemove.RollManager;
import dev.cubemove.client.ClientHandler;
import dev.cubemove.client.RollState;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.BlockPos;
import java.lang.reflect.Field;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.UUID;

/** Staged real-game smoke test; CI-only, never packaged in the distributable mod. */
@Mod.EventBusSubscriber(modid = CubeMove.MODID, value = Side.CLIENT)
public final class ScreenshotCapture {
    private static final boolean ENABLED = "1".equals(System.getenv("MOD_CAPTURE"));
    private static int stage, ticks, totalTicks;
    private static void advance(int next) {
        stage = next;
        ticks = 0;
        System.out.println("[CubeMove capture] stage " + stage);
    }
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (stage == 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.guiScale = 2;
            mc.gameSettings.renderDistanceChunks = 5;
            mc.gameSettings.viewBobbing = false;
            mc.gameSettings.fovSetting = 80F;
            mc.launchIntegratedServer("cubemove-capture", "CubeMove capture",
                    new WorldSettings(123456L, GameType.SURVIVAL, false, false, WorldType.FLAT).enableCommands());
            advance(1);
            return;
        }
        if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null) return;
        if (++totalTicks > 1800) throw new IllegalStateException("Capture timed out at stage " + stage);
        ++ticks;
        if (stage == 1) {
            if (mc.currentScreen != null || !mc.player.onGround || ticks < 40) return;
            UUID uuid = mc.player.getUniqueID();
            mc.getIntegratedServer().addScheduledTask(() -> {
                EntityPlayerMP p = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(uuid);
                if (p == null) throw new IllegalStateException("Missing server player");
                p.world.setWorldTime(6000L);
                p.world.getGameRules().setOrCreateGameRule("doMobSpawning", "false");
                BlockPos start = p.getPosition();
                baseX = start.getX() + 0.5D;
                baseY = start.getY();
                baseZ = start.getZ() + 0.5D;
                for (int x = -3; x <= 3; x++) {
                    for (int z = 4; z <= 8; z++) {
                        p.world.setBlockState(start.add(x, 0, z), Blocks.STONEBRICK.getDefaultState());
                    }
                }
                p.connection.setPlayerLocation(baseX, baseY, baseZ, 0F, 8F);
                prepared = true;
            });
            mc.gameSettings.thirdPersonView = 1;
            mc.gameSettings.hideGUI = true;
            advance(2);
        } else if (stage == 2) {
            if (!prepared || ticks < 20 || !mc.player.onGround || mc.currentScreen != null) return;
            if (Math.abs(mc.player.stepHeight - CubeConfig.stepHeight) > 0.01F)
                throw new IllegalStateException("Step height not applied");
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), true);
            advance(3);
        } else if (stage == 3) {
            if (ticks == 3) KeyBinding.onTick(ClientHandler.KEY_ROLL.getKeyCode());
        } else if (stage == 4) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindLeft.getKeyCode(), false);
            if (roll(mc) != null || ticks < 20) return;
            UUID uuid = mc.player.getUniqueID();
            mc.getIntegratedServer().addScheduledTask(() -> {
                EntityPlayerMP p = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(uuid);
                if (p == null) throw new IllegalStateException("Missing server player");
                p.connection.setPlayerLocation(baseX, baseY, baseZ, 0F, 12F);
            });
            advance(5);
        } else if (stage == 5 && ticks >= 20 && mc.player.onGround) {
            mc.gameSettings.thirdPersonView = 1;
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), true);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
            advance(6);
        } else if (stage == 7) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindForward.getKeyCode(), false);
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
            finish(mc);
            advance(8);
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(TickEvent.RenderTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;
        if (stage == 3) {
            RollState r = roll(mc);
            if (r != null && r.tick >= 2 && r.tick <= CubeConfig.rollDuration - 2) {
                save(mc, "roll.png");
                advance(4);
            }
        } else if (stage == 6 && mc.player.onGround && mc.player.posY >= baseY + 0.9D &&
                   !mc.gameSettings.keyBindJump.isKeyDown()) {
            save(mc, "step.png");
            advance(7);
        }
    }
    private static void save(Minecraft mc, String name) {
        ScreenShotHelper.saveScreenshot(mc.gameDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("[CubeMove capture] saved " + name);
    }
    private static void finish(Minecraft mc) {
        File dir = new File(mc.gameDir, "screenshots");
        if (new File(dir, "roll.png").length() <= 10000 || new File(dir, "step.png").length() <= 10000)
            throw new IllegalStateException("Missing screenshot");
        try {
            Files.write(new File(mc.gameDir, "capture-complete").toPath(), new byte[] {1});
        } catch (IOException e) {
            throw new IllegalStateException("Cannot mark capture complete", e);
        }
        mc.shutdown();
    }
    private static volatile boolean prepared;
    private static volatile double baseX, baseY, baseZ;
    @SuppressWarnings("unchecked")
    private static RollState roll(Minecraft mc) {
        try {
            Field field = ClientHandler.class.getDeclaredField("ROLLS");
            field.setAccessible(true);
            return ((Map<Integer, RollState>) field.get(null)).get(mc.player.getEntityId());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot inspect roll state", e);
        }
    }
}

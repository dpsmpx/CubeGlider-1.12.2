package com.skillful.tools;

import com.skillful.Skillful;
import com.skillful.Skill;
import com.skillful.SkillManager;
import com.skillful.PlayerSkills;
import com.skillful.ClientSkillData;
import com.skillful.client.KeyBindings;
import com.skillful.client.GuiSkills;
import com.skillful.network.NetworkHandler;
import com.skillful.network.MessageInvest;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.gameevent.InputEvent;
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
@Mod.EventBusSubscriber(modid = Skillful.MODID, value = Side.CLIENT)
public final class ScreenshotCapture {
    private static final boolean ENABLED = "1".equals(System.getenv("MOD_CAPTURE"));
    private static int stage, ticks, totalTicks;
    private static void advance(int next) {
        stage = next;
        ticks = 0;
        System.out.println("[Skillful capture] stage " + stage);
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
            mc.launchIntegratedServer("skillful-capture", "Skillful capture",
                    new WorldSettings(123456L, GameType.SURVIVAL, false, false, WorldType.DEFAULT).enableCommands());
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
                p.inventory.setInventorySlotContents(0, new ItemStack(Items.IRON_PICKAXE));
                p.inventory.currentItem = 0;
                p.inventoryContainer.detectAndSendChanges();
                PlayerSkills s = PlayerSkills.of(p);
                if (s == null) throw new IllegalStateException("Capability not attached");
                BlockPos pos = p.getPosition().add(1, 0, 0);
                p.world.setBlockState(pos, Blocks.STONE.getDefaultState());
                int before = s.skillXp[Skill.MINING.ordinal()];
                if (!p.interactionManager.tryHarvestBlock(pos) ||
                        s.skillXp[Skill.MINING.ordinal()] <= before)
                    throw new IllegalStateException("Actual mining did not grant XP");
                int[] samples = {130, 90, 52, 60, 80, 40, 50, 40};
                for (Skill skill : Skill.values()) SkillManager.addXp(p, skill, samples[skill.ordinal()]);
                if (s.level < 2 || s.points <= 0) throw new IllegalStateException("Character progression failed");
                prepared = true;
            });
            mc.gameSettings.thirdPersonView = 0;
            mc.gameSettings.hideGUI = false;
            advance(2);
        } else if (stage == 3) {
            if (mc.currentScreen != null) return;
            KeyBinding.onTick(KeyBindings.OPEN.getKeyCode());
            MinecraftForge.EVENT_BUS.post(new InputEvent.KeyInputEvent());
            advance(4);
        } else if (stage == 4 && mc.currentScreen instanceof GuiSkills && ticks >= 10) {
            beforeInvestment = ClientSkillData.LOCAL.invested[Skill.MINING.ordinal()];
            beforePoints = ClientSkillData.LOCAL.points;
            NetworkHandler.INSTANCE.sendToServer(new MessageInvest(Skill.MINING.ordinal()));
            advance(5);
        } else if (stage == 6) {
            finish(mc);
            advance(7);
        }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(TickEvent.RenderTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;
        if (stage == 2 && prepared && mc.currentScreen == null &&
                ClientSkillData.LOCAL.level >= 2 && ClientSkillData.LOCAL.points > 0) {
            save(mc, "hud.png");
            advance(3);
        } else if (stage == 5 && mc.currentScreen instanceof GuiSkills &&
                ClientSkillData.LOCAL.invested[Skill.MINING.ordinal()] == beforeInvestment + 1 &&
                ClientSkillData.LOCAL.points == beforePoints - 1) {
            save(mc, "skills.png");
            advance(6);
        }
    }
    private static void save(Minecraft mc, String name) {
        ScreenShotHelper.saveScreenshot(mc.gameDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("[Skillful capture] saved " + name);
    }
    private static void finish(Minecraft mc) {
        File dir = new File(mc.gameDir, "screenshots");
        if (new File(dir, "hud.png").length() <= 10000 || new File(dir, "skills.png").length() <= 10000)
            throw new IllegalStateException("Missing screenshot");
        try {
            Files.write(new File(mc.gameDir, "capture-complete").toPath(), new byte[] {1});
        } catch (IOException e) {
            throw new IllegalStateException("Cannot mark capture complete", e);
        }
        mc.shutdown();
    }
    private static volatile boolean prepared;
    private static int beforeInvestment, beforePoints;
}

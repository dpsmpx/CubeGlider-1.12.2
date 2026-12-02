package com.cubeglider.tools;

import com.cubeglider.GliderConfig;
import com.cubeglider.ModItems;
import com.cubeglider.client.ClientGliderState;
import com.cubeglider.server.GliderServer;
import com.cwchar.CharacterData;
import com.cwchar.ServerEvents;
import com.cwchar.client.ClientData;
import com.cwchar.client.GuiCharacterCreation;
import com.skillful.PlayerSkills;
import com.skillful.Skill;
import com.skillful.SkillManager;
import com.skillful.SkillMath;
import com.skillful.ClientSkillData;
import dev.cubemove.CubeConfig;
import dev.cubemove.RollManager;
import dev.cubemove.client.ClientHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.init.Items;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.io.File;
import java.nio.file.Files;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.function.Consumer;
import java.lang.reflect.Method;

/** Tests the four original mods in a single real Forge client and integrated server. */
@Mod.EventBusSubscriber(modid = "cubeglider", value = Side.CLIENT)
public final class CollectionSmoke {
    private static int stage, ticks, total;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static final StringBuilder report = new StringBuilder();
    private static final boolean ENABLED = "1".equals(System.getenv("COLLECTION_SMOKE"));
    private static void check(boolean ok, String message) {
        if (!ok) throw new IllegalStateException(message);
        synchronized (report) { report.append("PASS: ").append(message).append('\n'); }
        System.out.println("[collection] PASS: " + message);
    }
    private static void next(int n) { stage = n; ticks = 0; System.out.println("[collection] stage " + n); }
    private static void server(Minecraft mc, Consumer<EntityPlayerMP> fn) {
        UUID id = mc.player.getUniqueID();
        ready = false;
        mc.getIntegratedServer().addScheduledTask(() -> {
            try {
                EntityPlayerMP p = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(id);
                if (p == null) throw new IllegalStateException("Missing server player");
                fn.accept(p);
                ready = true;
            } catch (Throwable t) { failure = t; }
        });
    }
    private static void button(Minecraft mc, int id) {
        try {
            Method m = GuiCharacterCreation.class.getDeclaredMethod("actionPerformed", GuiButton.class);
            m.setAccessible(true);
            m.invoke(mc.currentScreen, new GuiButton(id, 0, 0, ""));
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void tick(TickEvent.ClientTickEvent e) {
        if (!ENABLED || e.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (++total > 2400) throw new IllegalStateException("Collection smoke timed out at " + stage);
        if (failure != null) throw new IllegalStateException("Server assertion failed", failure);
        if (stage == 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            for (String id : new String[]{"cubeglider","cubemove","skillful","cwchar"})
                check(Loader.isModLoaded(id), "mod loaded: " + id);
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.guiScale = 2;
            mc.gameSettings.renderDistanceChunks = 5;
            mc.launchIntegratedServer("collection-smoke", "Cube World collection",
                    new WorldSettings(123456L, GameType.SURVIVAL, false, false, WorldType.FLAT).enableCommands());
            next(1);
            return;
        }
        if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null) return;
        ++ticks;
        if (stage == 1) {
            if (!(mc.currentScreen instanceof GuiCharacterCreation) || ticks < 20) return;
            CharacterData d = ClientData.get(mc.player.getUniqueID());
            check(d != null && d.created, "character editor live preview");
            for (int i = 0; i < 4 && d.cls != 1; i++) button(mc, 1);
            check(d.cls == 1, "archer selected");
            button(mc, 100);
            next(2);
        } else if (stage == 2 && ticks >= 30 && mc.currentScreen == null && mc.player.onGround) {
            server(mc, p -> {
                check(ServerEvents.get(p).created && ServerEvents.get(p).cls == 1, "server saved archer");
                check(p.inventory.hasItemStack(new ItemStack(Items.BOW)), "archer starter bow");
                PlayerSkills s = PlayerSkills.of(p);
                check(s != null, "Skillful capability attached");
                SkillManager.addXp(p, Skill.ATHLETICS, 400);
                check(s.effective(Skill.ATHLETICS) > 0 && s.points > 0, "athletics and character XP awarded");
                int points = s.points;
                int effective = s.effective(Skill.ATHLETICS);
                SkillManager.invest(p, Skill.ATHLETICS.ordinal());
                check(s.points == points - 1 && s.effective(Skill.ATHLETICS) == effective + 1, "skill point investment");
                p.inventory.setInventorySlotContents(8, new ItemStack(ModItems.GLIDER));
                p.inventoryContainer.detectAndSendChanges();
                p.world.setWorldTime(6000L);
            });
            next(3);
        } else if (stage == 3 && ready && ticks >= 45) {
            server(mc, p -> {
                PlayerSkills s = PlayerSkills.of(p);
                IAttributeInstance attr = p.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED);
                double expected = attr.getBaseValue() * (1.0D + CubeConfig.speedBonus + 0.1D +
                        SkillMath.athleticsSpeed(s.effective(Skill.ATHLETICS)));
                check(Math.abs(attr.getAttributeValue() - expected) < 0.0001D,
                        "class + CubeMove + athletics additive movement speed");
                check(Math.abs(p.stepHeight - CubeConfig.stepHeight) < 0.001F, "server step height");
                RollManager.serverStart(p, 0F);
                check(RollManager.isRolling(p), "ground roll accepted");
                check(com.cubeglider.MotionState.active(p, com.cubeglider.MotionState.ROLL),
                        "CubeGlider sees server roll lease");
                // Try a glide request at the boundary, with the ground condition deliberately removed.
                boolean grounded = p.onGround;
                p.onGround = false;
                try {
                    GliderServer.handleRequest(p, true);
                    check(!com.cubeglider.MotionState.active(p, com.cubeglider.MotionState.GLIDE),
                            "glide denied during roll");
                } finally { p.onGround = grounded; }
            });
            next(4);
        } else if (stage == 4 && ready && ticks >= CubeConfig.rollCooldown + 25) {
            server(mc, p -> {
                check(!RollManager.isRolling(p) && !com.cubeglider.MotionState.active(p, com.cubeglider.MotionState.ROLL),
                        "roll expired and lease cleared");
                p.connection.setPlayerLocation(p.posX, Math.min(230D, p.posY + 85D), p.posZ, 0F, 0F);
            });
            mc.gameSettings.thirdPersonView = 2;
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
            next(5);
        } else if (stage == 5 && ready && ticks > 10 && !mc.player.onGround &&
                   mc.player.motionY < 0D && ClientGliderState.jumpReleased) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), true);
            next(6);
        } else if (stage == 6 && ClientGliderState.localGliding && ticks >= 12) {
            check(ClientGliderState.stamina < GliderConfig.maxStamina, "client glide drains stamina");
            check(dev.cubemove.MotionState.active(mc.player, dev.cubemove.MotionState.GLIDE), "CubeMove sees client glide");
            check(ClientSkillData.LOCAL.effective(Skill.ATHLETICS) > 0, "Skillful client received XP");
            server(mc, p -> {
                check(dev.cubemove.MotionState.active(p, dev.cubemove.MotionState.GLIDE), "server glide active");
                boolean grounded = p.onGround;
                p.onGround = true;
                try {
                    RollManager.serverStart(p, 0F);
                    check(!RollManager.isRolling(p), "roll denied during glide even with ground flag");
                } finally { p.onGround = grounded; }
            });
            next(7);
        } else if (stage == 8) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
            next(9);
        } else if (stage == 9 && ticks >= 15 && !ClientGliderState.localGliding) {
            server(mc, p -> check(!dev.cubemove.MotionState.active(p, dev.cubemove.MotionState.GLIDE),
                    "release jump clears server glide"));
            next(10);
        } else if (stage == 10 && ready) {
            try {
                Files.write(new File(mc.gameDir, "collection-report.txt").toPath(), report.toString().getBytes(StandardCharsets.UTF_8));
                Files.write(new File(mc.gameDir, "capture-complete").toPath(), new byte[]{1});
            } catch (Exception ex) { throw new IllegalStateException(ex); }
            mc.shutdown();
            next(11);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(TickEvent.RenderTickEvent e) {
        if (!ENABLED || e.phase != TickEvent.Phase.END || stage != 7 || !ready) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || !ClientGliderState.localGliding || ClientGliderState.getOpen(mc.player, 1F) < 0.99F) return;
        ScreenShotHelper.saveScreenshot(mc.gameDir, "collection-glide.png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        File f = new File(mc.gameDir, "screenshots/collection-glide.png");
        check(f.length() > 10000, "combined game framebuffer captured");
        next(8);
    }
}

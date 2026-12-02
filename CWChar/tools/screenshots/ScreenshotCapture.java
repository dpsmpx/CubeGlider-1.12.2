package com.cwchar.tools;

import com.cwchar.CWCharacter;
import com.cwchar.CharacterData;
import com.cwchar.ServerEvents;
import com.cwchar.client.ClientData;
import com.cwchar.client.GuiCharacterCreation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import org.lwjgl.input.Keyboard;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.util.UUID;
import java.util.function.Consumer;

/** CI-only real-game smoke test. Never included in the distributable JAR. */
@Mod.EventBusSubscriber(modid = CWCharacter.MODID, value = Side.CLIENT)
public final class ScreenshotCapture {
    private static final boolean ENABLED = "1".equals(System.getenv("MOD_CAPTURE"));
    private static int stage, ticks, totalTicks;
    private static volatile boolean serverReady;
    private static volatile Throwable serverFailure;

    private static void advance(int next) {
        stage = next;
        ticks = 0;
        System.out.println("[CWChar capture] stage " + stage);
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static void server(Minecraft mc, Consumer<EntityPlayerMP> action) {
        UUID uuid = mc.player.getUniqueID();
        serverReady = false;
        mc.getIntegratedServer().addScheduledTask(() -> {
            try {
                EntityPlayerMP p = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(uuid);
                require(p != null, "Missing server player");
                action.accept(p);
                serverReady = true;
            } catch (Throwable t) {
                serverFailure = t;
            }
        });
    }

    private static int count(EntityPlayerMP p, Item item) {
        int count = 0;
        for (ItemStack s : p.inventory.mainInventory) {
            if (s.getItem() == item) count += s.getCount();
        }
        for (ItemStack s : p.inventory.offHandInventory) {
            if (s.getItem() == item) count += s.getCount();
        }
        return count;
    }

    private static void press(Minecraft mc, int id) {
        require(mc.currentScreen instanceof GuiCharacterCreation, "Expected real character editor");
        try {
            Method m = GuiCharacterCreation.class.getDeclaredMethod("actionPerformed", GuiButton.class);
            m.setAccessible(true);
            m.invoke(mc.currentScreen, new GuiButton(id, 0, 0, ""));
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Editor button failed", ex);
        }
    }

    private static void escape(Minecraft mc) {
        require(mc.currentScreen instanceof GuiCharacterCreation, "Expected editor for Escape");
        try {
            Method m = GuiCharacterCreation.class.getDeclaredMethod("keyTyped", char.class, int.class);
            m.setAccessible(true);
            m.invoke(mc.currentScreen, (char) 27, Keyboard.KEY_ESCAPE);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Editor key failed", ex);
        }
    }

    private static CharacterData local(Minecraft mc) {
        return ClientData.get(mc.player.getUniqueID());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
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
            mc.launchIntegratedServer("cwchar-capture", "CWChar capture",
                    new WorldSettings(123456L, GameType.SURVIVAL, false, false, WorldType.FLAT).enableCommands());
            advance(1);
            return;
        }
        if (++totalTicks > 1800) throw new IllegalStateException("Capture timed out at stage " + stage);
        if (serverFailure != null) throw new IllegalStateException("Server assertion failed", serverFailure);
        if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null) return;
        ++ticks;
        if (stage == 1) {
            if (!(mc.currentScreen instanceof GuiCharacterCreation) || ticks < 40) return;
            require(local(mc) != null && local(mc).created, "Live preview missing");
            escape(mc);
            require(mc.currentScreen instanceof GuiCharacterCreation, "Mandatory editor allowed Escape");
            // Exercise actual buttons, then select a deterministic warrior appearance.
            press(mc, 101);
            CharacterData d = local(mc);
            require(d != null && d.created, "Random preview missing");
            while (d.cls != 0) press(mc, 1);
            while (d.gender != 1) press(mc, 3);
            while (d.hair != 2) press(mc, 5);
            while (d.hairColor != 3) press(mc, 7);
            while (d.skin != 1) press(mc, 9);
            while (d.face != 1) press(mc, 11);
            server(mc, p -> {
                require(!ServerEvents.get(p).created, "Preview must not create server character");
                p.world.setWorldTime(6000L);
                p.world.getGameRules().setOrCreateGameRule("doMobSpawning", "false");
            });
            advance(2);
        } else if (stage == 3) {
            press(mc, 100);
            advance(4);
        } else if (stage == 4 && ticks >= 30 && mc.currentScreen == null) {
            server(mc, p -> {
                CharacterData d = ServerEvents.get(p);
                require(d.created && d.cls == 0 && d.gender == 1 && d.hair == 2 &&
                        d.hairColor == 3 && d.skin == 1 && d.face == 1, "Saved appearance differs from preview");
                require(Math.abs(p.getMaxHealth() - 26F) < 0.01F, "Warrior health bonus not applied");
                require(count(p, Items.IRON_SWORD) == 1 && count(p, Items.SHIELD) == 1,
                        "Warrior starter items missing or duplicated");
                p.connection.setPlayerLocation(p.posX, p.posY, p.posZ, 0F, 0F);
            });
            mc.gameSettings.thirdPersonView = 2;
            mc.gameSettings.hideGUI = false;
            advance(5);
        } else if (stage == 6) {
            mc.player.sendChatMessage("/character");
            advance(7);
        } else if (stage == 7 && mc.currentScreen instanceof GuiCharacterCreation) {
            require(local(mc) != null && local(mc).cls == 0, "Editor lost saved appearance");
            press(mc, 1);
            require(local(mc).cls == 1, "Class button did not change to archer");
            press(mc, 100);
            advance(8);
        } else if (stage == 8 && ticks >= 30 && mc.currentScreen == null) {
            server(mc, p -> {
                CharacterData d = ServerEvents.get(p);
                require(d.created && d.cls == 1, "Class edit not saved");
                require(Math.abs(p.getMaxHealth() - 20F) < 0.01F, "Warrior modifier not removed");
                double base = p.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getBaseValue();
                double current = p.getEntityAttribute(SharedMonsterAttributes.MOVEMENT_SPEED).getAttributeValue();
                require(Math.abs(current - base * 1.1D) < 0.001D, "Archer speed bonus incorrect");
                require(count(p, Items.IRON_SWORD) == 1 && count(p, Items.SHIELD) == 1 &&
                        count(p, Items.BOW) == 0 && count(p, Items.ARROW) == 0,
                        "Editing granted duplicate or additional starter equipment");
            });
            advance(9);
        } else if (stage == 9 && serverReady) {
            finish(mc);
            advance(10);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(TickEvent.RenderTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return;
        if (stage == 2 && serverReady && ticks >= 15 && mc.currentScreen instanceof GuiCharacterCreation) {
            save(mc, "creation.png");
            advance(3);
        } else if (stage == 5 && serverReady && ticks >= 25 && mc.currentScreen == null &&
                local(mc) != null && local(mc).created && local(mc).cls == 0) {
            save(mc, "character.png");
            advance(6);
        }
    }

    private static void save(Minecraft mc, String name) {
        ScreenShotHelper.saveScreenshot(mc.gameDir, name, mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        System.out.println("[CWChar capture] saved " + name);
    }

    private static void finish(Minecraft mc) {
        File dir = new File(mc.gameDir, "screenshots");
        require(new File(dir, "creation.png").length() > 10000 &&
                new File(dir, "character.png").length() > 10000, "Missing screenshots");
        try {
            Files.write(new File(mc.gameDir, "capture-complete").toPath(), new byte[] {1});
        } catch (IOException e) {
            throw new IllegalStateException("Cannot mark capture complete", e);
        }
        mc.shutdown();
    }
}

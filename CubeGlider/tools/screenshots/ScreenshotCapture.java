package com.cubeglider.tools;

import com.cubeglider.CubeGlider;
import com.cubeglider.ModItems;
import com.cubeglider.client.ClientGliderState;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiCrafting;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.ContainerWorkbench;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.UUID;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/** CI-only screenshot fixture, never included in the distributable mod. */
@Mod.EventBusSubscriber(modid = CubeGlider.MODID, value = Side.CLIENT)
public final class ScreenshotCapture {
    private static int stage, ticks, ready;
    private static final boolean ENABLED = "1".equals(System.getenv("CUBEGLIDER_CAPTURE"));

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (stage == 0) {
            if (!(mc.currentScreen instanceof GuiMainMenu)) return;
            mc.gameSettings.pauseOnLostFocus = false;
            mc.gameSettings.guiScale = 2;
            mc.gameSettings.renderDistanceChunks = 6;
            mc.gameSettings.fovSetting = 90F;
            mc.gameSettings.viewBobbing = false;
            mc.launchIntegratedServer("cubeglider-capture", "CubeGlider capture",
                    new WorldSettings(123456L, GameType.CREATIVE, true, false, WorldType.DEFAULT).enableCommands());
            stage = 1;
            return;
        }
        if (stage == 6) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
            mc.shutdown();
            stage = 7;
            return;
        }
        if (mc.world == null || mc.player == null || mc.getIntegratedServer() == null) return;
        if (stage == 1) {
            if (mc.currentScreen != null || ++ticks < 60) return;
            UUID uuid = mc.player.getUniqueID();
            mc.getIntegratedServer().addScheduledTask(() -> {
                EntityPlayerMP player = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(uuid);
                if (player == null) throw new IllegalStateException("Missing local player");
                player.world.setWorldTime(6000L);
                BlockPos pos = player.getPosition().add(1, 0, 0);
                player.world.setBlockState(pos, Blocks.CRAFTING_TABLE.getDefaultState());
                player.displayGui(new BlockWorkbench.InterfaceCraftingTable(player.world, pos));
                ContainerWorkbench table = (ContainerWorkbench) player.openContainer;
                table.craftMatrix.setInventorySlotContents(0, new ItemStack(Items.LEATHER));
                table.craftMatrix.setInventorySlotContents(1, new ItemStack(Items.LEATHER));
                table.craftMatrix.setInventorySlotContents(2, new ItemStack(Items.LEATHER));
                table.craftMatrix.setInventorySlotContents(3, new ItemStack(Items.STICK));
                table.craftMatrix.setInventorySlotContents(4, new ItemStack(Items.STRING));
                table.craftMatrix.setInventorySlotContents(5, new ItemStack(Items.STICK));
                table.craftMatrix.setInventorySlotContents(7, new ItemStack(Items.STICK));
                if (table.craftResult.getStackInSlot(0).getItem() != ModItems.GLIDER)
                    throw new IllegalStateException("Glider recipe not resolved");
                table.detectAndSendChanges();
            });
            stage = 2;
            ready = 0;
        } else if (stage == 2) {
            if (mc.currentScreen instanceof GuiCrafting &&
                    mc.player.openContainer.getSlot(0).getStack().getItem() == ModItems.GLIDER) ready++;
        } else if (stage == 3) {
            UUID uuid = mc.player.getUniqueID();
            mc.getIntegratedServer().addScheduledTask(() -> {
                EntityPlayerMP player = mc.getIntegratedServer().getPlayerList().getPlayerByUUID(uuid);
                if (player == null) throw new IllegalStateException("Missing local player");
                player.closeScreen();
                player.setGameType(GameType.SURVIVAL);
                player.inventory.setInventorySlotContents(0, new ItemStack(ModItems.GLIDER));
                player.inventory.currentItem = 0;
                player.inventoryContainer.detectAndSendChanges();
                player.connection.setPlayerLocation(player.posX, Math.min(230D, player.posY + 85D),
                        player.posZ, 0F, 0F);
            });
            mc.gameSettings.thirdPersonView = 2;
            mc.gameSettings.hideGUI = true;
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), false);
            stage = 4;
            ticks = 0;
            ready = 0;
        } else if (stage == 4) {
            if (mc.currentScreen != null) return;
            ++ticks;
            if (ticks > 10 && !mc.player.onGround && mc.player.motionY < 0D &&
                    ClientGliderState.jumpReleased) stage = 5;
        } else if (stage == 5) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindJump.getKeyCode(), true);
            if (ClientGliderState.localGliding && ClientGliderState.getOpen(mc.player, 1F) >= 0.99F)
                ready++;
        }
    }

    @SubscribeEvent
    public static void render(TickEvent.RenderTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (stage == 2 && ready >= 10 && mc.currentScreen instanceof GuiCrafting) {
            save(mc, "crafting.png");
            stage = 3;
        } else if (stage == 5 && ready >= 5 && ClientGliderState.localGliding) {
            save(mc, "glider.png");
            File dir = new File(mc.gameDir, "screenshots");
            if (new File(dir, "crafting.png").length() <= 10000 ||
                    new File(dir, "glider.png").length() <= 10000) {
                throw new IllegalStateException("Screenshot capture missing or incomplete");
            }
            try {
                Files.write(new File(mc.gameDir, "capture-complete").toPath(),
                        new byte[] {1});
            } catch (IOException e) {
                throw new IllegalStateException("Cannot record screenshot completion", e);
            }
            stage = 6;
        }
    }

    private static void save(Minecraft mc, String name) {
        ScreenShotHelper.saveScreenshot(mc.gameDir, name, mc.displayWidth, mc.displayHeight,
                mc.getFramebuffer());
    }
}

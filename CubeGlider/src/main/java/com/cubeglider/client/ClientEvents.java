package com.cubeglider.client;

import com.cubeglider.GliderConfig;
import com.cubeglider.GliderRules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientGliderState.tickAnims(Minecraft.getMinecraft());
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.CLIENT) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = event.player;
        if (player == mc.player) {
            tickLocal(mc, mc.player);
        }
        // Body faces the flight direction while the glider is open.
        if (ClientGliderState.isGliding(player.getEntityId())) {
            player.renderYawOffset = player.rotationYaw;
            player.prevRenderYawOffset = player.prevRotationYaw;
        }
    }

    private void tickLocal(Minecraft mc, EntityPlayerSP p) {
        ClientGliderState.ensureSession(mc);
        boolean jump = mc.currentScreen == null && mc.gameSettings.keyBindJump.isKeyDown();
        boolean infinite = GliderRules.isInfinite(p);
        boolean inAir = !p.onGround && GliderRules.canGlide(p);
        // A GUI must never count as a deliberate release of the jump key.
        if (mc.currentScreen != null) {
            ClientGliderState.stopLocal(p, true);
            ClientGliderState.jumpReleased = false;
            ClientGliderState.stamina = GliderRules.nextStamina(ClientGliderState.stamina, false, p.onGround, infinite);
            return;
        }

        if (!inAir) {
            ClientGliderState.stopLocal(p, true);
            ClientGliderState.jumpReleased = false;
        } else {
            if (!jump) {
                ClientGliderState.jumpReleased = true;
            }
            if (ClientGliderState.localGliding) {
                // Hold jump to keep gliding, release or sneak to fold the glider.
                if (!jump || p.isSneaking() || (!infinite && ClientGliderState.stamina <= 0F)) {
                    ClientGliderState.stopLocal(p, true);
                }
            } else if (jump && ClientGliderState.jumpReleased && !p.isSneaking() && p.motionY < 0.0D
                    && (infinite || ClientGliderState.stamina >= GliderConfig.minStaminaToStart)) {
                ClientGliderState.startLocal(p);
            }
        }

        if (ClientGliderState.localGliding) {
            applyGlide(p);
            p.fallDistance = 0F;
        }

        ClientGliderState.stamina = GliderRules.nextStamina(ClientGliderState.stamina,
                ClientGliderState.localGliding, p.onGround, infinite);
    }

    /**
     * Runs at the end of the player's tick, so the motion set here is what the next tick moves by.
     * Look up = slower and gentler descent, look down = dive (faster, sinks faster).
     */
    private void applyGlide(EntityPlayerSP p) {
        float pitch = MathHelper.clamp(p.rotationPitch, -60F, 60F) / 60F; // -1 up ... +1 down
        double speedFactor = pitch >= 0F ? 1.0D + 0.6D * pitch : 1.0D + 0.4D * pitch;
        double sinkFactor = pitch >= 0F ? 1.0D + 2.0D * pitch : 1.0D + 0.6D * pitch;
        double speed = GliderConfig.glideSpeed * speedFactor;
        double sink = GliderConfig.sinkSpeed * sinkFactor;

        float yaw = p.rotationYaw * 0.017453292F;
        double targetX = -MathHelper.sin(yaw) * speed;
        double targetZ = MathHelper.cos(yaw) * speed;

        p.motionX += (targetX - p.motionX) * 0.15D;
        p.motionZ += (targetZ - p.motionZ) * 0.15D;
        p.motionY += (-sink - p.motionY) * 0.25D;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || !GliderConfig.showStaminaBar) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.hideGUI || mc.player.isSpectator()) {
            return;
        }
        if (!GliderRules.hasGliderItem(mc.player) || GliderRules.isInfinite(mc.player)) {
            return;
        }
        float frac = ClientGliderState.stamina / GliderConfig.maxStamina;
        if (frac >= 0.999F && !ClientGliderState.localGliding) {
            return;
        }
        frac = MathHelper.clamp(frac, 0F, 1F);

        ScaledResolution res = event.getResolution();
        int width = 62;
        int height = 5;
        int x = res.getScaledWidth() / 2 - width / 2;
        int y = res.getScaledHeight() / 2 + 14;
        int fill = (int) (width * frac);
        int color = frac > 0.5F ? 0xFF55DD55 : (frac > 0.25F ? 0xFFEEDD33 : 0xFFEE4433);

        Gui.drawRect(x - 1, y - 1, x + width + 1, y + height + 1, 0xAA000000);
        Gui.drawRect(x, y, x + fill, y + height, color);
    }
}

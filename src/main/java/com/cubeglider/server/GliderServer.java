package com.cubeglider.server;

import com.cubeglider.GliderConfig;
import com.cubeglider.GliderRules;
import com.cubeglider.network.MessageGlideState;
import com.cubeglider.network.MessageStamina;
import com.cubeglider.network.NetworkHandler;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Server side: remembers who is gliding, drains stamina, cancels fall damage
 * and tells other players so they can render the glider.
 * Movement itself is client-authoritative (like vanilla player movement).
 */
public class GliderServer {
    private static final Map<UUID, Data> DATA = new HashMap<UUID, Data>();

    private static class Data {
        boolean gliding;
        float stamina = GliderConfig.maxStamina;
        float lastSent = -1000F;
        int syncCooldown;
        int groundTicks;
        long lastGlideTime = -1000L;
    }

    public static void clear() {
        DATA.clear();
    }

    private static Data data(EntityPlayer player) {
        Data d = DATA.get(player.getUniqueID());
        if (d == null) {
            d = new Data();
            DATA.put(player.getUniqueID(), d);
        }
        return d;
    }

    /** Client asked to open / fold the glider. Runs on the server thread. */
    public static void handleRequest(EntityPlayerMP player, boolean want) {
        Data d = data(player);
        if (want) {
            if (d.gliding) {
                return;
            }
            boolean ok = GliderRules.canGlide(player)
                    && (GliderRules.isInfinite(player) || d.stamina >= GliderConfig.minStaminaToStart);
            if (ok) {
                d.gliding = true;
                d.groundTicks = 0;
                d.lastGlideTime = player.world.getTotalWorldTime();
                player.fallDistance = 0F;
                sendState(player, true, false);
            } else {
                // Refused: make the client fold its glider again.
                NetworkHandler.INSTANCE.sendTo(new MessageGlideState(player.getEntityId(), false), player);
            }
        } else if (d.gliding) {
            d.gliding = false;
            sendState(player, false, false);
        }
    }

    private static void sendState(EntityPlayerMP player, boolean gliding, boolean includeSelf) {
        MessageGlideState msg = new MessageGlideState(player.getEntityId(), gliding);
        for (EntityPlayer other : player.world.playerEntities) {
            if (!(other instanceof EntityPlayerMP)) {
                continue;
            }
            if (other == player) {
                if (!includeSelf) {
                    continue;
                }
            } else if (other.getDistanceSq(player) > 128.0D * 128.0D) {
                continue;
            }
            NetworkHandler.INSTANCE.sendTo(msg, (EntityPlayerMP) other);
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != Side.SERVER) {
            return;
        }
        if (!(event.player instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.player;
        Data d = data(player);
        boolean infinite = GliderRules.isInfinite(player);

        if (d.gliding) {
            d.groundTicks = player.onGround ? d.groundTicks + 1 : 0;
            boolean valid = d.groundTicks < 3 && GliderRules.canGlide(player);
            if (!valid || (!infinite && d.stamina <= 0F)) {
                d.gliding = false;
                sendState(player, false, true);
            } else {
                player.fallDistance = 0F;
                d.lastGlideTime = player.world.getTotalWorldTime();
            }
        }

        d.stamina = GliderRules.nextStamina(d.stamina, d.gliding, player.onGround, infinite);

        if (--d.syncCooldown <= 0) {
            d.syncCooldown = 4;
            if (Math.abs(d.stamina - d.lastSent) >= 0.5F) {
                d.lastSent = d.stamina;
                NetworkHandler.INSTANCE.sendTo(new MessageStamina(d.stamina), player);
            }
        }
    }

    /** No fall damage while gliding, or right after landing from a glide. */
    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (!(event.getEntity() instanceof EntityPlayerMP)) {
            return;
        }
        EntityPlayerMP player = (EntityPlayerMP) event.getEntity();
        Data d = DATA.get(player.getUniqueID());
        if (d == null) {
            return;
        }
        long now = player.world.getTotalWorldTime();
        if (d.gliding || now - d.lastGlideTime <= 10L) {
            event.setDistance(0F);
        }
    }

    @SubscribeEvent
    public void onLogout(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedOutEvent event) {
        DATA.remove(event.player.getUniqueID());
    }

    /** A player came into view of another one: tell them if the first one is gliding. */
    @SubscribeEvent
    public void onStartTracking(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof EntityPlayerMP && event.getEntityPlayer() instanceof EntityPlayerMP) {
            Data d = DATA.get(event.getTarget().getUniqueID());
            if (d != null && d.gliding) {
                NetworkHandler.INSTANCE.sendTo(new MessageGlideState(event.getTarget().getEntityId(), true),
                        (EntityPlayerMP) event.getEntityPlayer());
            }
        }
    }
}

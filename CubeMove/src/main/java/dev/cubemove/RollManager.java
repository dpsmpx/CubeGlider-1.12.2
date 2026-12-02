package dev.cubemove;

import dev.cubemove.net.NetworkHandler;
import dev.cubemove.net.PacketRollSync;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;

/** Серверное состояние перекатов: проверка перезарядки, неуязвимость, рассылка другим игрокам. */
public class RollManager {
    /** UUID -> {тик конца переката, тик конца перезарядки} */
    private static final Map<UUID, long[]> STATE = new HashMap<UUID, long[]>();

    public static void serverStart(EntityPlayerMP p, float yaw) {
        if (!Float.isFinite(yaw)) { reject(p); return; }
        long now = p.world.getTotalWorldTime();
        long[] st = STATE.get(p.getUniqueID());
        if (st != null && now < st[1]) {
            if (!isRolling(p)) reject(p);
            return;
        }
        if (!p.onGround || !canContinue(p)) { reject(p); return; }
        yaw = net.minecraft.util.math.MathHelper.wrapDegrees(yaw);
        STATE.put(p.getUniqueID(), new long[] { now + CubeConfig.rollDuration, now + CubeConfig.rollCooldown });
        MotionState.set(p, MotionState.ROLL, true);
        if (CubeConfig.rollExhaustion > 0.0F) {
            p.addExhaustion(CubeConfig.rollExhaustion);
        }
        NetworkHandler.CHANNEL.sendToAllAround(new PacketRollSync(p.getEntityId(), yaw),
                new NetworkRegistry.TargetPoint(p.dimension, p.posX, p.posY, p.posZ, 128.0D));
    }

    public static boolean isRolling(EntityPlayer p) {
        long[] st = STATE.get(p.getUniqueID());
        return st != null && p.world.getTotalWorldTime() < st[0] && canContinue(p);
    }

    public static boolean canContinue(EntityPlayer p) {
        return p.isEntityAlive() && !p.isRiding() && !p.capabilities.isFlying && !p.isElytraFlying()
                && !p.isPlayerSleeping() && !p.isSpectator() && !p.isInWater() && !p.isInLava()
                && !p.isOnLadder() && !MotionState.active(p, MotionState.GLIDE);
    }

    private static void reject(EntityPlayerMP p) {
        // NaN is a cancellation sentinel on the existing wire format, never an angle.
        NetworkHandler.CHANNEL.sendTo(new PacketRollSync(p.getEntityId(), Float.NaN), p);
    }

    public static void tick(EntityPlayerMP p) {
        long[] state = STATE.get(p.getUniqueID());
        if (state != null && !canContinue(p) && p.world.getTotalWorldTime() < state[0]) {
            state[0] = p.world.getTotalWorldTime();
            NetworkHandler.CHANNEL.sendToAllAround(new PacketRollSync(p.getEntityId(), Float.NaN),
                    new NetworkRegistry.TargetPoint(p.dimension, p.posX, p.posY, p.posZ, 128.0D));
        }
        MotionState.set(p, MotionState.ROLL, isRolling(p));
        if (state != null && p.world.getTotalWorldTime() >= state[1]) STATE.remove(p.getUniqueID());
    }

    public static void clear(EntityPlayer p) {
        clear(p.getUniqueID());
        MotionState.set(p, MotionState.ROLL, false);
    }

    public static void clear(UUID id) {
        STATE.remove(id);
    }
}

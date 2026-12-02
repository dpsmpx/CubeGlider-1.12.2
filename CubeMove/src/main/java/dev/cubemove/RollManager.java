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
        if (Float.isNaN(yaw) || Float.isInfinite(yaw)) {
            return;
        }
        long now = p.world.getTotalWorldTime();
        long[] st = STATE.get(p.getUniqueID());
        if (st != null && now < st[1] - 2) {
            return; // ещё на перезарядке (допуск на пинг)
        }
        if (p.isRiding() || p.capabilities.isFlying || p.isElytraFlying() || p.isPlayerSleeping() || p.isSpectator()) {
            return;
        }
        STATE.put(p.getUniqueID(), new long[] { now + CubeConfig.rollDuration, now + CubeConfig.rollCooldown });
        if (CubeConfig.rollExhaustion > 0.0F) {
            p.addExhaustion(CubeConfig.rollExhaustion);
        }
        NetworkHandler.CHANNEL.sendToAllAround(new PacketRollSync(p.getEntityId(), yaw),
                new NetworkRegistry.TargetPoint(p.dimension, p.posX, p.posY, p.posZ, 128.0D));
    }

    public static boolean isRolling(EntityPlayer p) {
        long[] st = STATE.get(p.getUniqueID());
        return st != null && p.world.getTotalWorldTime() < st[0];
    }

    public static void clear(UUID id) {
        STATE.remove(id);
    }
}

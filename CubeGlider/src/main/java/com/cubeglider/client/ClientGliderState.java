package com.cubeglider.client;

import com.cubeglider.GliderConfig;
import com.cubeglider.MotionState;
import com.cubeglider.network.MessageGlideRequest;
import com.cubeglider.network.NetworkHandler;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Client-side glide state: local player logic flags + open/close animation of every glider. */
@SideOnly(Side.CLIENT)
public final class ClientGliderState {
    private static class Anim {
        boolean gliding;
        float open;
        float prevOpen;
    }

    public static boolean localGliding = false;
    /** Jump key was released since the player left the ground (needed to open the glider with a second press). */
    public static boolean jumpReleased = false;
    public static float stamina = GliderConfig.maxStamina;

    private static net.minecraft.world.World lastWorld;
    private static EntityPlayer lastPlayer;

    private static final Map<Integer, Anim> ANIMS = new HashMap<Integer, Anim>();

    private ClientGliderState() {
    }

    public static void setGliding(int entityId, boolean gliding) {
        Minecraft mc = Minecraft.getMinecraft();
        Entity entity = mc.world == null ? null : mc.world.getEntityByID(entityId);
        if (entity != null) MotionState.set(entity, MotionState.GLIDE, gliding);
        Anim a = ANIMS.get(entityId);
        if (a == null) {
            if (!gliding) {
                return;
            }
            a = new Anim();
            ANIMS.put(entityId, a);
        }
        a.gliding = gliding;
    }

    public static boolean isGliding(int entityId) {
        Anim a = ANIMS.get(entityId);
        return a != null && a.gliding;
    }

    /** 0 = folded, 1 = fully open. */
    public static float getOpen(Entity entity, float partialTicks) {
        Anim a = ANIMS.get(entity.getEntityId());
        if (a == null) {
            return 0F;
        }
        return a.prevOpen + (a.open - a.prevOpen) * partialTicks;
    }

    public static void startLocal(EntityPlayer player) {
        localGliding = true;
        jumpReleased = false;
        setGliding(player.getEntityId(), true);
        NetworkHandler.INSTANCE.sendToServer(new MessageGlideRequest(true));
        playDeploySound(player);
    }

    public static void stopLocal(EntityPlayer player, boolean notifyServer) {
        if (!localGliding) {
            return;
        }
        localGliding = false;
        setGliding(player.getEntityId(), false);
        if (notifyServer) {
            NetworkHandler.INSTANCE.sendToServer(new MessageGlideRequest(false));
        }
    }

    public static void playDeploySound(Entity entity) {
        entity.world.playSound(entity.posX, entity.posY, entity.posZ, SoundEvents.ENTITY_BAT_TAKEOFF,
                SoundCategory.PLAYERS, 0.6F, 1.3F, false);
    }

    public static void ensureSession(Minecraft mc) {
        if (mc.world != lastWorld || mc.player != lastPlayer) {
            if (lastWorld != null) {
                for (Integer id : ANIMS.keySet()) {
                    Entity old = lastWorld.getEntityByID(id);
                    if (old != null) MotionState.set(old, MotionState.GLIDE, false);
                }
            }
            ANIMS.clear();
            localGliding = false;
            jumpReleased = false;
            stamina = GliderConfig.maxStamina;
            lastWorld = mc.world;
            lastPlayer = mc.player;
        }
    }

    public static void tickAnims(Minecraft mc) {
        ensureSession(mc);
        if (mc.world == null) return;
        Iterator<Map.Entry<Integer, Anim>> it = ANIMS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Anim> entry = it.next();
            Anim a = entry.getValue();
            a.prevOpen = a.open;
            if (a.gliding) {
                a.open = Math.min(1F, a.open + 0.2F);
            } else {
                a.open = Math.max(0F, a.open - 0.2F);
            }
            Entity entity = mc.world.getEntityByID(entry.getKey());
            boolean gone = entity == null;
            if (!gone) MotionState.set(entity, MotionState.GLIDE, a.gliding);
            if (gone || (!a.gliding && a.open <= 0F && a.prevOpen <= 0F)) {
                it.remove();
            }
        }
    }
}

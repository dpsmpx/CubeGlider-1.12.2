package com.cubeglider;

import net.minecraft.entity.Entity;

/**
 * Optional inter-mod movement contract. The same names are used by CubeGlider,
 * CubeMove and Skillful, with no hard dependency or extra network packets.
 * State is local to each logical side and refreshed by its owner each tick.
 * A short entity-age lease prevents old saved flags from surviving a session.
 */
public final class MotionState {
    public static final String GLIDE = "cubeworld.motion.glide";
    public static final String ROLL = "cubeworld.motion.roll";

    private MotionState() {}

    public static boolean active(Entity entity, String key) {
        if (!entity.getEntityData().hasKey(key, 3)) return false;
        int age = entity.ticksExisted - entity.getEntityData().getInteger(key);
        return age >= 0 && age <= 2;
    }

    public static void set(Entity entity, String key, boolean active) {
        if (active) entity.getEntityData().setInteger(key, entity.ticksExisted);
        else entity.getEntityData().removeTag(key);
    }
}

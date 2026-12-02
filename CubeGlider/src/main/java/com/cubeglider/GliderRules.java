package com.cubeglider;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;

/** Rules shared by the client (prediction) and the server (validation). */
public final class GliderRules {
    private GliderRules() {
    }

    /** Glider item in the hotbar or in the off hand (or no item needed if disabled in the config). */
    public static boolean hasGliderItem(EntityPlayer player) {
        if (!GliderConfig.requireGliderItem) {
            return true;
        }
        for (int i = 0; i < 9; i++) {
            if (player.inventory.getStackInSlot(i).getItem() == ModItems.GLIDER) {
                return true;
            }
        }
        return player.getHeldItemOffhand().getItem() == ModItems.GLIDER;
    }

    /** Everything except "is the player in the air". */
    public static boolean canGlide(EntityPlayer player) {
        if (player.isSpectator() || !player.isEntityAlive() || MotionState.active(player, MotionState.ROLL)) {
            return false;
        }
        if (player.isRiding() || player.isInWater() || player.isInLava() || player.isOnLadder()) {
            return false;
        }
        if (player.capabilities.isFlying || player.isElytraFlying()) {
            return false;
        }
        // Elytra has priority: it uses the same "jump in the air" gesture.
        if (player.getItemStackFromSlot(EntityEquipmentSlot.CHEST).getItem() == Items.ELYTRA) {
            return false;
        }
        return hasGliderItem(player);
    }

    public static boolean isInfinite(EntityPlayer player) {
        return player.capabilities.isCreativeMode;
    }

    public static float nextStamina(float stamina, boolean gliding, boolean onGround, boolean infinite) {
        if (infinite) {
            return GliderConfig.maxStamina;
        }
        if (gliding) {
            stamina -= GliderConfig.staminaDrain;
        } else {
            stamina += onGround ? GliderConfig.staminaRegenGround : GliderConfig.staminaRegenAir;
        }
        if (stamina > GliderConfig.maxStamina) {
            stamina = GliderConfig.maxStamina;
        }
        if (stamina < 0F) {
            stamina = 0F;
        }
        return stamina;
    }
}

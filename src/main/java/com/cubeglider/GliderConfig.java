package com.cubeglider;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

/** Config file: config/cubeglider.cfg */
public class GliderConfig {
    public static boolean requireGliderItem = true;
    public static float glideSpeed = 0.5F;
    public static float sinkSpeed = 0.08F;
    public static float maxStamina = 100F;
    public static float staminaDrain = 0.4F;
    public static float staminaRegenGround = 1.5F;
    public static float staminaRegenAir = 0.2F;
    public static float minStaminaToStart = 15F;
    public static boolean showStaminaBar = true;

    public static void load(File file) {
        Configuration c = new Configuration(file);
        try {
            c.load();
            requireGliderItem = c.getBoolean("requireGliderItem", "general", true,
                    "If true, the player needs a Glider item in the hotbar or off hand. If false, everyone can glide.");
            showStaminaBar = c.getBoolean("showStaminaBar", "general", true,
                    "Show the stamina bar under the crosshair (client side).");

            glideSpeed = c.getFloat("glideSpeed", "physics", 0.5F, 0.1F, 2.0F,
                    "Horizontal glide speed in blocks per tick (0.5 = 10 blocks/second). Client side.");
            sinkSpeed = c.getFloat("sinkSpeed", "physics", 0.08F, 0.04F, 1.0F,
                    "Descent speed in blocks per tick while gliding (0.08 = 1.6 blocks/second). Do not go below 0.04: dedicated servers may kick for 'flying'. Client side.");

            maxStamina = c.getFloat("maxStamina", "stamina", 100F, 10F, 10000F, "Maximum stamina.");
            staminaDrain = c.getFloat("staminaDrain", "stamina", 0.4F, 0F, 100F,
                    "Stamina spent per tick while gliding (0.4 -> about 12 seconds of flight from full stamina).");
            staminaRegenGround = c.getFloat("staminaRegenGround", "stamina", 1.5F, 0F, 100F,
                    "Stamina regained per tick while standing on the ground.");
            staminaRegenAir = c.getFloat("staminaRegenAir", "stamina", 0.2F, 0F, 100F,
                    "Stamina regained per tick while in the air with the glider folded.");
            minStaminaToStart = c.getFloat("minStaminaToStart", "stamina", 15F, 0F, 10000F,
                    "Minimum stamina needed to open the glider.");
            minStaminaToStart = Math.min(minStaminaToStart, maxStamina);
        } finally {
            if (c.hasChanged()) {
                c.save();
            }
        }
    }
}

package com.skillful;

import java.io.File;
import net.minecraftforge.common.config.Configuration;

/** Config file: config/skillful.cfg */
public class SkillfulConfig {
    public static int maxSkillLevel = 50;
    public static int maxCharacterLevel = 100;
    public static int pointsPerLevel = 1;
    public static float skillXpMultiplier = 1.0F;
    public static float characterXpRatio = 1.0F;
    public static float vanillaXpRatio = 0.2F;
    public static float effectMultiplier = 1.0F;
    public static boolean showHud = true;

    public static void load(File file) {
        Configuration c = new Configuration(file);
        try {
            c.load();
            maxSkillLevel = c.getInt("maxSkillLevel", "skills", 50, 1, 1000,
                    "Maximum level of a skill (levels earned by practice + invested points).");
            skillXpMultiplier = c.getFloat("skillXpMultiplier", "skills", 1.0F, 0.1F, 100F,
                    "Multiplier for skill XP gained from actions.");
            effectMultiplier = c.getFloat("effectMultiplier", "skills", 1.0F, 0F, 10F,
                    "Multiplier for all skill bonuses (speed, double drops, damage, ...).");

            maxCharacterLevel = c.getInt("maxCharacterLevel", "character", 100, 1, 10000,
                    "Maximum character level.");
            pointsPerLevel = c.getInt("pointsPerLevel", "character", 1, 1, 100,
                    "Skill points granted on every character level-up.");
            characterXpRatio = c.getFloat("characterXpRatio", "character", 1.0F, 0F, 100F,
                    "Character XP gained per point of skill XP.");
            vanillaXpRatio = c.getFloat("vanillaXpRatio", "character", 0.2F, 0F, 100F,
                    "Vanilla experience points given per point of skill XP (0 = disabled).");

            showHud = c.getBoolean("showHud", "client", true,
                    "Show the level bar and recent XP gains in the corner of the screen.");
        } finally {
            if (c.hasChanged()) {
                c.save();
            }
        }
    }
}

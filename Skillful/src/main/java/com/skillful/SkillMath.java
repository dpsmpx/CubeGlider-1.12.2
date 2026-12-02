package com.skillful;

/** XP curves and skill bonuses. {@code eff} is the effective skill level (practice + invested). */
public final class SkillMath {
    private SkillMath() {
    }

    public static int skillXpToNext(int level) {
        return 20 + 6 * level + level * level;
    }

    public static int charXpToNext(int level) {
        return 100 + 50 * level + 3 * level * level;
    }

    private static double m() {
        return SkillfulConfig.effectMultiplier;
    }

    /** Mining / Woodcutting / Excavation: block breaking speed. */
    public static double gatherSpeedBonus(int eff) {
        return 0.015D * eff * m();
    }

    /** Mining / Woodcutting / Excavation / Farming: chance for double drops. */
    public static double dropChance(int eff) {
        return Math.min(0.75D, 0.005D * eff * m());
    }

    /** Melee / Archery: damage bonus. */
    public static double damageBonus(int eff) {
        return 0.01D * eff * m();
    }

    /** Toughness: damage reduction. */
    public static double damageReduction(int eff) {
        return Math.min(0.6D, 0.005D * eff * m());
    }

    /** Athletics: movement speed bonus. */
    public static double athleticsSpeed(int eff) {
        return 0.003D * eff * m();
    }

    /** Athletics: blocks subtracted from the fall distance. */
    public static double fallReduction(int eff) {
        return 0.06D * eff * m();
    }
}

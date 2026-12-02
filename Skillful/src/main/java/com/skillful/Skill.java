package com.skillful;

public enum Skill {
    MINING("mining"),
    WOODCUTTING("woodcutting"),
    EXCAVATION("excavation"),
    FARMING("farming"),
    MELEE("melee"),
    ARCHERY("archery"),
    TOUGHNESS("toughness"),
    ATHLETICS("athletics");

    public static final int COUNT = values().length;

    public final String id;

    Skill(String id) {
        this.id = id;
    }

    public String nameKey() {
        return "skill.skillful." + id;
    }

    public static Skill byIndex(int index) {
        return index >= 0 && index < COUNT ? values()[index] : null;
    }
}

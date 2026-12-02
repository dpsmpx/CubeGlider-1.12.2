package com.skillful;

import javax.annotation.Nullable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * All skill data of one player. On the server it lives in a capability,
 * on the client a single copy ({@link ClientSkillData#LOCAL}) mirrors the server.
 */
public class PlayerSkills {
    // ---- saved ----
    public int level = 1;
    public int xp;
    public int points;
    /** Level reached by practice. */
    public final int[] skillLevel = new int[Skill.COUNT];
    /** XP towards the next practice level. */
    public final int[] skillXp = new int[Skill.COUNT];
    /** Points invested by the player (each = +1 level). */
    public final int[] invested = new int[Skill.COUNT];

    // ---- not saved ----
    public boolean dirty = true;
    public int syncCooldown;
    public final int[] pendingGain = new int[Skill.COUNT];
    public boolean hasLastPos;
    public double lastX;
    public double lastZ;
    public float athleticsDistance;
    public int lastDimension;
    public float vanillaCarry; // fractional vanilla XP, persisted

    @Nullable
    public static PlayerSkills of(EntityPlayer player) {
        if (player.world.isRemote) {
            return ClientSkillData.LOCAL;
        }
        return player.getCapability(SkillsCapability.SKILLS, null);
    }

    public int effective(Skill skill) {
        return effective(skill.ordinal());
    }

    public int effective(int index) {
        return Math.min(SkillfulConfig.maxSkillLevel, skillLevel[index] + invested[index]);
    }

    public boolean isSkillMaxed(int index) {
        return skillLevel[index] + invested[index] >= SkillfulConfig.maxSkillLevel;
    }

    /** @return how many practice levels were gained */
    public int addSkillXp(int index, int amount) {
        int ups = 0;
        skillXp[index] += amount;
        while (!isSkillMaxed(index)) {
            int need = SkillMath.skillXpToNext(skillLevel[index]);
            if (skillXp[index] < need) {
                break;
            }
            skillXp[index] -= need;
            skillLevel[index]++;
            ups++;
        }
        if (isSkillMaxed(index)) {
            skillXp[index] = 0;
        }
        return ups;
    }

    /** @return how many character levels were gained (each one also grants skill points) */
    public int addCharacterXp(int amount) {
        int ups = 0;
        xp += amount;
        while (level < SkillfulConfig.maxCharacterLevel) {
            int need = SkillMath.charXpToNext(level);
            if (xp < need) {
                break;
            }
            xp -= need;
            level++;
            points += SkillfulConfig.pointsPerLevel;
            ups++;
        }
        if (level >= SkillfulConfig.maxCharacterLevel) {
            xp = 0;
        }
        return ups;
    }

    public NBTTagCompound writeNBT() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("level", level);
        tag.setInteger("xp", xp);
        tag.setInteger("points", points);
        tag.setFloat("vanillaCarry", vanillaCarry);
        tag.setIntArray("skillLevel", skillLevel.clone());
        tag.setIntArray("skillXp", skillXp.clone());
        tag.setIntArray("invested", invested.clone());
        return tag;
    }

    public void readNBT(NBTTagCompound tag) {
        level = Math.max(1, tag.getInteger("level"));
        xp = Math.max(0, tag.getInteger("xp"));
        points = Math.max(0, tag.getInteger("points"));
        float carry = tag.getFloat("vanillaCarry");
        vanillaCarry = Float.isFinite(carry) ? Math.max(0F, Math.min(0.999999F, carry)) : 0F;
        readArray(tag.getIntArray("skillLevel"), skillLevel);
        readArray(tag.getIntArray("skillXp"), skillXp);
        readArray(tag.getIntArray("invested"), invested);
        dirty = true;
        syncCooldown = 0;
    }

    public void copyFrom(PlayerSkills other) {
        level = other.level;
        xp = other.xp;
        points = other.points;
        vanillaCarry = other.vanillaCarry;
        System.arraycopy(other.skillLevel, 0, skillLevel, 0, Skill.COUNT);
        System.arraycopy(other.skillXp, 0, skillXp, 0, Skill.COUNT);
        System.arraycopy(other.invested, 0, invested, 0, Skill.COUNT);
        dirty = true;
        syncCooldown = 0;
        hasLastPos = false;
    }

    private static void readArray(int[] src, int[] dst) {
        for (int i = 0; i < dst.length; i++) {
            dst[i] = i < src.length ? Math.max(0, src[i]) : 0;
        }
    }
}

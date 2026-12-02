package com.skillful;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.util.FakePlayer;

/** Server-side API: give skill XP, spend skill points. */
public final class SkillManager {
    private SkillManager() {
    }

    public static boolean canEarn(EntityPlayer player) {
        return player instanceof EntityPlayerMP && !(player instanceof FakePlayer)
                && !player.isCreative() && !player.isSpectator();
    }

    /** Adds skill XP (and, through it, character XP). Safe to call with any player. */
    public static void addXp(EntityPlayer player, Skill skill, int baseAmount) {
        if (!canEarn(player) || baseAmount <= 0) {
            return;
        }
        PlayerSkills s = PlayerSkills.of(player);
        if (s == null) {
            return;
        }
        int amount = Math.max(1, Math.round(baseAmount * SkillfulConfig.skillXpMultiplier));
        int index = skill.ordinal();

        if (!s.isSkillMaxed(index)) {
            int ups = s.addSkillXp(index, amount);
            s.pendingGain[index] += amount;
            if (ups > 0) {
                player.sendStatusMessage(new TextComponentTranslation("message.skillful.skill_up",
                        new TextComponentTranslation(skill.nameKey()), String.valueOf(s.effective(index))), true);
            }
        }

        int charGain = Math.round(amount * SkillfulConfig.characterXpRatio);
        if (charGain > 0 && s.level < SkillfulConfig.maxCharacterLevel) {
            int ups = s.addCharacterXp(charGain);
            if (ups > 0) {
                player.sendMessage(new TextComponentTranslation("message.skillful.level_up",
                        String.valueOf(s.level), String.valueOf(s.points)));
                player.world.playSound(null, player.posX, player.posY, player.posZ,
                        SoundEvents.ENTITY_PLAYER_LEVELUP, SoundCategory.PLAYERS, 0.8F, 1.0F);
            }
        }

        if (SkillfulConfig.vanillaXpRatio > 0F) {
            s.vanillaCarry += amount * SkillfulConfig.vanillaXpRatio;
            int whole = (int) s.vanillaCarry;
            if (whole > 0) {
                s.vanillaCarry -= whole;
                player.addExperience(whole);
            }
        }
        s.dirty = true;
    }

    /** Spends one skill point: +1 level in the skill. */
    public static void invest(EntityPlayerMP player, int skillIndex) {
        Skill skill = Skill.byIndex(skillIndex);
        PlayerSkills s = PlayerSkills.of(player);
        if (!canEarn(player) || skill == null || s == null || s.points <= 0 || s.isSkillMaxed(skillIndex)) {
            return;
        }
        s.points--;
        s.invested[skillIndex]++;
        if (s.isSkillMaxed(skillIndex)) {
            s.skillXp[skillIndex] = 0;
        }
        s.dirty = true;
        s.syncCooldown = 0;
        player.sendStatusMessage(new TextComponentTranslation("message.skillful.skill_up",
                new TextComponentTranslation(skill.nameKey()), String.valueOf(s.effective(skillIndex))), true);
    }
}

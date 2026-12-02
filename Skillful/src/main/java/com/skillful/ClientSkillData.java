package com.skillful;

import com.skillful.network.MessageSyncSkills;

/** The client's copy of its own skills (plain data, no client-only imports). */
public final class ClientSkillData {
    public static final PlayerSkills LOCAL = new PlayerSkills();
    /** Recent gains for the HUD. */
    public static final int[] gainAmount = new int[Skill.COUNT];
    public static final long[] gainTime = new long[Skill.COUNT];

    private ClientSkillData() {
    }

    public static void apply(MessageSyncSkills msg) {
        LOCAL.level = msg.level;
        LOCAL.xp = msg.xp;
        LOCAL.points = msg.points;
        System.arraycopy(msg.skillLevel, 0, LOCAL.skillLevel, 0, Skill.COUNT);
        System.arraycopy(msg.skillXp, 0, LOCAL.skillXp, 0, Skill.COUNT);
        System.arraycopy(msg.invested, 0, LOCAL.invested, 0, Skill.COUNT);

        long now = System.currentTimeMillis();
        for (int i = 0; i < Skill.COUNT; i++) {
            if (msg.gain[i] > 0) {
                if (now - gainTime[i] < 3000L) {
                    gainAmount[i] += msg.gain[i];
                } else {
                    gainAmount[i] = msg.gain[i];
                }
                gainTime[i] = now;
            }
        }
    }

    public static void reset() {
        LOCAL.copyFrom(new PlayerSkills());
        for (int i = 0; i < Skill.COUNT; i++) {
            gainAmount[i] = 0;
            gainTime[i] = 0L;
        }
    }
}

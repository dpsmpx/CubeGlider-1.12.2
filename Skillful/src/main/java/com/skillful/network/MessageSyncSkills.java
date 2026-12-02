package com.skillful.network;

import com.skillful.PlayerSkills;
import com.skillful.Skill;
import com.skillful.Skillful;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server -> client: full skill data of the player plus the XP gained since the last sync. */
public class MessageSyncSkills implements IMessage {
    public int level;
    public int xp;
    public int points;
    public int[] skillLevel = new int[Skill.COUNT];
    public int[] skillXp = new int[Skill.COUNT];
    public int[] invested = new int[Skill.COUNT];
    public int[] gain = new int[Skill.COUNT];

    public MessageSyncSkills() {
    }

    public MessageSyncSkills(PlayerSkills s) {
        level = s.level;
        xp = s.xp;
        points = s.points;
        System.arraycopy(s.skillLevel, 0, skillLevel, 0, Skill.COUNT);
        System.arraycopy(s.skillXp, 0, skillXp, 0, Skill.COUNT);
        System.arraycopy(s.invested, 0, invested, 0, Skill.COUNT);
        System.arraycopy(s.pendingGain, 0, gain, 0, Skill.COUNT);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        level = buf.readInt();
        xp = buf.readInt();
        points = buf.readInt();
        for (int i = 0; i < Skill.COUNT; i++) {
            skillLevel[i] = buf.readInt();
            skillXp[i] = buf.readInt();
            invested[i] = buf.readInt();
            gain[i] = buf.readInt();
        }
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(level);
        buf.writeInt(xp);
        buf.writeInt(points);
        for (int i = 0; i < Skill.COUNT; i++) {
            buf.writeInt(skillLevel[i]);
            buf.writeInt(skillXp[i]);
            buf.writeInt(invested[i]);
            buf.writeInt(gain[i]);
        }
    }

    public static class Handler implements IMessageHandler<MessageSyncSkills, IMessage> {
        @Override
        public IMessage onMessage(MessageSyncSkills message, MessageContext ctx) {
            Skillful.proxy.handleSync(message);
            return null;
        }
    }
}

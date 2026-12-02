package com.skillful.network;

import com.skillful.SkillManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: spend one skill point on the given skill. */
public class MessageInvest implements IMessage {
    public int skill;

    public MessageInvest() {
    }

    public MessageInvest(int skill) {
        this.skill = skill;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        skill = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeByte(skill);
    }

    public static class Handler implements IMessageHandler<MessageInvest, IMessage> {
        @Override
        public IMessage onMessage(final MessageInvest message, final MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                SkillManager.invest(player, message.skill);
            });
            return null;
        }
    }
}

package com.cubeglider.network;

import com.cubeglider.server.GliderServer;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Client -> server: "I opened / folded my glider". */
public class MessageGlideRequest implements IMessage {
    public boolean gliding;

    public MessageGlideRequest() {
    }

    public MessageGlideRequest(boolean gliding) {
        this.gliding = gliding;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        gliding = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(gliding);
    }

    public static class Handler implements IMessageHandler<MessageGlideRequest, IMessage> {
        @Override
        public IMessage onMessage(final MessageGlideRequest message, final MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                GliderServer.handleRequest(player, message.gliding);
            });
            return null;
        }
    }
}

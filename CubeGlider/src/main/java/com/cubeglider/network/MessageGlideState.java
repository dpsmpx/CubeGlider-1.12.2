package com.cubeglider.network;

import com.cubeglider.CubeGlider;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server -> client: glide state of a player (used to render other players and to force-stop the local one). */
public class MessageGlideState implements IMessage {
    public int entityId;
    public boolean gliding;

    public MessageGlideState() {
    }

    public MessageGlideState(int entityId, boolean gliding) {
        this.entityId = entityId;
        this.gliding = gliding;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        gliding = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(gliding);
    }

    public static class Handler implements IMessageHandler<MessageGlideState, IMessage> {
        @Override
        public IMessage onMessage(MessageGlideState message, MessageContext ctx) {
            CubeGlider.proxy.handleGlideState(message.entityId, message.gliding);
            return null;
        }
    }
}

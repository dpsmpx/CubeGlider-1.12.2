package com.cubeglider.network;

import com.cubeglider.CubeGlider;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server -> owner: authoritative stamina value. */
public class MessageStamina implements IMessage {
    public float stamina;

    public MessageStamina() {
    }

    public MessageStamina(float stamina) {
        this.stamina = stamina;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        stamina = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(stamina);
    }

    public static class Handler implements IMessageHandler<MessageStamina, IMessage> {
        @Override
        public IMessage onMessage(MessageStamina message, MessageContext ctx) {
            CubeGlider.proxy.handleStamina(message.stamina);
            return null;
        }
    }
}

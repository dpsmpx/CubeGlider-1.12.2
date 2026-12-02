package dev.cubemove.net;

import dev.cubemove.CubeMove;
import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Сервер -> клиенты рядом: "игрок entityId катится в направлении yaw". */
public class PacketRollSync implements IMessage {
    public int entityId;
    public float yaw;

    public PacketRollSync() {
    }

    public PacketRollSync(int entityId, float yaw) {
        this.entityId = entityId;
        this.yaw = yaw;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        entityId = buf.readInt();
        yaw = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeFloat(yaw);
    }

    public static class Handler implements IMessageHandler<PacketRollSync, IMessage> {
        @Override
        public IMessage onMessage(PacketRollSync msg, MessageContext ctx) {
            // Клиентский код вынесен в прокси, чтобы класс спокойно грузился на сервере.
            CubeMove.proxy.onRollSync(msg.entityId, msg.yaw);
            return null;
        }
    }
}

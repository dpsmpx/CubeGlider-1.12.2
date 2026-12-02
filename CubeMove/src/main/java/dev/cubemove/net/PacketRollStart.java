package dev.cubemove.net;

import dev.cubemove.RollManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Клиент -> сервер: "я начал перекат в направлении yaw". */
public class PacketRollStart implements IMessage {
    public float yaw;

    public PacketRollStart() {
    }

    public PacketRollStart(float yaw) {
        this.yaw = yaw;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        yaw = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(yaw);
    }

    public static class Handler implements IMessageHandler<PacketRollStart, IMessage> {
        @Override
        public IMessage onMessage(final PacketRollStart msg, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    RollManager.serverStart(player, msg.yaw);
                }
            });
            return null;
        }
    }
}

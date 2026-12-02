package com.cwchar;

import java.util.UUID;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class Network {
    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel(CWCharacter.MODID);

    public static void init() {
        CHANNEL.registerMessage(SyncHandler.class, PacketSync.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(OpenHandler.class, PacketOpen.class, 1, Side.CLIENT);
        CHANNEL.registerMessage(CreateHandler.class, PacketCreate.class, 2, Side.SERVER);
    }

    /** server -> client: appearance of one player */
    public static class PacketSync implements IMessage {
        public UUID id;
        public CharacterData data;
        public PacketSync() {}
        public PacketSync(UUID id, CharacterData data) { this.id = id; this.data = data; }
        @Override public void toBytes(ByteBuf b) { b.writeLong(id.getMostSignificantBits()); b.writeLong(id.getLeastSignificantBits()); data.toBytes(b); }
        @Override public void fromBytes(ByteBuf b) { id = new UUID(b.readLong(), b.readLong()); data = CharacterData.fromBytes(b); }
    }

    /** server -> client: open creation screen */
    public static class PacketOpen implements IMessage {
        @Override public void toBytes(ByteBuf b) {}
        @Override public void fromBytes(ByteBuf b) {}
    }

    /** client -> server: confirmed character */
    public static class PacketCreate implements IMessage {
        public CharacterData data;
        public PacketCreate() {}
        public PacketCreate(CharacterData data) { this.data = data; }
        @Override public void toBytes(ByteBuf b) { data.toBytes(b); }
        @Override public void fromBytes(ByteBuf b) { data = CharacterData.fromBytes(b); }
    }

    public static class SyncHandler implements IMessageHandler<PacketSync, IMessage> {
        @Override public IMessage onMessage(PacketSync m, MessageContext ctx) { CWCharacter.proxy.onSync(m.id, m.data); return null; }
    }

    public static class OpenHandler implements IMessageHandler<PacketOpen, IMessage> {
        @Override public IMessage onMessage(PacketOpen m, MessageContext ctx) { CWCharacter.proxy.openCreationGui(); return null; }
    }

    public static class CreateHandler implements IMessageHandler<PacketCreate, IMessage> {
        @Override public IMessage onMessage(PacketCreate m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> ServerEvents.apply(p, m.data));
            return null;
        }
    }
}

package com.cwchar;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;

/** /character - reopen the character editor */
public class CommandCharacter extends CommandBase {
    @Override public String getName() { return "character"; }
    @Override public String getUsage(ICommandSender s) { return "/character"; }
    @Override public int getRequiredPermissionLevel() { return 0; }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        EntityPlayerMP p = getCommandSenderAsPlayer(sender);
        Network.CHANNEL.sendTo(new Network.PacketOpen(), p);
    }
}

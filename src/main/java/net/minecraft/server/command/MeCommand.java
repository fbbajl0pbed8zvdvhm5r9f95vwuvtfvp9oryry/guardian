package net.minecraft.server.command;

import java.util.List;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class MeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "me";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.me.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            String var3 = parseText(var1, var2, 0, var1.canUseCommand(1, "me"));
            MinecraftServer.getInstance().getPlayerManager().sendPacket(new ChatMessagePacket("* " + var1.getCommandSourceName() + " " + var3));
        } else {
            throw new IncorrectUsageException("commands.me.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
    }
}


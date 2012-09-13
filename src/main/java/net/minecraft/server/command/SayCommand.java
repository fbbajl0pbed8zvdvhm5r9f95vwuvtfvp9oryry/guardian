package net.minecraft.server.command;

import java.util.List;
import net.minecraft.network.packet.ChatMessagePacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class SayCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "say";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 1;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.say.usage");
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 0) {
            String var3 = parseText(var1, var2, 0, true);
            MinecraftServer.getInstance().getPlayerManager().sendPacket(new ChatMessagePacket(String.format("[%s] %s", var1.getCommandSourceName(), var3)));
        } else {
            throw new IncorrectUsageException("commands.say.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length >= 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}


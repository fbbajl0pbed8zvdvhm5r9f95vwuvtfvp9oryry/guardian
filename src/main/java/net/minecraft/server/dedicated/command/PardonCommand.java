package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class PardonCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "pardon";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return var1.sendMessage("commands.unban.usage");
    }

    @Override
    public boolean canUse(CommandSource var1) {
        return MinecraftServer.getInstance().getPlayerManager().getBans().isEnabled() && super.canUse(var1);
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.getInstance().getPlayerManager().getBans().unban(var2[0]);
            sendSuccess(var1, "commands.unban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.unban.usage");
        }
    }

    @Override
    public List<String> getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerManager().getBans().getBans().keySet()) : null;
    }
}


package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class SetIdleTimeoutCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "setidletimeout";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.setidletimeout.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length != 1) {
            throw new IncorrectUsageException("commands.setidletimeout.usage");
        }

        int i = parseInt(strings[0], 0);
        minecraftServer.setPlayerIdleTimeout(i);
        sendSuccess(commandSource, this, "commands.setidletimeout.success", i);
    }
}


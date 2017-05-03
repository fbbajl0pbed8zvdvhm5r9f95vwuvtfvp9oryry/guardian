package net.minecraft.server.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class ReloadCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "reload";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.reload.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length > 0) {
            throw new IncorrectUsageException("commands.reload.usage");
        }

        minecraftServer.reloadResources();
        sendSuccess(commandSource, this, "commands.reload.success");
    }
}


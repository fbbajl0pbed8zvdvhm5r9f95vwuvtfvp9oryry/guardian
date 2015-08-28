package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;

public class StopCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "stop";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.stop.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (minecraftServer.worlds != null) {
            sendSuccess(commandSource, this, "commands.stop.start");
        }

        minecraftServer.stop();
    }
}


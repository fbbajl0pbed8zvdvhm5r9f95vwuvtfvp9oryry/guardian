package net.minecraft.server.integrated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.world.WorldSettings;

public class PublishCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "publish";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.publish.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        String string = minecraftServer.publish(WorldSettings.GameMode.SURVIVAL, false);
        if (string != null) {
            sendSuccess(commandSource, this, "commands.publish.started", string);
        } else {
            sendSuccess(commandSource, this, "commands.publish.failed");
        }
    }
}


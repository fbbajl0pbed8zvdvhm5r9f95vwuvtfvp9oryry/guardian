package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;

public class SaveOffCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "save-off";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.save-off.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        MinecraftServer minecraftServer = MinecraftServer.getInstance();
        boolean bl = false;

        for (int i = 0; i < minecraftServer.worlds.length; i++) {
            if (minecraftServer.worlds[i] != null) {
                ServerWorld serverWorld = minecraftServer.worlds[i];
                if (!serverWorld.savingDisabled) {
                    serverWorld.savingDisabled = true;
                    bl = true;
                }
            }
        }

        if (bl) {
            sendSuccess(commandSource, this, "commands.save.disabled");
        } else {
            throw new CommandException("commands.save-off.alreadyOff");
        }
    }
}


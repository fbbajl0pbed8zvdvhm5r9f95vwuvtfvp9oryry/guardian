package net.minecraft.server.dedicated.command;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;

public class SaveOnCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "save-on";
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.save-on.usage";
    }

    @Override
    public void run(CommandSource commandSource, String[] strings) throws CommandException {
        MinecraftServer minecraftServer = MinecraftServer.getInstance();
        boolean bl = false;

        for (int i = 0; i < minecraftServer.worlds.length; i++) {
            if (minecraftServer.worlds[i] != null) {
                ServerWorld serverWorld = minecraftServer.worlds[i];
                if (serverWorld.savingDisabled) {
                    serverWorld.savingDisabled = false;
                    bl = true;
                }
            }
        }

        if (bl) {
            sendSuccess(commandSource, this, "commands.save.enabled");
        } else {
            throw new CommandException("commands.save-on.alreadyOn");
        }
    }
}


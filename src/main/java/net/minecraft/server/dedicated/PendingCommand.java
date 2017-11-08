package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandSourceStack;

@Environment(EnvType.SERVER)
public class PendingCommand {
    public final String command;
    public final CommandSourceStack source;

    public PendingCommand(String string, CommandSourceStack commandSourceStack) {
        this.command = string;
        this.source = commandSourceStack;
    }
}


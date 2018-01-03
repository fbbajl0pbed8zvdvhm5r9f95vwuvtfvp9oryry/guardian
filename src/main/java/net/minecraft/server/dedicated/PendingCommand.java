package net.minecraft.server.dedicated;

import net.minecraft.server.command.source.CommandSourceStack;

public class PendingCommand {
    public final String command;
    public final CommandSourceStack source;

    public PendingCommand(String string, CommandSourceStack commandSourceStack) {
        this.command = string;
        this.source = commandSourceStack;
    }
}


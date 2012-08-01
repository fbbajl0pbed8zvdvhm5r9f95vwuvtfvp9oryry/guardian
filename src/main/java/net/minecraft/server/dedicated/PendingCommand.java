package net.minecraft.server.dedicated;

import net.minecraft.server.command.source.CommandSource;

public class PendingCommand {
    public final String command;
    public final CommandSource source;

    public PendingCommand(String var1, CommandSource var2) {
        this.command = var1;
        this.source = var2;
    }
}


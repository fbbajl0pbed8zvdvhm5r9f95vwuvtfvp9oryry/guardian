package net.minecraft.server.dedicated;

import net.minecraft.command.CommandSource;

public class PendingServerCommand {
    public final String command;
    public final CommandSource source;

    public PendingServerCommand(String var1, CommandSource var2) {
        this.command = var1;
        this.source = var2;
    }
}


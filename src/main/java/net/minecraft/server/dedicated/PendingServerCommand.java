package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandSource;

@Environment(EnvType.SERVER)
public class PendingServerCommand {
    public final String command;
    public final CommandSource source;

    public PendingServerCommand(String string, CommandSource commandSource) {
        this.command = string;
        this.source = commandSource;
    }
}


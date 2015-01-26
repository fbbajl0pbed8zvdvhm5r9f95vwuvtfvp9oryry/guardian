package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandSource;

@Environment(EnvType.SERVER)
public class PendingCommand {
    public final String command;
    public final CommandSource source;

    public PendingCommand(String string, CommandSource commandSource) {
        this.command = string;
        this.source = commandSource;
    }
}


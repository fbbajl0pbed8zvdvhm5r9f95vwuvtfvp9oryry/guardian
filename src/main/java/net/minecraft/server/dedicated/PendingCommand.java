package net.minecraft.server.dedicated;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.command.source.CommandSource;

@Environment(EnvType.SERVER)
public class PendingCommand {
    public final String command;
    public final CommandSource source;

    public PendingCommand(String var1, CommandSource var2) {
        this.command = var1;
        this.source = var2;
    }
}


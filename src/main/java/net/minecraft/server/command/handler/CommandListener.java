package net.minecraft.server.command.handler;

import net.minecraft.server.command.Command;
import net.minecraft.server.command.source.CommandSource;

public interface CommandListener {
    void sendSuccess(CommandSource commandSource, Command command, int i, String string, Object... objects);
}


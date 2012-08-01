package net.minecraft.server.command.handler;

import net.minecraft.server.command.source.CommandSource;

public interface CommandListener {
    void sendSuccess(CommandSource commandSource, int i, String string, Object... objects);
}


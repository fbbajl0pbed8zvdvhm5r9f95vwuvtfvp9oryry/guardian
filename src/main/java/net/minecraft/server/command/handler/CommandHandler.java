package net.minecraft.server.command.handler;

import java.util.List;
import java.util.Map;
import net.minecraft.server.command.source.CommandSource;

public interface CommandHandler {
    void run(CommandSource commandSource, String string);

    List getSuggestions(CommandSource commandSource, String string);

    List getAvailableCommands(CommandSource commandSource);

    Map getCommands();
}


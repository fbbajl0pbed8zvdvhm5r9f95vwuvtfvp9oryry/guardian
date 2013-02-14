package net.minecraft.server.command.handler;

import java.util.List;
import java.util.Map;
import net.minecraft.server.command.Command;
import net.minecraft.server.command.source.CommandSource;

public interface CommandHandler {
    int run(CommandSource commandSource, String string);

    List<String> getSuggestions(CommandSource commandSource, String string);

    List<Command> getAvailableCommands(CommandSource commandSource);

    Map<String, Command> getCommands();
}


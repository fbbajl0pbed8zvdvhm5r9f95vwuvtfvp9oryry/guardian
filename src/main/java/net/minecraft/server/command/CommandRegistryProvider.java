package net.minecraft.server.command;

import java.util.List;
import java.util.Map;
import net.minecraft.command.CommandSource;

public interface CommandRegistryProvider {
    void executeCommand(CommandSource source, String input);

    List method_3311(CommandSource source, String string);

    List method_3309(CommandSource source);

    Map getCommandMap();
}


package net.minecraft.server.command;

import java.util.List;
import java.util.Map;
import net.minecraft.command.CommandSource;

public interface CommandRegistryProvider {
    int execute(CommandSource source, String name);

    List method_3311(CommandSource source, String string);

    List method_3309(CommandSource source);

    Map getCommandMap();
}


package net.minecraft.server.command.handler;

import java.util.List;
import java.util.Map;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public interface CommandHandler {
    int run(CommandSource commandSource, String string);

    List getSuggestions(CommandSource commandSource, String string, BlockPos blockPos);

    List getAvailableCommands(CommandSource commandSource);

    Map getCommands();
}


package net.minecraft.server.command.handler;

import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.server.command.Command;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public interface CommandHandler {
    int run(CommandSource commandSource, String string);

    List<String> getSuggestions(CommandSource commandSource, String string, @Nullable BlockPos blockPos);

    List<Command> getAvailableCommands(CommandSource commandSource);

    Map<String, Command> getCommands();
}


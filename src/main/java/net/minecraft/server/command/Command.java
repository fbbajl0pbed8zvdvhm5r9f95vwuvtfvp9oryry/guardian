package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public interface Command extends Comparable<Command> {
    String getName();

    String getUsage(CommandSource commandSource);

    List<String> getAliases();

    void run(CommandSource commandSource, String[] strings) throws CommandException;

    boolean canUse(CommandSource commandSource);

    List<String> getSuggestions(CommandSource commandSource, String[] strings, BlockPos blockPos);

    boolean hasTargetSelectorAt(String[] strings, int i);
}


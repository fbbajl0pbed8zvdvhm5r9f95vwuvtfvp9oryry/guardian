package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.command.source.CommandSource;

public interface Command extends Comparable {
    String getName();

    String getUsage(CommandSource commandSource);

    List getAliases();

    void run(CommandSource commandSource, String[] strings);

    boolean canUse(CommandSource commandSource);

    List getSuggestions(CommandSource commandSource, String[] strings);

    boolean hasTargetSelectorAt(String[] strings, int i);
}


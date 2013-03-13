package net.minecraft.command;

import java.util.List;

public interface Command extends Comparable {
    String getCommandName();

    String getUsageTranslationKey(CommandSource source);

    List getAliases();

    void execute(CommandSource source, String[] args);

    boolean isAccessible(CommandSource source);

    List method_3276(CommandSource source, String[] strings);

    boolean isUsernameAtIndex(String[] args, int index);
}


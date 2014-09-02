package net.minecraft.command;

import java.util.List;
import net.minecraft.util.math.BlockPos;

public interface Command extends Comparable {
    String getCommandName();

    String getUsageTranslationKey(CommandSource source);

    List getAliases();

    void execute(CommandSource source, String[] args);

    boolean isAccessible(CommandSource source);

    List getAutoCompleteHints(CommandSource source, String[] args, BlockPos pos);

    boolean isUsernameAtIndex(String[] args, int index);
}


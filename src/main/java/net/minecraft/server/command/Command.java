package net.minecraft.server.command;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public interface Command extends Comparable<Command> {
    String getName();

    String getUsage(CommandSource commandSource);

    List<String> getAliases();

    void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException;

    boolean canUse(MinecraftServer minecraftServer, CommandSource commandSource);

    List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos);

    boolean hasTargetSelectorAt(String[] strings, int i);
}


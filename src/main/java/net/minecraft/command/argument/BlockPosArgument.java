package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.util.math.BlockPos;

public class BlockPosArgument implements ArgumentType<Coordinates> {
    public static final SimpleCommandExceptionType f_30268453 = new SimpleCommandExceptionType("argument.pos.incomplete", "Incomplete (expected 3 coordinates)");
    public static final SimpleCommandExceptionType UNLOADED_EXCEPTION = new SimpleCommandExceptionType("argument.pos.unloaded", "That position is not loaded");
    public static final SimpleCommandExceptionType OUT_OF_WORLD_EXCEPTION = new SimpleCommandExceptionType(
        "argument.pos.outofworld", "That position is out of this world!"
    );

    public static BlockPosArgument blockPos() {
        return new BlockPosArgument();
    }

    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        BlockPos blockPos = commandContext.getArgument(string, Coordinates.class).getBlockPos(commandContext.getSource());
        if (!commandContext.getSource().getWorld().isChunkLoaded(blockPos)) {
            throw UNLOADED_EXCEPTION.create();
        } else if (!commandContext.getSource().getWorld().contains(blockPos)) {
            throw OUT_OF_WORLD_EXCEPTION.create();
        } else {
            return blockPos;
        }
    }

    public static BlockPos getBlockPos(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Coordinates.class).getBlockPos(commandContext.getSource());
    }

    public <S> Coordinates parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        if (!stringReader.canRead()) {
            throw f_30268453.createWithContext(stringReader);
        }

        Coordinate coordinate = Coordinate.parseInt(stringReader);
        if (stringReader.canRead() && stringReader.peek() == ' ') {
            stringReader.skip();
            Coordinate coordinate2 = Coordinate.parseInt(stringReader);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate3 = Coordinate.parseInt(stringReader);
                return new GlobalCoordinates(coordinate, coordinate2, coordinate3);
            } else {
                stringReader.setCursor(i);
                throw f_30268453.createWithContext(stringReader);
            }
        } else {
            stringReader.setCursor(i);
            throw f_30268453.createWithContext(stringReader);
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return commandContext.getSource() instanceof SuggestionProvider
            ? SuggestionProvider.suggestMatching(((SuggestionProvider)commandContext.getSource()).getCoordinates(false), suggestionsBuilder)
            : Suggestions.empty();
    }
}


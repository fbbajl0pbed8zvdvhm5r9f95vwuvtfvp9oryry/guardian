package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class BlockPosArgument implements ArgumentType<Coordinates> {
    private static final Collection<String> EXAMPLES = Arrays.asList("0 0 0", "~ ~ ~", "^ ^ ^", "^1 ^ ^-5", "~0.5 ~1 ~-5");
    public static final SimpleCommandExceptionType UNLOADED_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos.unloaded"));
    public static final SimpleCommandExceptionType OUT_OF_WORLD_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos.outofworld"));

    public static BlockPosArgument blockPos() {
        return new BlockPosArgument();
    }

    public static BlockPos getLoadedBlockPos(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        BlockPos blockPos = commandContext.getArgument(string, Coordinates.class).getBlockPos(commandContext.getSource());
        if (!commandContext.getSource().getWorld().isChunkLoaded(blockPos)) {
            throw UNLOADED_EXCEPTION.create();
        } else {
            commandContext.getSource().getWorld();
            if (!ServerWorld.contains(blockPos)) {
                throw OUT_OF_WORLD_EXCEPTION.create();
            } else {
                return blockPos;
            }
        }
    }

    public static BlockPos getBlockPos(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, Coordinates.class).getBlockPos(commandContext.getSource());
    }

    public Coordinates parse(StringReader stringReader) throws CommandSyntaxException {
        return stringReader.canRead() && stringReader.peek() == '^' ? LocalCoordinates.parse(stringReader) : GlobalCoordinates.parseInt(stringReader);
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        if (!(commandContext.getSource() instanceof SuggestionProvider)) {
            return Suggestions.empty();
        }

        String string = suggestionsBuilder.getRemaining();
        Collection<SuggestionProvider.Coordinate> collection;
        if (!string.isEmpty() && string.charAt(0) == '^') {
            collection = Collections.singleton(SuggestionProvider.Coordinate.DEFAULT_LOCAL);
        } else {
            collection = ((SuggestionProvider)commandContext.getSource()).getCoordinates(false);
        }

        return SuggestionProvider.suggestCoordinates(string, collection, suggestionsBuilder, stringx -> {
            try {
                this.parse(new StringReader(stringx));
                return true;
            } catch (CommandSyntaxException commandSyntaxException) {
                return false;
            }
        });
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}


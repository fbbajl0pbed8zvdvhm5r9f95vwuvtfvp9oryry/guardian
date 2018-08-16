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
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class ColumnPosArgument implements ArgumentType<Coordinates> {
    private static final Collection<String> EXAMPLES = Arrays.asList("0 0", "~ ~", "~1 ~-2", "^ ^", "^-1 ^0");
    public static final SimpleCommandExceptionType INCOMPLETE_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.pos2d.incomplete"));

    public static ColumnPosArgument columnPos() {
        return new ColumnPosArgument();
    }

    public static ColumnPosArgument.ColumnPos getColumnPos(CommandContext<CommandSourceStack> commandContext, String string) {
        BlockPos blockPos = commandContext.getArgument(string, Coordinates.class).getBlockPos(commandContext.getSource());
        return new ColumnPosArgument.ColumnPos(blockPos.getX(), blockPos.getZ());
    }

    public Coordinates parse(StringReader stringReader) throws CommandSyntaxException {
        int i = stringReader.getCursor();
        if (!stringReader.canRead()) {
            throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
        } else {
            Coordinate coordinate = Coordinate.parseInt(stringReader);
            if (stringReader.canRead() && stringReader.peek() == ' ') {
                stringReader.skip();
                Coordinate coordinate2 = Coordinate.parseInt(stringReader);
                return new GlobalCoordinates(coordinate, new Coordinate(true, 0.0), coordinate2);
            } else {
                stringReader.setCursor(i);
                throw INCOMPLETE_EXCEPTION.createWithContext(stringReader);
            }
        }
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

        return SuggestionProvider.suggestHorizontalCoordinates(string, collection, suggestionsBuilder, CommandManager.validator(this::parse));
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    public static class ColumnPos {
        public final int x;
        public final int z;

        public ColumnPos(int i, int j) {
            this.x = i;
            this.z = j;
        }

        @Override
        public String toString() {
            return "[" + this.x + ", " + this.z + "]";
        }
    }
}


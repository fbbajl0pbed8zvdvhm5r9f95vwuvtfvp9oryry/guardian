package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class ScoreboardDisplaySlotArgument implements ArgumentType<Integer> {
    private static final Collection<String> EXAMPLES = Arrays.asList("sidebar", "foo.bar");
    public static final DynamicCommandExceptionType INVALID_DISPLAY_SLOT_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.scoreboardDisplaySlot.invalid", object)
    );

    private ScoreboardDisplaySlotArgument() {
    }

    public static ScoreboardDisplaySlotArgument displaySlot() {
        return new ScoreboardDisplaySlotArgument();
    }

    public static int getDisplaySlot(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, Integer.class);
    }

    public Integer parse(StringReader stringReader) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        int i = Scoreboard.getDisplaySlot(string);
        if (i == -1) {
            throw INVALID_DISPLAY_SLOT_EXCEPTION.create(string);
        } else {
            return i;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestMatching(Scoreboard.getDisplayLocations(), suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}


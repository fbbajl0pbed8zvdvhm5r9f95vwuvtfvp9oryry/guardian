package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.command.source.CommandSourceStack;

public class ObjectiveArgument implements ArgumentType<String> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "*", "012");
    private static final ParameterizedCommandExceptionType NOT_FOUND_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.objective.notFound", "Unknown scoreboard objective '${name}'", "name"
    );
    private static final ParameterizedCommandExceptionType READ_ONLY_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.objective.readonly", "Scoreboard objective '${name}' is read-only", "name"
    );
    public static final ParameterizedCommandExceptionType NAME_TOO_LONG_EXCEPTION = new ParameterizedCommandExceptionType(
        "commands.scoreboard.objectives.add.longName", "Objective names cannot be longer than ${max} characters", "max"
    );

    public static ObjectiveArgument objective() {
        return new ObjectiveArgument();
    }

    public static ScoreboardObjective getObjective(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        String string2 = commandContext.getArgument(string, String.class);
        Scoreboard scoreboard = commandContext.getSource().getServer().getScoreboard();
        ScoreboardObjective scoreboardObjective = scoreboard.getObjective(string2);
        if (scoreboardObjective == null) {
            throw NOT_FOUND_EXCEPTION.create(string2);
        } else {
            return scoreboardObjective;
        }
    }

    public static ScoreboardObjective getWritableObjective(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        ScoreboardObjective scoreboardObjective = getObjective(commandContext, string);
        if (scoreboardObjective.getCriterion().isReadOnly()) {
            throw READ_ONLY_EXCEPTION.create(scoreboardObjective.getName());
        } else {
            return scoreboardObjective;
        }
    }

    public <S> String parse(StringReader stringReader) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        if (string.length() > 16) {
            throw NAME_TOO_LONG_EXCEPTION.create(16);
        } else {
            return string;
        }
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        if (commandContext.getSource() instanceof CommandSourceStack) {
            return SuggestionProvider.suggestMatching(
                ((CommandSourceStack)commandContext.getSource()).getServer().getScoreboard().getObjectiveNames(), suggestionsBuilder
            );
        } else if (commandContext.getSource() instanceof SuggestionProvider) {
            SuggestionProvider suggestionProvider = (SuggestionProvider)commandContext.getSource();
            return suggestionProvider.suggest(commandContext, suggestionsBuilder);
        } else {
            return Suggestions.empty();
        }
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }
}


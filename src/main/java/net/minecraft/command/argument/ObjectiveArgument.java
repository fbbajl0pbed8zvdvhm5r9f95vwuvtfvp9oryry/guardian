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
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class ObjectiveArgument implements ArgumentType<String> {
    private static final Collection<String> EXAMPLES = Arrays.asList("foo", "*", "012");
    private static final DynamicCommandExceptionType NOT_FOUND_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.objective.notFound", object)
    );
    private static final DynamicCommandExceptionType READ_ONLY_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("arguments.objective.readonly", object)
    );
    public static final DynamicCommandExceptionType NAME_TOO_LONG_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("commands.scoreboard.objectives.add.longName", object)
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

    public String parse(StringReader stringReader) throws CommandSyntaxException {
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


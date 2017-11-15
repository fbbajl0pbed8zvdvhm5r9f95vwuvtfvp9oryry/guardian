package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Collection;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.server.command.source.CommandSourceStack;

public class ObjectiveArgument implements ArgumentType<String> {
    private static final ParameterizedCommandExceptionType NOT_FOUND_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.objective.notFound", "Unknown scoreboard objective '${name}'", "name"
    );
    private static final ParameterizedCommandExceptionType READ_ONLY_EXCEPTION = new ParameterizedCommandExceptionType(
        "arguments.objective.readonly", "Scoreboard objective '${name}' is read-only", "name"
    );

    public static ObjectiveArgument objective() {
        return new ObjectiveArgument();
    }

    public static ScoreboardObjective getObjective(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        String string2 = commandContext.getArgument(string, String.class);
        Scoreboard scoreboard = commandContext.getSource().getServer().worlds[0].getScoreboard();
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

    public <S> String parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        return stringReader.readUnquotedString();
    }

    @Override
    public <S> CompletableFuture<Collection<String>> listSuggestions(CommandContext<S> commandContext, String string) {
        if (commandContext.getSource() instanceof CommandSourceStack) {
            return SuggestionProvider.suggestMatching(((CommandSourceStack)commandContext.getSource()).getWorld().getScoreboard().getObjectiveNames(), string);
        } else if (commandContext.getSource() instanceof SuggestionProvider) {
            SuggestionProvider suggestionProvider = (SuggestionProvider)commandContext.getSource();
            return suggestionProvider.suggest(commandContext, string);
        } else {
            return CompletableFuture.completedFuture(Collections.emptyList());
        }
    }
}


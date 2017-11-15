package net.minecraft.command.argument;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.context.CommandContextBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.ParameterizedCommandExceptionType;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.command.source.CommandSourceStack;

public class ScoreboardCriterionArgument implements ArgumentType<ScoreboardCriterion> {
    public static final ParameterizedCommandExceptionType INVALID_CRITERION_EXCEPTION = new ParameterizedCommandExceptionType(
        "argument.criteria.invalid", "Unknown criteria '${value}'", "value"
    );

    private ScoreboardCriterionArgument() {
    }

    public static ScoreboardCriterionArgument criterion() {
        return new ScoreboardCriterionArgument();
    }

    public static ScoreboardCriterion getCriterion(CommandContext<CommandSourceStack> commandContext, String string) {
        return commandContext.getArgument(string, ScoreboardCriterion.class);
    }

    public <S> ScoreboardCriterion parse(StringReader stringReader, CommandContextBuilder<S> commandContextBuilder) throws CommandSyntaxException {
        String string = stringReader.readUnquotedString();
        ScoreboardCriterion scoreboardCriterion = ScoreboardCriterion.BY_NAME.get(string);
        if (scoreboardCriterion == null) {
            throw INVALID_CRITERION_EXCEPTION.create(string);
        } else {
            return scoreboardCriterion;
        }
    }

    @Override
    public <S> CompletableFuture<Collection<String>> listSuggestions(CommandContext<S> commandContext, String string) {
        return SuggestionProvider.suggestMatching(ScoreboardCriterion.BY_NAME.keySet(), string);
    }
}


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
import java.util.concurrent.CompletableFuture;
import net.minecraft.command.SuggestionProvider;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;

public class OperationArgument implements ArgumentType<OperationArgument.Operation> {
    private static final Collection<String> EXAMPLES = Arrays.asList("=", ">", "<");
    private static final SimpleCommandExceptionType INVALID_OPERATION_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("arguments.operation.invalid")
    );
    private static final SimpleCommandExceptionType DIVIDE_BY_ZERO_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("arguments.operation.div0"));

    public static OperationArgument operation() {
        return new OperationArgument();
    }

    public static OperationArgument.Operation getOperation(CommandContext<CommandSourceStack> commandContext, String string) throws CommandSyntaxException {
        return commandContext.getArgument(string, OperationArgument.Operation.class);
    }

    public OperationArgument.Operation parse(StringReader stringReader) throws CommandSyntaxException {
        if (!stringReader.canRead()) {
            throw INVALID_OPERATION_EXCEPTION.create();
        }

        int i = stringReader.getCursor();

        while (stringReader.canRead() && stringReader.peek() != ' ') {
            stringReader.skip();
        }

        return getOperation(stringReader.getString().substring(i, stringReader.getCursor()));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> commandContext, SuggestionsBuilder suggestionsBuilder) {
        return SuggestionProvider.suggestMatching(new String[]{"=", "+=", "-=", "*=", "/=", "%=", "<", ">", "><"}, suggestionsBuilder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    private static OperationArgument.Operation getOperation(String string) throws CommandSyntaxException {
        return string.equals("><") ? (scoreboardScore, scoreboardScore2) -> {
            int i = scoreboardScore.get();
            scoreboardScore.set(scoreboardScore2.get());
            scoreboardScore2.set(i);
        } : getSimpleOperation(string);
    }

    private static OperationArgument.SimpleOperation getSimpleOperation(String string) throws CommandSyntaxException {
        switch (string) {
            case "=":
                return (i, j) -> j;
            case "+=":
                return (i, j) -> i + j;
            case "-=":
                return (i, j) -> i - j;
            case "*=":
                return (i, j) -> i * j;
            case "/=":
                return (i, j) -> {
                    if (j == 0) {
                        throw DIVIDE_BY_ZERO_EXCEPTION.create();
                    } else {
                        return MathHelper.floorDiv(i, j);
                    }
                };
            case "%=":
                return (i, j) -> {
                    if (j == 0) {
                        throw DIVIDE_BY_ZERO_EXCEPTION.create();
                    } else {
                        return MathHelper.floorMod(i, j);
                    }
                };
            case "<":
                return Math::min;
            case ">":
                return Math::max;
            default:
                throw INVALID_OPERATION_EXCEPTION.create();
        }
    }

    @FunctionalInterface
    public interface Operation {
        void apply(ScoreboardScore scoreboardScore, ScoreboardScore scoreboardScore2) throws CommandSyntaxException;
    }

    @FunctionalInterface
    interface SimpleOperation extends OperationArgument.Operation {
        int apply(int i, int j) throws CommandSyntaxException;

        @Override
        default void apply(ScoreboardScore scoreboardScore, ScoreboardScore scoreboardScore2) throws CommandSyntaxException {
            scoreboardScore.set(this.apply(scoreboardScore.get(), scoreboardScore2.get()));
        }
    }
}


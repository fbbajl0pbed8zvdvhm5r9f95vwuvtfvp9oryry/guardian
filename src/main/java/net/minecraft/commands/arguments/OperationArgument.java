package net.minecraft.commands.arguments;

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
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.Score;

public class OperationArgument implements ArgumentType<OperationArgument.Operation> {
    private static final Collection<String> EXAMPLES = Arrays.asList("=", ">", "<");
    private static final SimpleCommandExceptionType ERROR_INVALID_OPERATION = new SimpleCommandExceptionType(
        new TranslatableComponent("arguments.operation.invalid")
    );
    private static final SimpleCommandExceptionType ERROR_DIVIDE_BY_ZERO = new SimpleCommandExceptionType(new TranslatableComponent("arguments.operation.div0"));

    public static OperationArgument operation() {
        return new OperationArgument();
    }

    public static OperationArgument.Operation getOperation(CommandContext<CommandSourceStack> context, String name) throws CommandSyntaxException {
        return context.getArgument(name, OperationArgument.Operation.class);
    }

    public OperationArgument.Operation parse(StringReader reader) throws CommandSyntaxException {
        if (!reader.canRead()) {
            throw ERROR_INVALID_OPERATION.create();
        }

        int i = reader.getCursor();

        while (reader.canRead() && reader.peek() != ' ') {
            reader.skip();
        }

        return getOperation(reader.getString().substring(i, reader.getCursor()));
    }

    @Override
    public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> context, SuggestionsBuilder builder) {
        return SharedSuggestionProvider.suggest(new String[]{"=", "+=", "-=", "*=", "/=", "%=", "<", ">", "><"}, builder);
    }

    @Override
    public Collection<String> getExamples() {
        return EXAMPLES;
    }

    /**
     * Makes an {@link net.minecraft.commands.arguments.OperationArgument.Operation} instance based on the given name. This method handles all operations.
     */
    private static OperationArgument.Operation getOperation(String name) throws CommandSyntaxException {
        return name.equals("><") ? (targetScore, sourceScore) -> {
            int i = targetScore.getScore();
            targetScore.setScore(sourceScore.getScore());
            sourceScore.setScore(i);
        } : getSimpleOperation(name);
    }

    /**
     * Makes an {@link net.minecraft.commands.arguments.OperationArgument.Operation} instance based on the given name. This method actually returns {@link net.minecraft.commands.arguments.OperationArgument.SimpleOperation}, which is used as a functional interface target with 2 ints. It handles all operations other than swap (><).
     */
    private static OperationArgument.SimpleOperation getSimpleOperation(String name) throws CommandSyntaxException {
        switch (name) {
            case "=":
                return (targetScore, sourceScore) -> sourceScore;
            case "+=":
                return (targetScore, sourceScore) -> targetScore + sourceScore;
            case "-=":
                return (targetScore, sourceScore) -> targetScore - sourceScore;
            case "*=":
                return (targetScore, sourceScore) -> targetScore * sourceScore;
            case "/=":
                return (targetScore, sourceScore) -> {
                    if (sourceScore == 0) {
                        throw ERROR_DIVIDE_BY_ZERO.create();
                    } else {
                        return Mth.intFloorDiv(targetScore, sourceScore);
                    }
                };
            case "%=":
                return (targetScore, sourceScore) -> {
                    if (sourceScore == 0) {
                        throw ERROR_DIVIDE_BY_ZERO.create();
                    } else {
                        return Mth.positiveModulo(targetScore, sourceScore);
                    }
                };
            case "<":
                return Math::min;
            case ">":
                return Math::max;
            default:
                throw ERROR_INVALID_OPERATION.create();
        }
    }

    @FunctionalInterface
    public interface Operation {
        void apply(Score targetScore, Score sourceScore) throws CommandSyntaxException;
    }

    @FunctionalInterface
    interface SimpleOperation extends OperationArgument.Operation {
        int apply(int targetScore, int sourceScore) throws CommandSyntaxException;

        @Override
        default void apply(Score targetScore, Score sourceScore) throws CommandSyntaxException {
            targetScore.setScore(this.apply(targetScore.getScore(), sourceScore.getScore()));
        }
    }
}


package net.minecraft.command.argument.packrat;

import javax.annotation.Nullable;

public interface ParsingRule<S, T> {
    @Nullable
    T parse(ParsingState<S> state);

    static <S, T> ParsingRule<S, T> of(Term<S> term, ParsingRule.RuleAction<S, T> action) {
        return new ParsingRule.SimpleRule<>(action, term);
    }

    static <S, T> ParsingRule<S, T> of(Term<S> term, ParsingRule.StatelessAction<S, T> action) {
        return new ParsingRule.SimpleRule<>(action, term);
    }

    @FunctionalInterface
    interface RuleAction<S, T> {
        @Nullable
        T run(ParsingState<S> state);
    }

    record SimpleRule<S, T>(ParsingRule.RuleAction<S, T> action, Term<S> child) implements ParsingRule<S, T> {
        @Nullable
        @Override
        public T parse(ParsingState<S> state) {
            ParseResults parseResults = state.method_68187();
            parseResults.method_68217();

            try {
                return this.child.matches(state, parseResults, Cut.NOOP) ? this.action.run(state) : null;
            } finally {
                parseResults.method_68220();
            }
        }
    }

    @FunctionalInterface
    interface StatelessAction<S, T> extends ParsingRule.RuleAction<S, T> {
        T run(ParseResults results);

        @Override
        default T run(ParsingState<S> state) {
            return this.run(state.method_68187());
        }
    }
}


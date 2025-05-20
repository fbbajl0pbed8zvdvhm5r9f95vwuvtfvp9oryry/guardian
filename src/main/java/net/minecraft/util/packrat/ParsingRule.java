package net.minecraft.util.packrat;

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
        T run(ParsingState<S> parsingState);
    }

    record SimpleRule<S, T>(ParsingRule.RuleAction<S, T> action, Term<S> child) implements ParsingRule<S, T> {
        @Nullable
        @Override
        public T parse(ParsingState<S> state) {
            ParseResults parseResults = state.getResults();
            parseResults.pushFrame();

            try {
                return this.child.matches(state, parseResults, Cut.NOOP) ? this.action.run(state) : null;
            } finally {
                parseResults.popFrame();
            }
        }
    }

    @FunctionalInterface
    interface StatelessAction<S, T> extends ParsingRule.RuleAction<S, T> {
        T run(ParseResults parseResults);

        @Override
        default T run(ParsingState<S> parsingState) {
            return this.run(parsingState.getResults());
        }
    }
}


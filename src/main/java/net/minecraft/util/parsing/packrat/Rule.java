package net.minecraft.util.parsing.packrat;

import javax.annotation.Nullable;

public interface Rule<S, T> {
    @Nullable
    T parse(ParseState<S> parseState);

    static <S, T> Rule<S, T> fromTerm(Term<S> child, Rule.RuleAction<S, T> action) {
        return new Rule.WrappedTerm<>(action, child);
    }

    static <S, T> Rule<S, T> fromTerm(Term<S> child, Rule.SimpleRuleAction<S, T> action) {
        return new Rule.WrappedTerm<>(action, child);
    }

    @FunctionalInterface
    interface RuleAction<S, T> {
        @Nullable
        T run(ParseState<S> parseState);
    }

    @FunctionalInterface
    interface SimpleRuleAction<S, T> extends Rule.RuleAction<S, T> {
        T run(Scope scope);

        @Override
        default T run(ParseState<S> parseState) {
            return this.run(parseState.scope());
        }
    }

    record WrappedTerm<S, T>(Rule.RuleAction<S, T> action, Term<S> child) implements Rule<S, T> {
        @Nullable
        @Override
        public T parse(ParseState<S> parseState) {
            Scope scope = parseState.scope();
            scope.pushFrame();

            try {
                return this.child.parse(parseState, scope, Control.UNBOUND) ? this.action.run(parseState) : null;
            } finally {
                scope.popFrame();
            }
        }
    }
}


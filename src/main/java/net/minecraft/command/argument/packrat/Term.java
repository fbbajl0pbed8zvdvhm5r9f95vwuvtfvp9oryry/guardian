package net.minecraft.command.argument.packrat;

import java.util.ArrayList;
import java.util.List;

public interface Term<S> {
    boolean matches(ParsingState<S> state, ParseResults results, Cut cut);

    static <S, T> Term<S> always(Symbol<T> symbol, T value) {
        return new Term.AlwaysTerm<>(symbol, value);
    }

    @SafeVarargs
    static <S> Term<S> sequence(Term<S>... terms) {
        return new Term.SequenceTerm<>(terms);
    }

    @SafeVarargs
    static <S> Term<S> anyOf(Term<S>... terms) {
        return new Term.AnyOfTerm<>(terms);
    }

    static <S> Term<S> optional(Term<S> term) {
        return new Term.OptionalTerm<>(term);
    }

    static <S, T> Term<S> method_68230(ParsingRuleEntry<S, T> parsingRuleEntry, Symbol<List<T>> symbol) {
        return method_68231(parsingRuleEntry, symbol, 0);
    }

    static <S, T> Term<S> method_68231(ParsingRuleEntry<S, T> parsingRuleEntry, Symbol<List<T>> symbol, int i) {
        return new Term.class_10844<>(parsingRuleEntry, symbol, i);
    }

    static <S, T> Term<S> method_68232(ParsingRuleEntry<S, T> parsingRuleEntry, Symbol<List<T>> symbol, Term<S> term) {
        return method_68233(parsingRuleEntry, symbol, term, 0);
    }

    static <S, T> Term<S> method_68233(ParsingRuleEntry<S, T> parsingRuleEntry, Symbol<List<T>> symbol, Term<S> term, int i) {
        return new Term.class_10845<>(parsingRuleEntry, symbol, term, i, true);
    }

    static <S, T> Term<S> method_68235(ParsingRuleEntry<S, T> parsingRuleEntry, Symbol<List<T>> symbol, Term<S> term) {
        return method_68236(parsingRuleEntry, symbol, term, 0);
    }

    static <S, T> Term<S> method_68236(ParsingRuleEntry<S, T> parsingRuleEntry, Symbol<List<T>> symbol, Term<S> term, int i) {
        return new Term.class_10845<>(parsingRuleEntry, symbol, term, i, false);
    }

    static <S> Term<S> method_68237(Term<S> term) {
        return new Term.class_10843<>(term, true);
    }

    static <S> Term<S> method_68238(Term<S> term) {
        return new Term.class_10843<>(term, false);
    }

    static <S> Term<S> cutting() {
        return new Term<S>() {
            @Override
            public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
                cut.cut();
                return true;
            }

            @Override
            public String toString() {
                return "↑";
            }
        };
    }

    static <S> Term<S> epsilon() {
        return new Term<S>() {
            @Override
            public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
                return true;
            }

            @Override
            public String toString() {
                return "ε";
            }
        };
    }

    static <S> Term<S> method_68234(final Object object) {
        return new Term<S>() {
            @Override
            public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
                state.getErrors().add(state.getCursor(), object);
                return false;
            }

            @Override
            public String toString() {
                return "fail";
            }
        };
    }

    record AlwaysTerm<S, T>(Symbol<T> name, T value) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            results.put(this.name, this.value);
            return true;
        }
    }

    record AnyOfTerm<S>(Term<S>[] elements) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            Cut cut2 = state.method_68190();

            try {
                int i = state.getCursor();
                results.method_68222();

                for (Term<S> term : this.elements) {
                    if (term.matches(state, results, cut2)) {
                        results.method_68225();
                        return true;
                    }

                    results.method_68224();
                    state.setCursor(i);
                    if (cut2.method_68199()) {
                        break;
                    }
                }

                results.method_68220();
                return false;
            } finally {
                state.method_68191();
            }
        }
    }

    record OptionalTerm<S>(Term<S> term) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            int i = state.getCursor();
            if (!this.term.matches(state, results, cut)) {
                state.setCursor(i);
            }

            return true;
        }
    }

    record SequenceTerm<S>(Term<S>[] elements) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            int i = state.getCursor();

            for (Term<S> term : this.elements) {
                if (!term.matches(state, results, cut)) {
                    state.setCursor(i);
                    return false;
                }
            }

            return true;
        }
    }

    record class_10843<S>(Term<S> term, boolean positive) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            int i = state.getCursor();
            boolean bl = this.term.matches(state.method_68192(), results, cut);
            state.setCursor(i);
            return this.positive == bl;
        }
    }

    record class_10844<S, T>(ParsingRuleEntry<S, T> element, Symbol<List<T>> listName, int minRepetitions) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            int i = state.getCursor();
            List<T> list = new ArrayList<>(this.minRepetitions);

            while (true) {
                int j = state.getCursor();
                T object = state.method_68188(this.element);
                if (object == null) {
                    state.setCursor(j);
                    if (list.size() < this.minRepetitions) {
                        state.setCursor(i);
                        return false;
                    } else {
                        results.put(this.listName, list);
                        return true;
                    }
                }

                list.add(object);
            }
        }
    }

    record class_10845<S, T>(ParsingRuleEntry<S, T> element, Symbol<List<T>> listName, Term<S> separator, int minRepetitions, boolean allowTrailingSeparator)
        implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            int i = state.getCursor();
            List<T> list = new ArrayList<>(this.minRepetitions);
            boolean bl = true;

            while (true) {
                int j = state.getCursor();
                if (!bl && !this.separator.matches(state, results, cut)) {
                    state.setCursor(j);
                    break;
                }

                int k = state.getCursor();
                T object = state.method_68188(this.element);
                if (object == null) {
                    if (bl) {
                        state.setCursor(k);
                    } else {
                        if (!this.allowTrailingSeparator) {
                            state.setCursor(i);
                            return false;
                        }

                        state.setCursor(k);
                    }
                    break;
                }

                list.add(object);
                bl = false;
            }

            if (list.size() < this.minRepetitions) {
                state.setCursor(i);
                return false;
            } else {
                results.put(this.listName, list);
                return true;
            }
        }
    }
}


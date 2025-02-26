package net.minecraft.command.argument.packrat;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.minecraft.class_10842;

public class ParsingRules<S> {
    private final Map<Symbol<?>, ParsingRules.class_10838<S, ?>> rules = new IdentityHashMap<>();

    public <T> class_10842<S, T> set(Symbol<T> symbol, ParsingRule<S, T> rule) {
        ParsingRules.class_10838<S, T> supplier = (ParsingRules.class_10838<S, T>)this.rules.computeIfAbsent(symbol, ParsingRules.class_10838::new);
        if (supplier.field_57524 != null) {
            throw new IllegalArgumentException("Trying to override rule: " + symbol);
        }

        supplier.field_57524 = rule;
        return supplier;
    }

    public <T> class_10842<S, T> method_68207(Symbol<T> symbol, Term<S> term, ParsingRule.RuleAction<S, T> ruleAction) {
        return this.set(symbol, ParsingRule.of(term, ruleAction));
    }

    public <T> class_10842<S, T> set(Symbol<T> symbol, Term<S> term, ParsingRule.StatelessAction<S, T> statelessAction) {
        return this.set(symbol, ParsingRule.of(term, statelessAction));
    }

    public void method_68205() {
        List<? extends Symbol<?>> list = this.rules.entrySet().stream().filter(entry -> entry.getValue() == null).map(Entry::getKey).toList();
        if (!list.isEmpty()) {
            throw new IllegalStateException("Unbound names: " + list);
        }
    }

    public <T> class_10842<S, T> get(Symbol<T> symbol) {
        return (class_10842<S, T>)Objects.requireNonNull(this.rules.get(symbol), () -> "No rule called " + symbol);
    }

    public <T> class_10842<S, T> method_68209(Symbol<T> symbol) {
        return this.method_68211(symbol);
    }

    private <T> ParsingRules.class_10838<S, T> method_68211(Symbol<T> symbol) {
        return (ParsingRules.class_10838<S, T>)this.rules.computeIfAbsent(symbol, ParsingRules.class_10838::new);
    }

    public <T> Term<S> method_68210(Symbol<T> symbol) {
        return new ParsingRules.class_10839<>(this.method_68211(symbol), symbol);
    }

    public <T> Term<S> method_68206(Symbol<T> symbol, Symbol<T> symbol2) {
        return new ParsingRules.class_10839<>(this.method_68211(symbol), symbol2);
    }

    static class class_10838<S, T> implements class_10842<S, T>, Supplier<String> {
        private final Symbol<T> field_57523;
        @Nullable
        ParsingRule<S, T> field_57524;

        private class_10838(Symbol<T> symbol) {
            this.field_57523 = symbol;
        }

        @Override
        public Symbol<T> method_68213() {
            return this.field_57523;
        }

        @Override
        public ParsingRule<S, T> method_68214() {
            return Objects.requireNonNull(this.field_57524, this);
        }

        public String get() {
            return "Unbound rule " + this.field_57523;
        }
    }

    record class_10839<S, T>(ParsingRules.class_10838<S, T> ruleToParse, Symbol<T> nameToStore) implements Term<S> {
        @Override
        public boolean matches(ParsingState<S> state, ParseResults results, Cut cut) {
            T object = state.method_68188(this.ruleToParse);
            if (object == null) {
                return false;
            }

            results.put(this.nameToStore, object);
            return true;
        }
    }
}


package net.minecraft.command.argument.packrat;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableList.Builder;
import com.mojang.brigadier.ImmutableStringReader;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.JavaOps;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.util.Identifier;
import net.minecraft.util.Unit;
import net.minecraft.util.Util;

public class PackratParsing {
    public static <T, C, P> ArgumentParser<List<T>> createParser(PackratParsing.Callbacks<T, C, P> callbacks) {
        Symbol<List<T>> symbol = Symbol.of("top");
        Symbol<Optional<T>> symbol2 = Symbol.of("type");
        Symbol<Unit> symbol3 = Symbol.of("any_type");
        Symbol<T> symbol4 = Symbol.of("element_type");
        Symbol<T> symbol5 = Symbol.of("tag_type");
        Symbol<List<T>> symbol6 = Symbol.of("conditions");
        Symbol<List<T>> symbol7 = Symbol.of("alternatives");
        Symbol<T> symbol8 = Symbol.of("term");
        Symbol<T> symbol9 = Symbol.of("negation");
        Symbol<T> symbol10 = Symbol.of("test");
        Symbol<C> symbol11 = Symbol.of("component_type");
        Symbol<P> symbol12 = Symbol.of("predicate_type");
        Symbol<Identifier> symbol13 = Symbol.of("id");
        Symbol<Dynamic<?>> symbol14 = Symbol.of("tag");
        ParsingRules<StringReader> parsingRules = new ParsingRules<>();
        ParsingRuleEntry<StringReader, Identifier> parsingRuleEntry = parsingRules.set(symbol13, AnyIdParsingRule.INSTANCE);
        ParsingRuleEntry<StringReader, List<T>> parsingRuleEntry2 = parsingRules.set(
            symbol,
            Term.anyOf(
                Term.sequence(
                    parsingRules.method_68210(symbol2),
                    Literals.character('['),
                    Term.cutting(),
                    Term.optional(parsingRules.method_68210(symbol6)),
                    Literals.character(']')
                ),
                parsingRules.method_68210(symbol2)
            ),
            results -> {
                Builder<T> builder = ImmutableList.builder();
                results.getOrThrow(symbol2).ifPresent(builder::add);
                List<T> list = results.get(symbol6);
                if (list != null) {
                    builder.addAll(list);
                }

                return builder.build();
            }
        );
        parsingRules.set(
            symbol2,
            Term.anyOf(
                parsingRules.method_68210(symbol4),
                Term.sequence(Literals.character('#'), Term.cutting(), parsingRules.method_68210(symbol5)),
                parsingRules.method_68210(symbol3)
            ),
            results -> Optional.ofNullable(results.getAny(symbol4, symbol5))
        );
        parsingRules.set(symbol3, Literals.character('*'), results -> Unit.INSTANCE);
        parsingRules.set(symbol4, new PackratParsing.ItemParsingRule<>(parsingRuleEntry, callbacks));
        parsingRules.set(symbol5, new PackratParsing.TagParsingRule<>(parsingRuleEntry, callbacks));
        parsingRules.set(
            symbol6,
            Term.sequence(parsingRules.method_68210(symbol7), Term.optional(Term.sequence(Literals.character(','), parsingRules.method_68210(symbol6)))),
            results -> {
                T object = callbacks.anyOf(results.getOrThrow(symbol7));
                return Optional.ofNullable(results.get(symbol6)).map(predicates -> Util.withPrepended(object, (List<T>)predicates)).orElse(List.of(object));
            }
        );
        parsingRules.set(
            symbol7,
            Term.sequence(parsingRules.method_68210(symbol8), Term.optional(Term.sequence(Literals.character('|'), parsingRules.method_68210(symbol7)))),
            results -> {
                T object = results.getOrThrow(symbol8);
                return Optional.ofNullable(results.get(symbol7)).map(predicates -> Util.withPrepended(object, (List<T>)predicates)).orElse(List.of(object));
            }
        );
        parsingRules.set(
            symbol8,
            Term.anyOf(parsingRules.method_68210(symbol10), Term.sequence(Literals.character('!'), parsingRules.method_68210(symbol9))),
            results -> results.getAnyOrThrow(symbol10, symbol9)
        );
        parsingRules.set(symbol9, parsingRules.method_68210(symbol10), results -> callbacks.negate(results.getOrThrow(symbol10)));
        parsingRules.set(
            symbol10,
            Term.anyOf(
                Term.sequence(parsingRules.method_68210(symbol11), Literals.character('='), Term.cutting(), parsingRules.method_68210(symbol14)),
                Term.sequence(parsingRules.method_68210(symbol12), Literals.character('~'), Term.cutting(), parsingRules.method_68210(symbol14)),
                parsingRules.method_68210(symbol11)
            ),
            state -> {
                ParseResults parseResults = state.getResults();
                P object = parseResults.get(symbol12);

                try {
                    if (object != null) {
                        Dynamic<?> dynamic = parseResults.getOrThrow(symbol14);
                        return callbacks.subPredicatePredicate(state.getReader(), object, dynamic);
                    } else {
                        C object2 = parseResults.getOrThrow(symbol11);
                        Dynamic<?> dynamic2 = parseResults.get(symbol14);
                        return dynamic2 != null
                            ? callbacks.componentMatchPredicate(state.getReader(), object2, dynamic2)
                            : callbacks.componentPresencePredicate(state.getReader(), object2);
                    }
                } catch (CommandSyntaxException commandSyntaxException) {
                    state.getErrors().add(state.getCursor(), commandSyntaxException);
                    return null;
                }
            }
        );
        parsingRules.set(symbol11, new PackratParsing.ComponentParsingRule<>(parsingRuleEntry, callbacks));
        parsingRules.set(symbol12, new PackratParsing.SubPredicateParsingRule<>(parsingRuleEntry, callbacks));
        parsingRules.set(symbol14, new NbtParsingRule<>(JavaOps.INSTANCE));
        return new ArgumentParser<>(parsingRules, parsingRuleEntry2);
    }

    public interface Callbacks<T, C, P> {
        T itemMatchPredicate(ImmutableStringReader reader, Identifier id) throws CommandSyntaxException;

        Stream<Identifier> streamItemIds();

        T tagMatchPredicate(ImmutableStringReader reader, Identifier id) throws CommandSyntaxException;

        Stream<Identifier> streamTags();

        C componentCheck(ImmutableStringReader reader, Identifier id) throws CommandSyntaxException;

        Stream<Identifier> streamComponentIds();

        T componentMatchPredicate(ImmutableStringReader reader, C check, Dynamic<?> dynamic) throws CommandSyntaxException;

        T componentPresencePredicate(ImmutableStringReader reader, C check);

        P subPredicateCheck(ImmutableStringReader reader, Identifier id) throws CommandSyntaxException;

        Stream<Identifier> streamSubPredicateIds();

        T subPredicatePredicate(ImmutableStringReader reader, P check, Dynamic<?> dynamic) throws CommandSyntaxException;

        T negate(T predicate);

        T anyOf(List<T> predicates);
    }

    static class ComponentParsingRule<T, C, P> extends IdentifiableParsingRule<PackratParsing.Callbacks<T, C, P>, C> {
        ComponentParsingRule(ParsingRuleEntry<StringReader, Identifier> parsingRuleEntry, PackratParsing.Callbacks<T, C, P> callbacks) {
            super(parsingRuleEntry, callbacks);
        }

        @Override
        protected C parse(ImmutableStringReader reader, Identifier id) throws Exception {
            return this.callbacks.componentCheck(reader, id);
        }

        @Override
        public Stream<Identifier> possibleIds() {
            return this.callbacks.streamComponentIds();
        }
    }

    static class ItemParsingRule<T, C, P> extends IdentifiableParsingRule<PackratParsing.Callbacks<T, C, P>, T> {
        ItemParsingRule(ParsingRuleEntry<StringReader, Identifier> parsingRuleEntry, PackratParsing.Callbacks<T, C, P> callbacks) {
            super(parsingRuleEntry, callbacks);
        }

        @Override
        protected T parse(ImmutableStringReader reader, Identifier id) throws Exception {
            return this.callbacks.itemMatchPredicate(reader, id);
        }

        @Override
        public Stream<Identifier> possibleIds() {
            return this.callbacks.streamItemIds();
        }
    }

    static class SubPredicateParsingRule<T, C, P> extends IdentifiableParsingRule<PackratParsing.Callbacks<T, C, P>, P> {
        SubPredicateParsingRule(ParsingRuleEntry<StringReader, Identifier> parsingRuleEntry, PackratParsing.Callbacks<T, C, P> callbacks) {
            super(parsingRuleEntry, callbacks);
        }

        @Override
        protected P parse(ImmutableStringReader reader, Identifier id) throws Exception {
            return this.callbacks.subPredicateCheck(reader, id);
        }

        @Override
        public Stream<Identifier> possibleIds() {
            return this.callbacks.streamSubPredicateIds();
        }
    }

    static class TagParsingRule<T, C, P> extends IdentifiableParsingRule<PackratParsing.Callbacks<T, C, P>, T> {
        TagParsingRule(ParsingRuleEntry<StringReader, Identifier> parsingRuleEntry, PackratParsing.Callbacks<T, C, P> callbacks) {
            super(parsingRuleEntry, callbacks);
        }

        @Override
        protected T parse(ImmutableStringReader reader, Identifier id) throws Exception {
            return this.callbacks.tagMatchPredicate(reader, id);
        }

        @Override
        public Stream<Identifier> possibleIds() {
            return this.callbacks.streamTags();
        }
    }
}


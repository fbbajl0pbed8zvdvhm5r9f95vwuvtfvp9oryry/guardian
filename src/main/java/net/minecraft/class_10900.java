package net.minecraft;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.common.primitives.UnsignedBytes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.chars.CharList;
import java.nio.ByteBuffer;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import javax.annotation.Nullable;
import net.minecraft.command.argument.packrat.ArgumentParser;
import net.minecraft.command.argument.packrat.Literals;
import net.minecraft.command.argument.packrat.ParseResults;
import net.minecraft.command.argument.packrat.ParsingRuleEntry;
import net.minecraft.command.argument.packrat.ParsingRules;
import net.minecraft.command.argument.packrat.ParsingState;
import net.minecraft.command.argument.packrat.Symbol;
import net.minecraft.command.argument.packrat.Term;
import net.minecraft.text.Text;

public class class_10900 {
    private static final DynamicCommandExceptionType field_57979 = new DynamicCommandExceptionType(
        object -> Text.stringifiedTranslatable("snbt.parser.number_parse_failure", object)
    );
    static final DynamicCommandExceptionType field_57980 = new DynamicCommandExceptionType(
        object -> Text.stringifiedTranslatable("snbt.parser.expected_hex_escape", object)
    );
    static final class_10837<CommandSyntaxException> field_57981 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_integer_type"))
    );
    private static final class_10837<CommandSyntaxException> field_57982 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_float_type"))
    );
    static final class_10837<CommandSyntaxException> field_57983 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_non_negative_number"))
    );
    private static final class_10837<CommandSyntaxException> field_57984 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.invalid_character_name"))
    );
    static final class_10837<CommandSyntaxException> field_57985 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.invalid_array_element_type"))
    );
    private static final class_10837<CommandSyntaxException> field_57986 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.invalid_unquoted_start"))
    );
    private static final class_10837<CommandSyntaxException> field_57987 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_unquoted_string"))
    );
    private static final class_10837<CommandSyntaxException> field_57988 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.invalid_string_contents"))
    );
    private static final class_10837<CommandSyntaxException> field_57989 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_binary_numeral"))
    );
    private static final class_10837<CommandSyntaxException> field_57990 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.undescore_not_allowed"))
    );
    private static final class_10837<CommandSyntaxException> field_57991 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_decimal_numeral"))
    );
    private static final class_10837<CommandSyntaxException> field_57992 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.expected_hex_numeral"))
    );
    private static final class_10837<CommandSyntaxException> field_57993 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.empty_key"))
    );
    private static final class_10837<CommandSyntaxException> field_57994 = class_10837.method_68203(
        new SimpleCommandExceptionType(Text.translatable("snbt.parser.leading_zero_not_allowed"))
    );
    private static final HexFormat field_57995 = HexFormat.of().withUpperCase();
    private static final class_10849 field_57996 = new class_10849(field_57989, field_57990) {
        @Override
        protected boolean method_68245(char c) {
            return switch (c) {
                case '0', '1', '_' -> true;
                default -> false;
            };
        }
    };
    private static final class_10849 field_57997 = new class_10849(field_57991, field_57990) {
        @Override
        protected boolean method_68245(char c) {
            return switch (c) {
                case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '_' -> true;
                default -> false;
            };
        }
    };
    private static final class_10849 field_57998 = new class_10849(field_57992, field_57990) {
        @Override
        protected boolean method_68245(char c) {
            return switch (c) {
                case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F', '_', 'a', 'b', 'c', 'd', 'e', 'f' -> true;
                default -> false;
            };
        }
    };
    private static final class_10848 field_57999 = new class_10848(1, field_57988) {
        @Override
        protected boolean method_68243(char c) {
            return switch (c) {
                case '"', '\'', '\\' -> false;
                default -> true;
            };
        }
    };
    private static final class_9413$class_10851 field_58000 = new class_9413$class_10851(CharList.of()) {
        @Override
        protected boolean method_68250(char c) {
            return class_10900.method_68631(c);
        }
    };
    private static final Pattern field_58001 = Pattern.compile("[-a-zA-Z0-9 ]+");

    static class_10837<CommandSyntaxException> method_68620(NumberFormatException numberFormatException) {
        return class_10837.method_68201(field_57979, numberFormatException.getMessage());
    }

    @Nullable
    public static String method_68607(char c) {
        return switch (c) {
            case '\b' -> "b";
            case '\t' -> "t";
            case '\n' -> "n";
            default -> c < ' ' ? "x" + field_57995.toHexDigits((byte)c) : null;
            case '\f' -> "f";
            case '\r' -> "r";
        };
    }

    private static boolean method_68627(char c) {
        return !method_68631(c);
    }

    static boolean method_68631(char c) {
        return switch (c) {
            case '+', '-', '.', '0', '1', '2', '3', '4', '5', '6', '7', '8', '9' -> true;
            default -> false;
        };
    }

    static boolean method_68622(String string) {
        return string.indexOf(95) != -1;
    }

    private static void method_68624(StringBuilder stringBuilder, String string) {
        method_68625(stringBuilder, string, method_68622(string));
    }

    static void method_68625(StringBuilder stringBuilder, String string, boolean bl) {
        if (bl) {
            for (char c : string.toCharArray()) {
                if (c != '_') {
                    stringBuilder.append(c);
                }
            }
        } else {
            stringBuilder.append(string);
        }
    }

    static short method_68623(String string, int i) {
        int j = Integer.parseInt(string, i);
        if (j >> 16 == 0) {
            return (short)j;
        } else {
            throw new NumberFormatException("out of range: " + j);
        }
    }

    @Nullable
    private static <T> T method_68619(
        DynamicOps<T> dynamicOps,
        class_10900.class_10905 enum_,
        @Nullable String string,
        @Nullable String string2,
        @Nullable class_10900.class_10906<String> record,
        @Nullable class_10900.class_10909 enum_2,
        ParsingState<?> parsingState
    ) {
        StringBuilder stringBuilder = new StringBuilder();
        enum_.method_68654(stringBuilder);
        if (string != null) {
            method_68624(stringBuilder, string);
        }

        if (string2 != null) {
            stringBuilder.append('.');
            method_68624(stringBuilder, string2);
        }

        if (record != null) {
            stringBuilder.append('e');
            record.sign().method_68654(stringBuilder);
            method_68624(stringBuilder, record.value);
        }

        try {
            String string3 = stringBuilder.toString();

            return (T)(switch (enum_2) {
                case null -> (Object)dynamicOps.createDouble(Double.parseDouble(string3));
                case FLOAT -> (Object)dynamicOps.createFloat(Float.parseFloat(string3));
                case DOUBLE -> (Object)dynamicOps.createDouble(Double.parseDouble(string3));
                default -> {
                    parsingState.getErrors().add(parsingState.getCursor(), field_57982);
                    yield null;
                }
            });
        } catch (NumberFormatException numberFormatException) {
            parsingState.getErrors().add(parsingState.getCursor(), method_68620(numberFormatException));
            return null;
        }
    }

    private static String method_68626(List<String> list) {
        return switch (list.size()) {
            case 0 -> "";
            case 1 -> (String)list.getFirst();
            default -> String.join("", list);
        };
    }

    public static <T> ArgumentParser<T> method_68618(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createBoolean(true);
        T object2 = dynamicOps.createBoolean(false);
        T object3 = dynamicOps.emptyMap();
        T object4 = dynamicOps.emptyList();
        ParsingRules<StringReader> parsingRules = new ParsingRules<>();
        Symbol<class_10900.class_10905> symbol = Symbol.of("sign");
        parsingRules.set(
            symbol,
            Term.anyOf(
                Term.sequence(Literals.character('+'), Term.always(symbol, class_10900.class_10905.PLUS)),
                Term.sequence(Literals.character('-'), Term.always(symbol, class_10900.class_10905.MINUS))
            ),
            parseResults -> parseResults.getOrThrow(symbol)
        );
        Symbol<class_10900.class_10904> symbol2 = Symbol.of("integer_suffix");
        parsingRules.set(
            symbol2,
            Term.anyOf(
                Term.sequence(
                    Literals.method_68248('u', 'U'),
                    Term.anyOf(
                        Term.sequence(
                            Literals.method_68248('b', 'B'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.UNSIGNED, class_10900.class_10909.BYTE))
                        ),
                        Term.sequence(
                            Literals.method_68248('s', 'S'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.UNSIGNED, class_10900.class_10909.SHORT))
                        ),
                        Term.sequence(
                            Literals.method_68248('i', 'I'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.UNSIGNED, class_10900.class_10909.INT))
                        ),
                        Term.sequence(
                            Literals.method_68248('l', 'L'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.UNSIGNED, class_10900.class_10909.LONG))
                        )
                    )
                ),
                Term.sequence(
                    Literals.method_68248('s', 'S'),
                    Term.anyOf(
                        Term.sequence(
                            Literals.method_68248('b', 'B'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.SIGNED, class_10900.class_10909.BYTE))
                        ),
                        Term.sequence(
                            Literals.method_68248('s', 'S'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.SIGNED, class_10900.class_10909.SHORT))
                        ),
                        Term.sequence(
                            Literals.method_68248('i', 'I'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.SIGNED, class_10900.class_10909.INT))
                        ),
                        Term.sequence(
                            Literals.method_68248('l', 'L'),
                            Term.always(symbol2, new class_10900.class_10904(class_10900.class_10907.SIGNED, class_10900.class_10909.LONG))
                        )
                    )
                ),
                Term.sequence(Literals.method_68248('b', 'B'), Term.always(symbol2, new class_10900.class_10904(null, class_10900.class_10909.BYTE))),
                Term.sequence(Literals.method_68248('s', 'S'), Term.always(symbol2, new class_10900.class_10904(null, class_10900.class_10909.SHORT))),
                Term.sequence(Literals.method_68248('i', 'I'), Term.always(symbol2, new class_10900.class_10904(null, class_10900.class_10909.INT))),
                Term.sequence(Literals.method_68248('l', 'L'), Term.always(symbol2, new class_10900.class_10904(null, class_10900.class_10909.LONG)))
            ),
            parseResults -> parseResults.getOrThrow(symbol2)
        );
        Symbol<String> symbol3 = Symbol.of("binary_numeral");
        parsingRules.set(symbol3, field_57996);
        Symbol<String> symbol4 = Symbol.of("decimal_numeral");
        parsingRules.set(symbol4, field_57997);
        Symbol<String> symbol5 = Symbol.of("hex_numeral");
        parsingRules.set(symbol5, field_57998);
        Symbol<class_10900.class_10903> symbol6 = Symbol.of("integer_literal");
        ParsingRuleEntry<StringReader, class_10900.class_10903> parsingRuleEntry = parsingRules.set(
            symbol6,
            Term.sequence(
                Term.optional(parsingRules.method_68210(symbol)),
                Term.anyOf(
                    Term.sequence(
                        Literals.character('0'),
                        Term.cutting(),
                        Term.anyOf(
                            Term.sequence(Literals.method_68248('x', 'X'), Term.cutting(), parsingRules.method_68210(symbol5)),
                            Term.sequence(Literals.method_68248('b', 'B'), parsingRules.method_68210(symbol3)),
                            Term.sequence(parsingRules.method_68210(symbol4), Term.cutting(), Term.method_68234(field_57994)),
                            Term.always(symbol4, "0")
                        )
                    ),
                    parsingRules.method_68210(symbol4)
                ),
                Term.optional(parsingRules.method_68210(symbol2))
            ),
            parseResults -> {
                class_10900.class_10904 record = parseResults.getOrDefault(symbol2, class_10900.class_10904.field_58013);
                class_10900.class_10905 enum_ = parseResults.getOrDefault(symbol, class_10900.class_10905.PLUS);
                String string = parseResults.get(symbol4);
                if (string != null) {
                    return new class_10900.class_10903(enum_, class_10900.class_10902.DECIMAL, string, record);
                }

                String string2 = parseResults.get(symbol5);
                if (string2 != null) {
                    return new class_10900.class_10903(enum_, class_10900.class_10902.HEX, string2, record);
                }

                String string3 = parseResults.getOrThrow(symbol3);
                return new class_10900.class_10903(enum_, class_10900.class_10902.BINARY, string3, record);
            }
        );
        Symbol<class_10900.class_10909> symbol7 = Symbol.of("float_type_suffix");
        parsingRules.set(
            symbol7,
            Term.anyOf(
                Term.sequence(Literals.method_68248('f', 'F'), Term.always(symbol7, class_10900.class_10909.FLOAT)),
                Term.sequence(Literals.method_68248('d', 'D'), Term.always(symbol7, class_10900.class_10909.DOUBLE))
            ),
            parseResults -> parseResults.getOrThrow(symbol7)
        );
        Symbol<class_10900.class_10906<String>> symbol8 = Symbol.of("float_exponent_part");
        parsingRules.set(
            symbol8,
            Term.sequence(Literals.method_68248('e', 'E'), Term.optional(parsingRules.method_68210(symbol)), parsingRules.method_68210(symbol4)),
            parseResults -> new class_10900.class_10906<>(parseResults.getOrDefault(symbol, class_10900.class_10905.PLUS), parseResults.getOrThrow(symbol4))
        );
        Symbol<String> symbol9 = Symbol.of("float_whole_part");
        Symbol<String> symbol10 = Symbol.of("float_fraction_part");
        Symbol<T> symbol11 = Symbol.of("float_literal");
        parsingRules.set(
            symbol11,
            Term.sequence(
                Term.optional(parsingRules.method_68210(symbol)),
                Term.anyOf(
                    Term.sequence(
                        parsingRules.method_68206(symbol4, symbol9),
                        Literals.character('.'),
                        Term.cutting(),
                        Term.optional(parsingRules.method_68206(symbol4, symbol10)),
                        Term.optional(parsingRules.method_68210(symbol8)),
                        Term.optional(parsingRules.method_68210(symbol7))
                    ),
                    Term.sequence(
                        Literals.character('.'),
                        Term.cutting(),
                        parsingRules.method_68206(symbol4, symbol10),
                        Term.optional(parsingRules.method_68210(symbol8)),
                        Term.optional(parsingRules.method_68210(symbol7))
                    ),
                    Term.sequence(
                        parsingRules.method_68206(symbol4, symbol9),
                        parsingRules.method_68210(symbol8),
                        Term.cutting(),
                        Term.optional(parsingRules.method_68210(symbol7))
                    ),
                    Term.sequence(
                        parsingRules.method_68206(symbol4, symbol9), Term.optional(parsingRules.method_68210(symbol8)), parsingRules.method_68210(symbol7)
                    )
                )
            ),
            parsingState -> {
                ParseResults parseResults = parsingState.getResults();
                class_10900.class_10905 enum_ = parseResults.getOrDefault(symbol, class_10900.class_10905.PLUS);
                String string = parseResults.get(symbol9);
                String string2 = parseResults.get(symbol10);
                class_10900.class_10906<String> record = parseResults.get(symbol8);
                class_10900.class_10909 enum_2 = parseResults.get(symbol7);
                return method_68619(dynamicOps, enum_, string, string2, record, enum_2, parsingState);
            }
        );
        Symbol<String> symbol12 = Symbol.of("string_hex_2");
        parsingRules.set(symbol12, new class_10900.class_10908(2));
        Symbol<String> symbol13 = Symbol.of("string_hex_4");
        parsingRules.set(symbol13, new class_10900.class_10908(4));
        Symbol<String> symbol14 = Symbol.of("string_hex_8");
        parsingRules.set(symbol14, new class_10900.class_10908(8));
        Symbol<String> symbol15 = Symbol.of("string_unicode_name");
        parsingRules.set(symbol15, new class_10847(field_58001, field_57984));
        Symbol<String> symbol16 = Symbol.of("string_escape_sequence");
        parsingRules.set(
            symbol16,
            Term.anyOf(
                Term.sequence(Literals.character('b'), Term.always(symbol16, "\b")),
                Term.sequence(Literals.character('s'), Term.always(symbol16, " ")),
                Term.sequence(Literals.character('t'), Term.always(symbol16, "\t")),
                Term.sequence(Literals.character('n'), Term.always(symbol16, "\n")),
                Term.sequence(Literals.character('f'), Term.always(symbol16, "\f")),
                Term.sequence(Literals.character('r'), Term.always(symbol16, "\r")),
                Term.sequence(Literals.character('\\'), Term.always(symbol16, "\\")),
                Term.sequence(Literals.character('\''), Term.always(symbol16, "'")),
                Term.sequence(Literals.character('"'), Term.always(symbol16, "\"")),
                Term.sequence(Literals.character('x'), parsingRules.method_68210(symbol12)),
                Term.sequence(Literals.character('u'), parsingRules.method_68210(symbol13)),
                Term.sequence(Literals.character('U'), parsingRules.method_68210(symbol14)),
                Term.sequence(Literals.character('N'), Literals.character('{'), parsingRules.method_68210(symbol15), Literals.character('}'))
            ),
            parsingState -> {
                ParseResults parseResults = parsingState.getResults();
                String string = parseResults.getAny(symbol16);
                if (string != null) {
                    return string;
                }

                String string2 = parseResults.getAny(symbol12, symbol13, symbol14);
                if (string2 != null) {
                    return Character.toString(HexFormat.fromHexDigits(string2));
                }

                String string3 = parseResults.getOrThrow(symbol15);

                int i;
                try {
                    i = Character.codePointOf(string3);
                } catch (IllegalArgumentException illegalArgumentException) {
                    parsingState.getErrors().add(parsingState.getCursor(), field_57984);
                    return null;
                }

                return Character.toString(i);
            }
        );
        Symbol<String> symbol17 = Symbol.of("string_plain_contents");
        parsingRules.set(symbol17, field_57999);
        Symbol<List<String>> symbol18 = Symbol.of("string_chunks");
        Symbol<String> symbol19 = Symbol.of("string_contents");
        Symbol<String> symbol20 = Symbol.of("single_quoted_string_chunk");
        ParsingRuleEntry<StringReader, String> parsingRuleEntry2 = parsingRules.set(
            symbol20,
            Term.anyOf(
                parsingRules.method_68206(symbol17, symbol19),
                Term.sequence(Literals.character('\\'), parsingRules.method_68206(symbol16, symbol19)),
                Term.sequence(Literals.character('"'), Term.always(symbol19, "\""))
            ),
            parseResults -> parseResults.getOrThrow(symbol19)
        );
        Symbol<String> symbol21 = Symbol.of("single_quoted_string_contents");
        parsingRules.set(symbol21, Term.method_68230(parsingRuleEntry2, symbol18), parseResults -> method_68626(parseResults.getOrThrow(symbol18)));
        Symbol<String> symbol22 = Symbol.of("double_quoted_string_chunk");
        ParsingRuleEntry<StringReader, String> parsingRuleEntry3 = parsingRules.set(
            symbol22,
            Term.anyOf(
                parsingRules.method_68206(symbol17, symbol19),
                Term.sequence(Literals.character('\\'), parsingRules.method_68206(symbol16, symbol19)),
                Term.sequence(Literals.character('\''), Term.always(symbol19, "'"))
            ),
            parseResults -> parseResults.getOrThrow(symbol19)
        );
        Symbol<String> symbol23 = Symbol.of("double_quoted_string_contents");
        parsingRules.set(symbol23, Term.method_68230(parsingRuleEntry3, symbol18), parseResults -> method_68626(parseResults.getOrThrow(symbol18)));
        Symbol<String> symbol24 = Symbol.of("quoted_string_literal");
        parsingRules.set(
            symbol24,
            Term.anyOf(
                Term.sequence(Literals.character('"'), Term.cutting(), Term.optional(parsingRules.method_68206(symbol23, symbol19)), Literals.character('"')),
                Term.sequence(Literals.character('\''), Term.optional(parsingRules.method_68206(symbol21, symbol19)), Literals.character('\''))
            ),
            parseResults -> parseResults.getOrThrow(symbol19)
        );
        Symbol<String> symbol25 = Symbol.of("unquoted_string");
        parsingRules.set(symbol25, new class_10852(1, field_57987));
        Symbol<T> symbol26 = Symbol.of("unquoted_string_or_builtin");
        parsingRules.set(symbol26, parsingRules.method_68210(symbol25), parsingState -> {
            ParseResults parseResults = parsingState.getResults();
            String string = parseResults.getOrThrow(symbol25);
            if (!string.isEmpty() && !method_68627(string.charAt(0))) {
                parsingState.getErrors().add(parsingState.getCursor(), field_57986);
                return null;
            } else if (string.equalsIgnoreCase("true")) {
                return object;
            } else {
                return string.equalsIgnoreCase("false") ? object2 : dynamicOps.createString(string);
            }
        });
        Symbol<T> symbol27 = Symbol.of("literal");
        Symbol<String> symbol28 = Symbol.of("map_key");
        parsingRules.set(
            symbol28,
            Term.anyOf(parsingRules.method_68210(symbol24), parsingRules.method_68210(symbol25)),
            parseResults -> parseResults.getAnyOrThrow(symbol24, symbol25)
        );
        Symbol<Entry<String, T>> symbol29 = Symbol.of("map_entry");
        ParsingRuleEntry<StringReader, Entry<String, T>> parsingRuleEntry4 = parsingRules.set(
            symbol29, Term.sequence(parsingRules.method_68210(symbol28), Literals.character(':'), parsingRules.method_68210(symbol27)), parsingState -> {
                ParseResults parseResults = parsingState.getResults();
                String string = parseResults.getOrThrow(symbol28);
                if (string.isEmpty()) {
                    parsingState.getErrors().add(parsingState.getCursor(), field_57993);
                    return null;
                } else {
                    T objectx = parseResults.getOrThrow(symbol27);
                    return Map.entry(string, objectx);
                }
            }
        );
        Symbol<List<Entry<String, T>>> symbol30 = Symbol.of("map_entries");
        parsingRules.set(symbol30, Term.method_68232(parsingRuleEntry4, symbol30, Literals.character(',')), parseResults -> parseResults.getOrThrow(symbol30));
        Symbol<T> symbol31 = Symbol.of("map_literal");
        parsingRules.set(symbol31, Term.sequence(Literals.character('{'), parsingRules.method_68210(symbol30), Literals.character('}')), parseResults -> {
            List<Entry<String, T>> list = parseResults.getOrThrow(symbol30);
            if (list.isEmpty()) {
                return object3;
            }

            Builder<T, T> builder = ImmutableMap.builderWithExpectedSize(list.size());

            for (Entry<String, T> entry : list) {
                builder.put(dynamicOps.createString(entry.getKey()), entry.getValue());
            }

            return dynamicOps.createMap(builder.buildKeepingLast());
        });
        Symbol<List<T>> symbol32 = Symbol.of("list_entries");
        parsingRules.set(
            symbol32,
            Term.method_68232(parsingRules.getOrCreate(symbol27), symbol32, Literals.character(',')),
            parseResults -> parseResults.getOrThrow(symbol32)
        );
        Symbol<class_10900.class_10901> symbol33 = Symbol.of("array_prefix");
        parsingRules.set(
            symbol33,
            Term.anyOf(
                Term.sequence(Literals.character('B'), Term.always(symbol33, class_10900.class_10901.BYTE)),
                Term.sequence(Literals.character('L'), Term.always(symbol33, class_10900.class_10901.LONG)),
                Term.sequence(Literals.character('I'), Term.always(symbol33, class_10900.class_10901.INT))
            ),
            parseResults -> parseResults.getOrThrow(symbol33)
        );
        Symbol<List<class_10900.class_10903>> symbol34 = Symbol.of("int_array_entries");
        parsingRules.set(symbol34, Term.method_68232(parsingRuleEntry, symbol34, Literals.character(',')), parseResults -> parseResults.getOrThrow(symbol34));
        Symbol<T> symbol35 = Symbol.of("list_literal");
        parsingRules.set(
            symbol35,
            Term.sequence(
                Literals.character('['),
                Term.anyOf(
                    Term.sequence(parsingRules.method_68210(symbol33), Literals.character(';'), parsingRules.method_68210(symbol34)),
                    parsingRules.method_68210(symbol32)
                ),
                Literals.character(']')
            ),
            parsingState -> {
                ParseResults parseResults = parsingState.getResults();
                class_10900.class_10901 enum_ = parseResults.get(symbol33);
                if (enum_ != null) {
                    List<class_10900.class_10903> list = parseResults.getOrThrow(symbol34);
                    return list.isEmpty() ? enum_.method_68643(dynamicOps) : enum_.method_68644(dynamicOps, list, parsingState);
                } else {
                    List<T> list2 = parseResults.getOrThrow(symbol32);
                    return list2.isEmpty() ? object4 : dynamicOps.createList(list2.stream());
                }
            }
        );
        ParsingRuleEntry<StringReader, T> parsingRuleEntry5 = parsingRules.set(
            symbol27,
            Term.anyOf(
                Term.sequence(Term.method_68237(field_58000), Term.anyOf(parsingRules.method_68206(symbol11, symbol27), parsingRules.method_68210(symbol6))),
                Term.sequence(Term.method_68237(Literals.method_68248('"', '\'')), Term.cutting(), parsingRules.method_68210(symbol24)),
                Term.sequence(Term.method_68237(Literals.character('{')), Term.cutting(), parsingRules.method_68206(symbol31, symbol27)),
                Term.sequence(Term.method_68237(Literals.character('[')), Term.cutting(), parsingRules.method_68206(symbol35, symbol27)),
                parsingRules.method_68206(symbol26, symbol27)
            ),
            parsingState -> {
                ParseResults parseResults = parsingState.getResults();
                String string = parseResults.get(symbol24);
                if (string != null) {
                    return dynamicOps.createString(string);
                }

                class_10900.class_10903 record = parseResults.get(symbol6);
                return record != null ? record.method_68649(dynamicOps, parsingState) : parseResults.getOrThrow(symbol27);
            }
        );
        return new ArgumentParser<>(parsingRules, parsingRuleEntry5);
    }

    enum class_10901 {
        BYTE(class_10900.class_10909.BYTE) {
            private static final ByteBuffer field_58008 = ByteBuffer.wrap(new byte[0]);

            @Override
            public <T> T method_68643(DynamicOps<T> dynamicOps) {
                return dynamicOps.createByteList(field_58008);
            }

            @Nullable
            @Override
            public <T> T method_68644(DynamicOps<T> dynamicOps, List<class_10900.class_10903> list, ParsingState<?> parsingState) {
                ByteList byteList = new ByteArrayList();

                for (class_10900.class_10903 record : list) {
                    Number number = this.method_68645(record, parsingState);
                    if (number == null) {
                        return null;
                    }

                    byteList.add(number.byteValue());
                }

                return dynamicOps.createByteList(ByteBuffer.wrap(byteList.toByteArray()));
            }
        },
        INT(class_10900.class_10909.INT, class_10900.class_10909.BYTE, class_10900.class_10909.SHORT) {
            @Override
            public <T> T method_68643(DynamicOps<T> dynamicOps) {
                return dynamicOps.createIntList(IntStream.empty());
            }

            @Nullable
            @Override
            public <T> T method_68644(DynamicOps<T> dynamicOps, List<class_10900.class_10903> list, ParsingState<?> parsingState) {
                java.util.stream.IntStream.Builder builder = IntStream.builder();

                for (class_10900.class_10903 record : list) {
                    Number number = this.method_68645(record, parsingState);
                    if (number == null) {
                        return null;
                    }

                    builder.add(number.intValue());
                }

                return dynamicOps.createIntList(builder.build());
            }
        },
        LONG(class_10900.class_10909.LONG, class_10900.class_10909.BYTE, class_10900.class_10909.SHORT, class_10900.class_10909.INT) {
            @Override
            public <T> T method_68643(DynamicOps<T> dynamicOps) {
                return dynamicOps.createLongList(LongStream.empty());
            }

            @Nullable
            @Override
            public <T> T method_68644(DynamicOps<T> dynamicOps, List<class_10900.class_10903> list, ParsingState<?> parsingState) {
                java.util.stream.LongStream.Builder builder = LongStream.builder();

                for (class_10900.class_10903 record : list) {
                    Number number = this.method_68645(record, parsingState);
                    if (number == null) {
                        return null;
                    }

                    builder.add(number.longValue());
                }

                return dynamicOps.createLongList(builder.build());
            }
        };

        private final class_10900.class_10909 field_58005;
        private final Set<class_10900.class_10909> field_58006;

        class_10901(final class_10900.class_10909 enum_, final class_10900.class_10909... enums) {
            this.field_58006 = Set.of(enums);
            this.field_58005 = enum_;
        }

        public boolean method_68647(class_10900.class_10909 enum_) {
            return enum_ == this.field_58005 || this.field_58006.contains(enum_);
        }

        public abstract <T> T method_68643(DynamicOps<T> dynamicOps);

        @Nullable
        public abstract <T> T method_68644(DynamicOps<T> dynamicOps, List<class_10900.class_10903> list, ParsingState<?> parsingState);

        @Nullable
        protected Number method_68645(class_10900.class_10903 record, ParsingState<?> parsingState) {
            class_10900.class_10909 enum_ = this.method_68646(record.suffix);
            if (enum_ == null) {
                parsingState.getErrors().add(parsingState.getCursor(), class_10900.field_57985);
                return null;
            } else {
                return (Number)record.method_68650(JavaOps.INSTANCE, enum_, parsingState);
            }
        }

        @Nullable
        private class_10900.class_10909 method_68646(class_10900.class_10904 record) {
            class_10900.class_10909 enum_ = record.type();
            if (enum_ == null) {
                return this.field_58005;
            } else {
                return !this.method_68647(enum_) ? null : enum_;
            }
        }
    }

    enum class_10902 {
        BINARY,
        DECIMAL,
        HEX;
    }

    record class_10903(class_10900.class_10905 sign, class_10900.class_10902 base, String digits, class_10900.class_10904 suffix) {
        private class_10900.class_10907 method_68652() {
            if (this.suffix.signed != null) {
                return this.suffix.signed;
            }

            return switch (this.base) {
                case BINARY, HEX -> class_10900.class_10907.UNSIGNED;
                case DECIMAL -> class_10900.class_10907.SIGNED;
            };
        }

        private String method_68651(class_10900.class_10905 enum_) {
            boolean bl = class_10900.method_68622(this.digits);
            if (enum_ != class_10900.class_10905.MINUS && !bl) {
                return this.digits;
            }

            StringBuilder stringBuilder = new StringBuilder();
            enum_.method_68654(stringBuilder);
            class_10900.method_68625(stringBuilder, this.digits, bl);
            return stringBuilder.toString();
        }

        @Nullable
        public <T> T method_68649(DynamicOps<T> dynamicOps, ParsingState<?> parsingState) {
            return this.method_68650(dynamicOps, Objects.requireNonNullElse(this.suffix.type, class_10900.class_10909.INT), parsingState);
        }

        @Nullable
        public <T> T method_68650(DynamicOps<T> dynamicOps, class_10900.class_10909 enum_, ParsingState<?> parsingState) {
            boolean bl = this.method_68652() == class_10900.class_10907.SIGNED;
            if (!bl && this.sign == class_10900.class_10905.MINUS) {
                parsingState.getErrors().add(parsingState.getCursor(), class_10900.field_57983);
                return null;
            }

            String string = this.method_68651(this.sign);

            int i = switch (this.base) {
                case BINARY -> 2;
                case DECIMAL -> 10;
                case HEX -> 16;
            };

            try {
                if (bl) {
                    return (T)(switch (enum_) {
                        case BYTE -> (Object)dynamicOps.createByte(Byte.parseByte(string, i));
                        case SHORT -> (Object)dynamicOps.createShort(Short.parseShort(string, i));
                        case INT -> (Object)dynamicOps.createInt(Integer.parseInt(string, i));
                        case LONG -> (Object)dynamicOps.createLong(Long.parseLong(string, i));
                        default -> {
                            parsingState.getErrors().add(parsingState.getCursor(), class_10900.field_57981);
                            yield null;
                        }
                    });
                } else {
                    return (T)(switch (enum_) {
                        case BYTE -> (Object)dynamicOps.createByte(UnsignedBytes.parseUnsignedByte(string, i));
                        case SHORT -> (Object)dynamicOps.createShort(class_10900.method_68623(string, i));
                        case INT -> (Object)dynamicOps.createInt(Integer.parseUnsignedInt(string, i));
                        case LONG -> (Object)dynamicOps.createLong(Long.parseUnsignedLong(string, i));
                        default -> {
                            parsingState.getErrors().add(parsingState.getCursor(), class_10900.field_57981);
                            yield null;
                        }
                    });
                }
            } catch (NumberFormatException numberFormatException) {
                parsingState.getErrors().add(parsingState.getCursor(), class_10900.method_68620(numberFormatException));
                return null;
            }
        }
    }

    record class_10904(@Nullable class_10900.class_10907 signed, @Nullable class_10900.class_10909 type) {
        public static final class_10900.class_10904 field_58013 = new class_10900.class_10904(null, null);
    }

    enum class_10905 {
        PLUS,
        MINUS;

        public void method_68654(StringBuilder stringBuilder) {
            if (this == MINUS) {
                stringBuilder.append("-");
            }
        }
    }

    record class_10906<T>(class_10900.class_10905 sign, T value) {
    }

    enum class_10907 {
        SIGNED,
        UNSIGNED;
    }

    static class class_10908 extends class_10848 {
        public class_10908(int i) {
            super(i, class_10837.method_68201(class_10900.field_57980, String.valueOf(i)));
        }

        @Override
        protected boolean method_68243(char c) {
            return switch (c) {
                case '0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'B', 'C', 'D', 'E', 'F', 'a', 'b', 'c', 'd', 'e', 'f' -> true;
                default -> false;
            };
        }
    }

    enum class_10909 {
        FLOAT,
        DOUBLE,
        BYTE,
        SHORT,
        INT,
        LONG;
    }
}


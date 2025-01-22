package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import it.unimi.dsi.fastutil.bytes.ByteArrayList;
import it.unimi.dsi.fastutil.bytes.ByteList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;
import java.util.stream.Stream.Builder;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;

public class TagParser<T> {
    public static final SimpleCommandExceptionType ERROR_TRAILING_DATA = new SimpleCommandExceptionType(Component.translatable("argument.nbt.trailing"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_KEY = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.key"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_VALUE = new SimpleCommandExceptionType(Component.translatable("argument.nbt.expected.value"));
    public static final SimpleCommandExceptionType ERROR_EXPECTED_COMPOUND = new SimpleCommandExceptionType(
        Component.translatable("argument.nbt.expected.compound")
    );
    public static final Dynamic2CommandExceptionType ERROR_INSERT_MIXED_ARRAY = new Dynamic2CommandExceptionType(
        (object, object2) -> Component.translatableEscape("argument.nbt.array.mixed", object, object2)
    );
    public static final DynamicCommandExceptionType ERROR_INVALID_ARRAY = new DynamicCommandExceptionType(
        object -> Component.translatableEscape("argument.nbt.array.invalid", object)
    );
    public static final char ELEMENT_SEPARATOR = ',';
    public static final char NAME_VALUE_SEPARATOR = ':';
    private static final char LIST_OPEN = '[';
    private static final char LIST_CLOSE = ']';
    private static final char STRUCT_CLOSE = '}';
    private static final char STRUCT_OPEN = '{';
    private static final Pattern DOUBLE_PATTERN_NOSUFFIX = Pattern.compile("[-+]?(?:[0-9]+[.]|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?", 2);
    private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
    private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?f", 2);
    private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)b", 2);
    private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)l", 2);
    private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)s", 2);
    private static final Pattern INT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)");
    public static final Codec<CompoundTag> FLATTENED_CODEC = Codec.STRING
        .comapFlatMap(
            string -> {
                try {
                    Tag tag = parseFully(NbtOps.INSTANCE, string);
                    return tag instanceof CompoundTag compoundTag
                        ? DataResult.success(compoundTag, Lifecycle.stable())
                        : DataResult.error(() -> "Expected compound tag, got " + tag);
                } catch (CommandSyntaxException commandSyntaxException) {
                    return DataResult.error(commandSyntaxException::getMessage);
                }
            },
            CompoundTag::toString
        );
    public static final Codec<CompoundTag> LENIENT_CODEC = Codec.withAlternative(FLATTENED_CODEC, CompoundTag.CODEC);
    private final DynamicOps<T> ops;
    private final StringReader reader;

    private static CompoundTag castToCompoundOrThrow(StringReader stringReader, Tag tag) throws CommandSyntaxException {
        if (tag instanceof CompoundTag compoundTag) {
            return compoundTag;
        } else {
            throw ERROR_EXPECTED_COMPOUND.createWithContext(stringReader);
        }
    }

    public static CompoundTag parseCompoundFully(String string) throws CommandSyntaxException {
        StringReader stringReader = new StringReader(string);
        return castToCompoundOrThrow(stringReader, parseFully(NbtOps.INSTANCE, stringReader));
    }

    public static <T> T parseFully(DynamicOps<T> dynamicOps, String string) throws CommandSyntaxException {
        return parseFully(dynamicOps, new StringReader(string));
    }

    public static <T> T parseFully(DynamicOps<T> dynamicOps, StringReader stringReader) throws CommandSyntaxException {
        T object = new TagParser<>(dynamicOps, stringReader).readValue();
        stringReader.skipWhitespace();
        if (stringReader.canRead()) {
            throw ERROR_TRAILING_DATA.createWithContext(stringReader);
        } else {
            return object;
        }
    }

    public static <T> T parseAsArgument(DynamicOps<T> dynamicOps, StringReader stringReader) throws CommandSyntaxException {
        return new TagParser<>(dynamicOps, stringReader).readValue();
    }

    public static CompoundTag parseCompoundAsArgument(StringReader stringReader) throws CommandSyntaxException {
        Tag tag = parseAsArgument(NbtOps.INSTANCE, stringReader);
        return castToCompoundOrThrow(stringReader, tag);
    }

    private TagParser(DynamicOps<T> dynamicOps, StringReader stringReader) {
        this.ops = dynamicOps;
        this.reader = stringReader;
    }

    @VisibleForTesting
    public static String readKey(StringReader stringReader) throws CommandSyntaxException {
        stringReader.skipWhitespace();
        if (!stringReader.canRead()) {
            throw ERROR_EXPECTED_KEY.createWithContext(stringReader);
        } else {
            return stringReader.readString();
        }
    }

    private T readScalar() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        int i = this.reader.getCursor();
        if (StringReader.isQuotedStringStart(this.reader.peek())) {
            return this.ops.createString(this.reader.readQuotedString());
        } else {
            String string = this.reader.readUnquotedString();
            if (string.isEmpty()) {
                this.reader.setCursor(i);
                throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
            } else {
                return this.parseSingleWordValue(string);
            }
        }
    }

    @Nullable
    private static Number parseNumber(String string) {
        try {
            char c = Character.toLowerCase(string.charAt(string.length() - 1));
            switch (c) {
                case 'b':
                    if (BYTE_PATTERN.matcher(string).matches()) {
                        return Byte.parseByte(string.substring(0, string.length() - 1));
                    }
                    break;
                case 'd':
                    if (DOUBLE_PATTERN.matcher(string).matches()) {
                        return Double.parseDouble(string.substring(0, string.length() - 1));
                    }
                    break;
                case 'f':
                    if (FLOAT_PATTERN.matcher(string).matches()) {
                        return Float.parseFloat(string.substring(0, string.length() - 1));
                    }
                    break;
                case 'l':
                    if (LONG_PATTERN.matcher(string).matches()) {
                        return Long.parseLong(string.substring(0, string.length() - 1));
                    }
                    break;
                case 's':
                    if (SHORT_PATTERN.matcher(string).matches()) {
                        return Short.parseShort(string.substring(0, string.length() - 1));
                    }
            }

            if (INT_PATTERN.matcher(string).matches()) {
                return Integer.parseInt(string);
            }

            if (DOUBLE_PATTERN_NOSUFFIX.matcher(string).matches()) {
                return Double.parseDouble(string);
            }
        } catch (NumberFormatException var2) {
        }

        return null;
    }

    private T parseSingleWordValue(String string) {
        if ("true".equalsIgnoreCase(string)) {
            return this.ops.createBoolean(true);
        }

        if ("false".equalsIgnoreCase(string)) {
            return this.ops.createBoolean(false);
        }

        Number number = parseNumber(string);
        if (number != null) {
            return (T)(switch (number) {
                case Float float_ -> (Object)this.ops.createFloat(float_);
                case Double double_ -> (Object)this.ops.createDouble(double_);
                case Byte byte_ -> (Object)this.ops.createByte(byte_);
                case Short short_ -> (Object)this.ops.createShort(short_);
                case Integer integer -> (Object)this.ops.createInt(integer);
                case Long long_ -> (Object)this.ops.createLong(long_);
                default -> throw new UnsupportedOperationException();
            });
        } else {
            return this.ops.createString(string);
        }
    }

    @Nullable
    private Number readNumber() {
        String string = this.reader.readUnquotedString();
        return string.isEmpty() ? null : parseNumber(string);
    }

    private T readValue() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
        } else {
            char c = this.reader.peek();
            if (c == '{') {
                return this.readStruct();
            } else {
                return c == '[' ? this.readList() : this.readScalar();
            }
        }
    }

    private T readList() throws CommandSyntaxException {
        return this.reader.canRead(3) && !StringReader.isQuotedStringStart(this.reader.peek(1)) && this.reader.peek(2) == ';'
            ? this.readArrayTag()
            : this.readListTag();
    }

    private T readStruct() throws CommandSyntaxException {
        this.expect('{');
        Map<String, T> map = new HashMap<>();
        this.reader.skipWhitespace();

        while (this.reader.canRead() && this.reader.peek() != '}') {
            int i = this.reader.getCursor();
            String string = readKey(this.reader);
            if (string.isEmpty()) {
                this.reader.setCursor(i);
                throw ERROR_EXPECTED_KEY.createWithContext(this.reader);
            }

            this.expect(':');
            map.put(string, this.readValue());
            if (!this.hasElementSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw ERROR_EXPECTED_KEY.createWithContext(this.reader);
            }
        }

        this.expect('}');
        return this.ops.createMap(map.entrySet().stream().map(entry -> Pair.of(this.ops.createString(entry.getKey()), entry.getValue())));
    }

    private T readListTag() throws CommandSyntaxException {
        this.expect('[');
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
        }

        Builder<T> builder = Stream.builder();

        while (this.reader.peek() != ']') {
            builder.add(this.readValue());
            if (!this.hasElementSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return this.ops.createList(builder.build());
    }

    private T readArrayTag() throws CommandSyntaxException {
        this.expect('[');
        int i = this.reader.getCursor();
        char c = this.reader.read();
        this.reader.read();
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
        }

        if (c == 'B') {
            return this.ops.createByteList(this.readByteArray());
        }

        if (c == 'L') {
            return this.ops.createLongList(this.readLongArray());
        }

        if (c == 'I') {
            return this.ops.createIntList(this.readIntArray());
        }

        this.reader.setCursor(i);
        throw ERROR_INVALID_ARRAY.createWithContext(this.reader, String.valueOf(c));
    }

    private ByteBuffer readByteArray() throws CommandSyntaxException {
        ByteList byteList = new ByteArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            Number number = this.readNumber();
            if (!(number instanceof Byte byte_)) {
                this.reader.setCursor(i);
                throw ERROR_INSERT_MIXED_ARRAY.createWithContext(this.reader, number, "byte array");
            }

            byteList.add(byte_);
            if (!this.hasElementSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return ByteBuffer.wrap(byteList.toByteArray());
    }

    private IntStream readIntArray() throws CommandSyntaxException {
        IntList intList = new IntArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            Number number = this.readNumber();
            if (!(number instanceof Integer integer)) {
                this.reader.setCursor(i);
                throw ERROR_INSERT_MIXED_ARRAY.createWithContext(this.reader, number, "int array");
            }

            intList.add(integer);
            if (!this.hasElementSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return intList.intStream();
    }

    private LongStream readLongArray() throws CommandSyntaxException {
        LongList longList = new LongArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            Number number = this.readNumber();
            if (!(number instanceof Long long_)) {
                this.reader.setCursor(i);
                throw ERROR_INSERT_MIXED_ARRAY.createWithContext(this.reader, number, "long array");
            }

            longList.add(long_);
            if (!this.hasElementSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw ERROR_EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return longList.longStream();
    }

    private boolean hasElementSeparator() {
        this.reader.skipWhitespace();
        if (this.reader.canRead() && this.reader.peek() == ',') {
            this.reader.skip();
            this.reader.skipWhitespace();
            return true;
        } else {
            return false;
        }
    }

    private void expect(char c) throws CommandSyntaxException {
        this.reader.skipWhitespace();
        this.reader.expect(c);
    }
}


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
import net.minecraft.text.Text;

/**
 * A class for reading a stringified NBT.
 * 
 * @apiNote Methods in this class throw {@code CommandSyntaxException} to indicate
 * syntax errors within the NBT representation.
 */
public class StringNbtReader<T> {
    public static final SimpleCommandExceptionType TRAILING = new SimpleCommandExceptionType(Text.translatable("argument.nbt.trailing"));
    public static final SimpleCommandExceptionType EXPECTED_KEY = new SimpleCommandExceptionType(Text.translatable("argument.nbt.expected.key"));
    public static final SimpleCommandExceptionType EXPECTED_VALUE = new SimpleCommandExceptionType(Text.translatable("argument.nbt.expected.value"));
    public static final SimpleCommandExceptionType EXPECTED_COMPOUND = new SimpleCommandExceptionType(Text.translatable("argument.nbt.expected.compound"));
    public static final Dynamic2CommandExceptionType ARRAY_MIXED = new Dynamic2CommandExceptionType(
        (value, arrayType) -> Text.stringifiedTranslatable("argument.nbt.array.mixed", value, arrayType)
    );
    public static final DynamicCommandExceptionType ARRAY_INVALID = new DynamicCommandExceptionType(
        type -> Text.stringifiedTranslatable("argument.nbt.array.invalid", type)
    );
    public static final char COMMA = ',';
    public static final char COLON = ':';
    private static final char SQUARE_OPEN_BRACKET = '[';
    private static final char SQUARE_CLOSE_BRACKET = ']';
    private static final char RIGHT_CURLY_BRACKET = '}';
    private static final char LEFT_CURLY_BRACKET = '{';
    private static final Pattern DOUBLE_PATTERN_IMPLICIT = Pattern.compile("[-+]?(?:[0-9]+[.]|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?", 2);
    private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
    private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?f", 2);
    private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)b", 2);
    private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)l", 2);
    private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)s", 2);
    private static final Pattern INT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)");
    public static final Codec<NbtCompound> STRINGIFIED_CODEC = Codec.STRING
        .comapFlatMap(
            snbt -> {
                try {
                    NbtElement nbtElement = read(NbtOps.INSTANCE, snbt);
                    return nbtElement instanceof NbtCompound nbtCompound
                        ? DataResult.success(nbtCompound, Lifecycle.stable())
                        : DataResult.error(() -> "Expected compound tag, got " + nbtElement);
                } catch (CommandSyntaxException commandSyntaxException) {
                    return DataResult.error(commandSyntaxException::getMessage);
                }
            },
            NbtCompound::toString
        );
    public static final Codec<NbtCompound> NBT_COMPOUND_CODEC = Codec.withAlternative(STRINGIFIED_CODEC, NbtCompound.CODEC);
    private final DynamicOps<T> ops;
    private final StringReader reader;

    private static NbtCompound expectCompound(StringReader reader, NbtElement nbtElement) throws CommandSyntaxException {
        if (nbtElement instanceof NbtCompound nbtCompound) {
            return nbtCompound;
        } else {
            throw EXPECTED_COMPOUND.createWithContext(reader);
        }
    }

    public static NbtCompound readCompound(String snbt) throws CommandSyntaxException {
        StringReader stringReader = new StringReader(snbt);
        return expectCompound(stringReader, read(NbtOps.INSTANCE, stringReader));
    }

    public static <T> T read(DynamicOps<T> ops, String snbt) throws CommandSyntaxException {
        return read(ops, new StringReader(snbt));
    }

    public static <T> T read(DynamicOps<T> ops, StringReader reader) throws CommandSyntaxException {
        T object = new StringNbtReader<>(ops, reader).parseElement();
        reader.skipWhitespace();
        if (reader.canRead()) {
            throw TRAILING.createWithContext(reader);
        } else {
            return object;
        }
    }

    public static <T> T readAsArgument(DynamicOps<T> ops, StringReader reader) throws CommandSyntaxException {
        return new StringNbtReader<>(ops, reader).parseElement();
    }

    public static NbtCompound readCompoundAsArgument(StringReader reader) throws CommandSyntaxException {
        NbtElement nbtElement = readAsArgument(NbtOps.INSTANCE, reader);
        return expectCompound(reader, nbtElement);
    }

    private StringNbtReader(DynamicOps<T> ops, StringReader reader) {
        this.ops = ops;
        this.reader = reader;
    }

    @VisibleForTesting
    public static String readString(StringReader reader) throws CommandSyntaxException {
        reader.skipWhitespace();
        if (!reader.canRead()) {
            throw EXPECTED_KEY.createWithContext(reader);
        } else {
            return reader.readString();
        }
    }

    private T parsePrimitive() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        int i = this.reader.getCursor();
        if (StringReader.isQuotedStringStart(this.reader.peek())) {
            return this.ops.createString(this.reader.readQuotedString());
        } else {
            String string = this.reader.readUnquotedString();
            if (string.isEmpty()) {
                this.reader.setCursor(i);
                throw EXPECTED_VALUE.createWithContext(this.reader);
            } else {
                return this.parseUnquoted(string);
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

            if (DOUBLE_PATTERN_IMPLICIT.matcher(string).matches()) {
                return Double.parseDouble(string);
            }
        } catch (NumberFormatException var2) {
        }

        return null;
    }

    private T parseUnquoted(String string) {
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

    /**
     * {@return the parsed NBT element}
     * 
     * @throws CommandSyntaxException if the reader detects a syntax error
     */
    private T parseElement() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw EXPECTED_VALUE.createWithContext(this.reader);
        } else {
            char c = this.reader.peek();
            if (c == '{') {
                return this.parseCompound();
            } else {
                return c == '[' ? this.parseArray() : this.parsePrimitive();
            }
        }
    }

    private T parseArray() throws CommandSyntaxException {
        return this.reader.canRead(3) && !StringReader.isQuotedStringStart(this.reader.peek(1)) && this.reader.peek(2) == ';'
            ? this.parseElementPrimitiveArray()
            : this.parseList();
    }

    /**
     * {@return the parsed NBT compound}
     * 
     * @throws CommandSyntaxException if the reader detects a syntax error
     */
    private T parseCompound() throws CommandSyntaxException {
        this.expect('{');
        Map<String, T> map = new HashMap<>();
        this.reader.skipWhitespace();

        while (this.reader.canRead() && this.reader.peek() != '}') {
            int i = this.reader.getCursor();
            String string = readString(this.reader);
            if (string.isEmpty()) {
                this.reader.setCursor(i);
                throw EXPECTED_KEY.createWithContext(this.reader);
            }

            this.expect(':');
            map.put(string, this.parseElement());
            if (!this.readComma()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw EXPECTED_KEY.createWithContext(this.reader);
            }
        }

        this.expect('}');
        return this.ops.createMap(map.entrySet().stream().map(entry -> Pair.of(this.ops.createString(entry.getKey()), entry.getValue())));
    }

    private T parseList() throws CommandSyntaxException {
        this.expect('[');
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw EXPECTED_VALUE.createWithContext(this.reader);
        }

        Builder<T> builder = Stream.builder();

        while (this.reader.peek() != ']') {
            builder.add(this.parseElement());
            if (!this.readComma()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return this.ops.createList(builder.build());
    }

    private T parseElementPrimitiveArray() throws CommandSyntaxException {
        this.expect('[');
        int i = this.reader.getCursor();
        char c = this.reader.read();
        this.reader.read();
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw EXPECTED_VALUE.createWithContext(this.reader);
        }

        if (c == 'B') {
            return this.ops.createByteList(this.parseByteArray());
        }

        if (c == 'L') {
            return this.ops.createLongList(this.parseLongArray());
        }

        if (c == 'I') {
            return this.ops.createIntList(this.parseIntArray());
        }

        this.reader.setCursor(i);
        throw ARRAY_INVALID.createWithContext(this.reader, String.valueOf(c));
    }

    private ByteBuffer parseByteArray() throws CommandSyntaxException {
        ByteList byteList = new ByteArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            Number number = this.readNumber();
            if (!(number instanceof Byte byte_)) {
                this.reader.setCursor(i);
                throw ARRAY_MIXED.createWithContext(this.reader, number, "byte array");
            }

            byteList.add(byte_);
            if (!this.readComma()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return ByteBuffer.wrap(byteList.toByteArray());
    }

    private IntStream parseIntArray() throws CommandSyntaxException {
        IntList intList = new IntArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            Number number = this.readNumber();
            if (!(number instanceof Integer integer)) {
                this.reader.setCursor(i);
                throw ARRAY_MIXED.createWithContext(this.reader, number, "int array");
            }

            intList.add(integer);
            if (!this.readComma()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return intList.intStream();
    }

    private LongStream parseLongArray() throws CommandSyntaxException {
        LongList longList = new LongArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            Number number = this.readNumber();
            if (!(number instanceof Long long_)) {
                this.reader.setCursor(i);
                throw ARRAY_MIXED.createWithContext(this.reader, number, "long array");
            }

            longList.add(long_);
            if (!this.readComma()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw EXPECTED_VALUE.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return longList.longStream();
    }

    private boolean readComma() {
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


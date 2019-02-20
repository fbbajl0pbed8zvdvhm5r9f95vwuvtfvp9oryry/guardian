package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.text.TranslatableText;

public class SnbtParser {
    public static final SimpleCommandExceptionType TRAILING_DATA_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.nbt.trailing"));
    public static final SimpleCommandExceptionType KEY_EXPECTED_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("argument.nbt.expected.key"));
    public static final SimpleCommandExceptionType VALUE_EXPECTED_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("argument.nbt.expected.value")
    );
    public static final Dynamic2CommandExceptionType MIXED_LIST_TYPE_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("argument.nbt.list.mixed", object, object2)
    );
    public static final Dynamic2CommandExceptionType MIXED_ARRAY_TYPE_EXCEPTION = new Dynamic2CommandExceptionType(
        (object, object2) -> new TranslatableText("argument.nbt.array.mixed", object, object2)
    );
    public static final DynamicCommandExceptionType INVALID_ARRAY_EXCEPTION = new DynamicCommandExceptionType(
        object -> new TranslatableText("argument.nbt.array.invalid", object)
    );
    private static final Pattern DOUBLE_PATTERN_NO_SUFFIX = Pattern.compile("[-+]?(?:[0-9]+[.]|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?", 2);
    private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
    private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?f", 2);
    private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)b", 2);
    private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)l", 2);
    private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)s", 2);
    private static final Pattern PRIMITIVE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)");
    private final StringReader reader;

    public static NbtCompound parse(String string) throws CommandSyntaxException {
        return new SnbtParser(new StringReader(string)).parse();
    }

    @VisibleForTesting
    NbtCompound parse() throws CommandSyntaxException {
        NbtCompound nbtCompound = this.readCompound();
        this.reader.skipWhitespace();
        if (this.reader.canRead()) {
            throw TRAILING_DATA_EXCEPTION.createWithContext(this.reader);
        } else {
            return nbtCompound;
        }
    }

    public SnbtParser(StringReader stringReader) {
        this.reader = stringReader;
    }

    protected String readKey() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw KEY_EXPECTED_EXCEPTION.createWithContext(this.reader);
        } else {
            return this.reader.readString();
        }
    }

    protected NbtElement readElement() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        int i = this.reader.getCursor();
        if (StringReader.isQuotedStringStart(this.reader.peek())) {
            return new NbtString(this.reader.readQuotedString());
        } else {
            String string = this.reader.readUnquotedString();
            if (string.isEmpty()) {
                this.reader.setCursor(i);
                throw VALUE_EXPECTED_EXCEPTION.createWithContext(this.reader);
            } else {
                return this.parseElement(string);
            }
        }
    }

    private NbtElement parseElement(String string) {
        try {
            if (FLOAT_PATTERN.matcher(string).matches()) {
                return new NbtFloat(Float.parseFloat(string.substring(0, string.length() - 1)));
            }

            if (BYTE_PATTERN.matcher(string).matches()) {
                return new NbtByte(Byte.parseByte(string.substring(0, string.length() - 1)));
            }

            if (LONG_PATTERN.matcher(string).matches()) {
                return new NbtLong(Long.parseLong(string.substring(0, string.length() - 1)));
            }

            if (SHORT_PATTERN.matcher(string).matches()) {
                return new NbtShort(Short.parseShort(string.substring(0, string.length() - 1)));
            }

            if (PRIMITIVE_PATTERN.matcher(string).matches()) {
                return new NbtInt(Integer.parseInt(string));
            }

            if (DOUBLE_PATTERN.matcher(string).matches()) {
                return new NbtDouble(Double.parseDouble(string.substring(0, string.length() - 1)));
            }

            if (DOUBLE_PATTERN_NO_SUFFIX.matcher(string).matches()) {
                return new NbtDouble(Double.parseDouble(string));
            }

            if ("true".equalsIgnoreCase(string)) {
                return new NbtByte((byte)1);
            }

            if ("false".equalsIgnoreCase(string)) {
                return new NbtByte((byte)0);
            }
        } catch (NumberFormatException var3) {
        }

        return new NbtString(string);
    }

    public NbtElement readValue() throws CommandSyntaxException {
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw VALUE_EXPECTED_EXCEPTION.createWithContext(this.reader);
        } else {
            char c = this.reader.peek();
            if (c == '{') {
                return this.readCompound();
            } else {
                return c == '[' ? this.readListOrArray() : this.readElement();
            }
        }
    }

    protected NbtElement readListOrArray() throws CommandSyntaxException {
        return this.reader.canRead(3) && !StringReader.isQuotedStringStart(this.reader.peek(1)) && this.reader.peek(2) == ';'
            ? this.readArray()
            : this.readList();
    }

    public NbtCompound readCompound() throws CommandSyntaxException {
        this.expect('{');
        NbtCompound nbtCompound = new NbtCompound();
        this.reader.skipWhitespace();

        while (this.reader.canRead() && this.reader.peek() != '}') {
            int i = this.reader.getCursor();
            String string = this.readKey();
            if (string.isEmpty()) {
                this.reader.setCursor(i);
                throw KEY_EXPECTED_EXCEPTION.createWithContext(this.reader);
            }

            this.expect(':');
            nbtCompound.put(string, this.readValue());
            if (!this.hasSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw KEY_EXPECTED_EXCEPTION.createWithContext(this.reader);
            }
        }

        this.expect('}');
        return nbtCompound;
    }

    private NbtElement readList() throws CommandSyntaxException {
        this.expect('[');
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw VALUE_EXPECTED_EXCEPTION.createWithContext(this.reader);
        }

        NbtList nbtList = new NbtList();
        int i = -1;

        while (this.reader.peek() != ']') {
            int j = this.reader.getCursor();
            NbtElement nbtElement = this.readValue();
            int k = nbtElement.getType();
            if (i < 0) {
                i = k;
            } else if (k != i) {
                this.reader.setCursor(j);
                throw MIXED_LIST_TYPE_EXCEPTION.createWithContext(this.reader, NbtElement.getName(k), NbtElement.getName(i));
            }

            nbtList.add(nbtElement);
            if (!this.hasSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw VALUE_EXPECTED_EXCEPTION.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return nbtList;
    }

    private NbtElement readArray() throws CommandSyntaxException {
        this.expect('[');
        int i = this.reader.getCursor();
        char c = this.reader.read();
        this.reader.read();
        this.reader.skipWhitespace();
        if (!this.reader.canRead()) {
            throw VALUE_EXPECTED_EXCEPTION.createWithContext(this.reader);
        }

        if (c == 'B') {
            return new NbtByteArray(this.readArray((byte)7, (byte)1));
        }

        if (c == 'L') {
            return new NbtLongArray(this.readArray((byte)12, (byte)4));
        }

        if (c == 'I') {
            return new NbtIntArray(this.readArray((byte)11, (byte)3));
        }

        this.reader.setCursor(i);
        throw INVALID_ARRAY_EXCEPTION.createWithContext(this.reader, String.valueOf(c));
    }

    private <T extends Number> List<T> readArray(byte b, byte c) throws CommandSyntaxException {
        List<T> list = Lists.newArrayList();

        while (this.reader.peek() != ']') {
            int i = this.reader.getCursor();
            NbtElement nbtElement = this.readValue();
            int j = nbtElement.getType();
            if (j != c) {
                this.reader.setCursor(i);
                throw MIXED_ARRAY_TYPE_EXCEPTION.createWithContext(this.reader, NbtElement.getName(j), NbtElement.getName(b));
            }

            if (c == 1) {
                list.add((T)((NbtNumber)nbtElement).getByte());
            } else if (c == 4) {
                list.add((T)((NbtNumber)nbtElement).getLong());
            } else {
                list.add((T)((NbtNumber)nbtElement).getInt());
            }

            if (!this.hasSeparator()) {
                break;
            }

            if (!this.reader.canRead()) {
                throw VALUE_EXPECTED_EXCEPTION.createWithContext(this.reader);
            }
        }

        this.expect(']');
        return list;
    }

    private boolean hasSeparator() {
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


package net.minecraft.nbt;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.regex.Pattern;

public class SnbtParser {
    private static final Pattern DOUBLE_PATTERN_NO_SUFFIX = Pattern.compile("[-+]?(?:[0-9]+[.]|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?", 2);
    private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?d", 2);
    private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?(?:[0-9]+[.]?|[0-9]*[.][0-9]+)(?:e[-+]?[0-9]+)?f", 2);
    private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)b", 2);
    private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)l", 2);
    private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)s", 2);
    private static final Pattern PRIMITIVE_PATTERN = Pattern.compile("[-+]?(?:0|[1-9][0-9]*)");
    private final String rawNbt;
    private int position;

    public static NbtCompound parse(String string) throws NbtException {
        return new SnbtParser(string).parse();
    }

    @VisibleForTesting
    NbtCompound parse() throws NbtException {
        NbtCompound nbtCompound = this.readCompound();
        this.skipWhitespace();
        if (this.canRead()) {
            this.position++;
            throw this.nbtException("Trailing data found");
        } else {
            return nbtCompound;
        }
    }

    @VisibleForTesting
    SnbtParser(String string) {
        this.rawNbt = string;
    }

    protected String readKey() throws NbtException {
        this.skipWhitespace();
        if (!this.canRead()) {
            throw this.nbtException("Expected key");
        } else {
            return this.peek() == '"' ? this.readQuotedString() : this.readString();
        }
    }

    private NbtException nbtException(String string) {
        return new NbtException(string, this.rawNbt, this.position);
    }

    protected NbtElement readElement() throws NbtException {
        this.skipWhitespace();
        if (this.peek() == '"') {
            return new NbtString(this.readQuotedString());
        } else {
            String string = this.readString();
            if (string.isEmpty()) {
                throw this.nbtException("Expected value");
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

    private String readQuotedString() throws NbtException {
        int i = ++this.position;
        StringBuilder stringBuilder = null;
        boolean bl = false;

        while (this.canRead()) {
            char c = this.read();
            if (bl) {
                if (c != '\\' && c != '"') {
                    throw this.nbtException("Invalid escape of '" + c + "'");
                }

                bl = false;
            } else {
                if (c == '\\') {
                    bl = true;
                    if (stringBuilder == null) {
                        stringBuilder = new StringBuilder(this.rawNbt.substring(i, this.position - 1));
                    }
                    continue;
                }

                if (c == '"') {
                    return stringBuilder == null ? this.rawNbt.substring(i, this.position - 1) : stringBuilder.toString();
                }
            }

            if (stringBuilder != null) {
                stringBuilder.append(c);
            }
        }

        throw this.nbtException("Missing termination quote");
    }

    private String readString() {
        int i = this.position;

        while (this.canRead() && this.isValidChar(this.peek())) {
            this.position++;
        }

        return this.rawNbt.substring(i, this.position);
    }

    protected NbtElement readValue() throws NbtException {
        this.skipWhitespace();
        if (!this.canRead()) {
            throw this.nbtException("Expected value");
        } else {
            char c = this.peek();
            if (c == '{') {
                return this.readCompound();
            } else {
                return c == '[' ? this.readListOrArray() : this.readElement();
            }
        }
    }

    protected NbtElement readListOrArray() throws NbtException {
        return this.canRead(2) && this.read(1) != '"' && this.read(2) == ';' ? this.readArray() : this.readList();
    }

    protected NbtCompound readCompound() throws NbtException {
        this.expect('{');
        NbtCompound nbtCompound = new NbtCompound();
        this.skipWhitespace();

        while (this.canRead() && this.peek() != '}') {
            String string = this.readKey();
            if (string.isEmpty()) {
                throw this.nbtException("Expected non-empty key");
            }

            this.expect(':');
            nbtCompound.put(string, this.readValue());
            if (!this.hasSeparator()) {
                break;
            }

            if (!this.canRead()) {
                throw this.nbtException("Expected key");
            }
        }

        this.expect('}');
        return nbtCompound;
    }

    private NbtElement readList() throws NbtException {
        this.expect('[');
        this.skipWhitespace();
        if (!this.canRead()) {
            throw this.nbtException("Expected value");
        }

        NbtList nbtList = new NbtList();
        int i = -1;

        while (this.peek() != ']') {
            NbtElement nbtElement = this.readValue();
            int j = nbtElement.getType();
            if (i < 0) {
                i = j;
            } else if (j != i) {
                throw this.nbtException("Unable to insert " + NbtElement.getName(j) + " into ListTag of type " + NbtElement.getName(i));
            }

            nbtList.addElement(nbtElement);
            if (!this.hasSeparator()) {
                break;
            }

            if (!this.canRead()) {
                throw this.nbtException("Expected value");
            }
        }

        this.expect(']');
        return nbtList;
    }

    private NbtElement readArray() throws NbtException {
        this.expect('[');
        char c = this.read();
        this.read();
        this.skipWhitespace();
        if (!this.canRead()) {
            throw this.nbtException("Expected value");
        } else if (c == 'B') {
            return new NbtByteArray(this.readArray((byte)7, (byte)1));
        } else if (c == 'L') {
            return new NbtLongArray(this.readArray((byte)12, (byte)4));
        } else if (c == 'I') {
            return new NbtIntArray(this.readArray((byte)11, (byte)3));
        } else {
            throw this.nbtException("Invalid array type '" + c + "' found");
        }
    }

    private <T extends Number> List<T> readArray(byte b, byte c) throws NbtException {
        List<T> list = Lists.newArrayList();

        while (this.peek() != ']') {
            NbtElement nbtElement = this.readValue();
            int i = nbtElement.getType();
            if (i != c) {
                throw this.nbtException("Unable to insert " + NbtElement.getName(i) + " into " + NbtElement.getName(b));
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

            if (!this.canRead()) {
                throw this.nbtException("Expected value");
            }
        }

        this.expect(']');
        return list;
    }

    private void skipWhitespace() {
        while (this.canRead() && Character.isWhitespace(this.peek())) {
            this.position++;
        }
    }

    private boolean hasSeparator() {
        this.skipWhitespace();
        if (this.canRead() && this.peek() == ',') {
            this.position++;
            this.skipWhitespace();
            return true;
        } else {
            return false;
        }
    }

    private void expect(char c) throws NbtException {
        this.skipWhitespace();
        boolean bl = this.canRead();
        if (bl && this.peek() == c) {
            this.position++;
        } else {
            throw new NbtException("Expected '" + c + "' but got '" + (bl ? this.peek() : "<EOF>") + "'", this.rawNbt, this.position + 1);
        }
    }

    protected boolean isValidChar(char c) {
        return c >= '0' && c <= '9' || c >= 'A' && c <= 'Z' || c >= 'a' && c <= 'z' || c == '_' || c == '-' || c == '.' || c == '+';
    }

    private boolean canRead(int i) {
        return this.position + i < this.rawNbt.length();
    }

    boolean canRead() {
        return this.canRead(0);
    }

    private char read(int i) {
        return this.rawNbt.charAt(this.position + i);
    }

    private char peek() {
        return this.read(0);
    }

    private char read() {
        return this.rawNbt.charAt(this.position++);
    }
}


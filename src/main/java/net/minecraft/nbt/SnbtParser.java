package net.minecraft.nbt;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Stack;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SnbtParser {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern PRIMITIVE_PATTERN = Pattern.compile("\\[[-+\\d|,\\s]+\\]");

    public static NbtCompound parse(String string) throws NbtException {
        string = string.trim();
        if (!string.startsWith("{")) {
            throw new NbtException("Invalid tag encountered, expected '{' as first char.");
        } else if (getTopElementCount(string) != 1) {
            throw new NbtException("Encountered multiple top tags, only one expected");
        } else {
            return (NbtCompound)parseNbtEntry("tag", string).getValue();
        }
    }

    static int getTopElementCount(String string) throws NbtException {
        int i = 0;
        boolean bl = false;
        Stack<Character> stack = new Stack<>();

        for (int j = 0; j < string.length(); j++) {
            char c = string.charAt(j);
            if (c == '"') {
                if (isEscaped(string, j)) {
                    if (!bl) {
                        throw new NbtException("Illegal use of \\\": " + string);
                    }
                } else {
                    bl = !bl;
                }
            } else if (!bl) {
                if (c != '{' && c != '[') {
                    if (c == '}' && (stack.isEmpty() || stack.pop() != '{')) {
                        throw new NbtException("Unbalanced curly brackets {}: " + string);
                    }

                    if (c == ']' && (stack.isEmpty() || stack.pop() != '[')) {
                        throw new NbtException("Unbalanced square brackets []: " + string);
                    }
                } else {
                    if (stack.isEmpty()) {
                        i++;
                    }

                    stack.push(c);
                }
            }
        }

        if (bl) {
            throw new NbtException("Unbalanced quotation: " + string);
        }

        if (!stack.isEmpty()) {
            throw new NbtException("Unbalanced brackets: " + string);
        }

        if (i == 0 && !string.isEmpty()) {
            i = 1;
        }

        return i;
    }

    static SnbtParser.Entry parseNbtEntry(String... strings) throws NbtException {
        return parseNbtEntry(strings[0], strings[1]);
    }

    static SnbtParser.Entry parseNbtEntry(String string, String string2) throws NbtException {
        string2 = string2.trim();
        if (string2.startsWith("{")) {
            string2 = string2.substring(1, string2.length() - 1);
            SnbtParser.CompoundEntry compoundEntry = new SnbtParser.CompoundEntry(string);

            while (string2.length() > 0) {
                String string3 = getNextEntry(string2, true);
                if (string3.length() > 0) {
                    boolean bl = false;
                    compoundEntry.entries.add(parseNbtEntry(string3, false));
                }

                if (string2.length() < string3.length() + 1) {
                    break;
                }

                char c = string2.charAt(string3.length());
                if (c != ',' && c != '{' && c != '}' && c != '[' && c != ']') {
                    throw new NbtException("Unexpected token '" + c + "' at: " + string2.substring(string3.length()));
                }

                string2 = string2.substring(string3.length() + 1);
            }

            return compoundEntry;
        } else if (string2.startsWith("[") && !PRIMITIVE_PATTERN.matcher(string2).matches()) {
            string2 = string2.substring(1, string2.length() - 1);
            SnbtParser.ListEntry listEntry = new SnbtParser.ListEntry(string);

            while (string2.length() > 0) {
                String string4 = getNextEntry(string2, false);
                if (string4.length() > 0) {
                    boolean bl2 = true;
                    listEntry.entries.add(parseNbtEntry(string4, true));
                }

                if (string2.length() < string4.length() + 1) {
                    break;
                }

                char d = string2.charAt(string4.length());
                if (d != ',' && d != '{' && d != '}' && d != '[' && d != ']') {
                    throw new NbtException("Unexpected token '" + d + "' at: " + string2.substring(string4.length()));
                }

                string2 = string2.substring(string4.length() + 1);
            }

            return listEntry;
        } else {
            return new SnbtParser.PrimitiveEntry(string, string2);
        }
    }

    private static SnbtParser.Entry parseNbtEntry(String string, boolean bl) throws NbtException {
        String string2 = getKey(string, bl);
        String string3 = getValue(string, bl);
        return parseNbtEntry(string2, string3);
    }

    private static String getNextEntry(String string, boolean bl) throws NbtException {
        int i = findSeparator(string, ':');
        int j = findSeparator(string, ',');
        if (bl) {
            if (i == -1) {
                throw new NbtException("Unable to locate name/value separator for string: " + string);
            }

            if (j != -1 && j < i) {
                throw new NbtException("Name error at: " + string);
            }
        } else if (i == -1 || i > j) {
            i = -1;
        }

        return getNextEntry(string, i);
    }

    private static String getNextEntry(String string, int i) throws NbtException {
        Stack<Character> stack = new Stack<>();
        int j = i + 1;
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        int k = 0;

        while (j < string.length()) {
            char c = string.charAt(j);
            if (c == '"') {
                if (isEscaped(string, j)) {
                    if (!bl) {
                        throw new NbtException("Illegal use of \\\": " + string);
                    }
                } else {
                    bl = !bl;
                    if (bl && !bl3) {
                        bl2 = true;
                    }

                    if (!bl) {
                        k = j;
                    }
                }
            } else if (!bl) {
                if (c != '{' && c != '[') {
                    if (c == '}' && (stack.isEmpty() || stack.pop() != '{')) {
                        throw new NbtException("Unbalanced curly brackets {}: " + string);
                    }

                    if (c == ']' && (stack.isEmpty() || stack.pop() != '[')) {
                        throw new NbtException("Unbalanced square brackets []: " + string);
                    }

                    if (c == ',' && stack.isEmpty()) {
                        return string.substring(0, j);
                    }
                } else {
                    stack.push(c);
                }
            }

            if (!Character.isWhitespace(c)) {
                if (!bl && bl2 && k != j) {
                    return string.substring(0, k + 1);
                }

                bl3 = true;
            }

            j++;
        }

        return string.substring(0, j);
    }

    private static String getKey(String string, boolean bl) throws NbtException {
        if (bl) {
            string = string.trim();
            if (string.startsWith("{") || string.startsWith("[")) {
                return "";
            }
        }

        int i = findSeparator(string, ':');
        if (i != -1) {
            return string.substring(0, i).trim();
        } else if (bl) {
            return "";
        } else {
            throw new NbtException("Unable to locate name/value separator for string: " + string);
        }
    }

    private static String getValue(String string, boolean bl) throws NbtException {
        if (bl) {
            string = string.trim();
            if (string.startsWith("{") || string.startsWith("[")) {
                return string;
            }
        }

        int i = findSeparator(string, ':');
        if (i != -1) {
            return string.substring(i + 1).trim();
        } else if (bl) {
            return string;
        } else {
            throw new NbtException("Unable to locate name/value separator for string: " + string);
        }
    }

    private static int findSeparator(String string, char c) {
        int i = 0;
        boolean bl = true;

        while (i < string.length()) {
            char d = string.charAt(i);
            if (d == '"') {
                if (!isEscaped(string, i)) {
                    bl = !bl;
                }
            } else if (bl) {
                if (d == c) {
                    return i;
                }

                if (d == '{' || d == '[') {
                    return -1;
                }
            }

            i++;
        }

        return -1;
    }

    private static boolean isEscaped(String string, int i) {
        return i > 0 && string.charAt(i - 1) == '\\' && !isEscaped(string, i - 1);
    }

    static class CompoundEntry extends SnbtParser.Entry {
        protected List<SnbtParser.Entry> entries = Lists.newArrayList();

        public CompoundEntry(String string) {
            this.key = string;
        }

        @Override
        public NbtElement getValue() throws NbtException {
            NbtCompound nbtCompound = new NbtCompound();

            for (SnbtParser.Entry entry : this.entries) {
                nbtCompound.put(entry.key, entry.getValue());
            }

            return nbtCompound;
        }
    }

    abstract static class Entry {
        protected String key;

        public abstract NbtElement getValue() throws NbtException;
    }

    static class ListEntry extends SnbtParser.Entry {
        protected List<SnbtParser.Entry> entries = Lists.newArrayList();

        public ListEntry(String string) {
            this.key = string;
        }

        @Override
        public NbtElement getValue() throws NbtException {
            NbtList nbtList = new NbtList();

            for (SnbtParser.Entry entry : this.entries) {
                nbtList.addElement(entry.getValue());
            }

            return nbtList;
        }
    }

    static class PrimitiveEntry extends SnbtParser.Entry {
        private static final Pattern DOUBLE_WITH_SUFFIX_PATTERN = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[d|D]");
        private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[f|F]");
        private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?[0-9]+[b|B]");
        private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?[0-9]+[l|L]");
        private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?[0-9]+[s|S]");
        private static final Pattern INT_PATTERN = Pattern.compile("[-+]?[0-9]+");
        private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
        private static final Splitter LIST_ELEMENT_SPLITTER = Splitter.on(',').omitEmptyStrings();
        protected String rawValue;

        public PrimitiveEntry(String string, String string2) {
            this.key = string;
            this.rawValue = string2;
        }

        @Override
        public NbtElement getValue() throws NbtException {
            try {
                if (DOUBLE_WITH_SUFFIX_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtDouble(Double.parseDouble(this.rawValue.substring(0, this.rawValue.length() - 1)));
                }

                if (FLOAT_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtFloat(Float.parseFloat(this.rawValue.substring(0, this.rawValue.length() - 1)));
                }

                if (BYTE_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtByte(Byte.parseByte(this.rawValue.substring(0, this.rawValue.length() - 1)));
                }

                if (LONG_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtLong(Long.parseLong(this.rawValue.substring(0, this.rawValue.length() - 1)));
                }

                if (SHORT_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtShort(Short.parseShort(this.rawValue.substring(0, this.rawValue.length() - 1)));
                }

                if (INT_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtInt(Integer.parseInt(this.rawValue));
                }

                if (DOUBLE_PATTERN.matcher(this.rawValue).matches()) {
                    return new NbtDouble(Double.parseDouble(this.rawValue));
                }

                if ("true".equalsIgnoreCase(this.rawValue) || "false".equalsIgnoreCase(this.rawValue)) {
                    return new NbtByte((byte)(Boolean.parseBoolean(this.rawValue) ? 1 : 0));
                }
            } catch (NumberFormatException numberFormatException) {
                this.rawValue = this.rawValue.replaceAll("\\\\\"", "\"");
                return new NbtString(this.rawValue);
            }

            if (this.rawValue.startsWith("[") && this.rawValue.endsWith("]")) {
                String string = this.rawValue.substring(1, this.rawValue.length() - 1);
                String[] strings = Iterables.toArray(LIST_ELEMENT_SPLITTER.split(string), String.class);

                try {
                    int[] is = new int[strings.length];

                    for (int i = 0; i < strings.length; i++) {
                        is[i] = Integer.parseInt(strings[i].trim());
                    }

                    return new NbtIntArray(is);
                } catch (NumberFormatException numberFormatException2) {
                    return new NbtString(this.rawValue);
                }
            } else {
                if (this.rawValue.startsWith("\"") && this.rawValue.endsWith("\"")) {
                    this.rawValue = this.rawValue.substring(1, this.rawValue.length() - 1);
                }

                this.rawValue = this.rawValue.replaceAll("\\\\\"", "\"");
                StringBuilder stringBuilder = new StringBuilder();

                for (int j = 0; j < this.rawValue.length(); j++) {
                    if (j < this.rawValue.length() - 1 && this.rawValue.charAt(j) == '\\' && this.rawValue.charAt(j + 1) == '\\') {
                        stringBuilder.append('\\');
                        j++;
                    } else {
                        stringBuilder.append(this.rawValue.charAt(j));
                    }
                }

                return new NbtString(stringBuilder.toString());
            }
        }
    }
}


package net.minecraft.nbt;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import java.util.regex.Pattern;

class SnbtParser__PrimitiveEntry extends SnbtParser__Entry {
    private static final Pattern DOUBLE_WITH_SUFFIX_PATTERN = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[d|D]");
    private static final Pattern FLOAT_PATTERN = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[f|F]");
    private static final Pattern BYTE_PATTERN = Pattern.compile("[-+]?[0-9]+[b|B]");
    private static final Pattern LONG_PATTERN = Pattern.compile("[-+]?[0-9]+[l|L]");
    private static final Pattern SHORT_PATTERN = Pattern.compile("[-+]?[0-9]+[s|S]");
    private static final Pattern INT_PATTERN = Pattern.compile("[-+]?[0-9]+");
    private static final Pattern DOUBLE_PATTERN = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
    private static final Splitter LIST_ELEMENT_SPLITTER = Splitter.on(',').omitEmptyStrings();
    protected String rawValue;

    public SnbtParser__PrimitiveEntry(String var1, String var2) {
        this.key = var1;
        this.rawValue = var2;
    }

    @Override
    public NbtElement getValue() {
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

            if (this.rawValue.equalsIgnoreCase("true") || this.rawValue.equalsIgnoreCase("false")) {
                return new NbtByte((byte)(Boolean.parseBoolean(this.rawValue) ? 1 : 0));
            }
        } catch (NumberFormatException var6) {
            this.rawValue = this.rawValue.replaceAll("\\\\\"", "\"");
            return new NbtString(this.rawValue);
        }

        if (this.rawValue.startsWith("[") && this.rawValue.endsWith("]")) {
            String var7 = this.rawValue.substring(1, this.rawValue.length() - 1);
            String[] var8 = Iterables.toArray(LIST_ELEMENT_SPLITTER.split(var7), String.class);

            try {
                int[] var3 = new int[var8.length];

                for (int var4 = 0; var4 < var8.length; var4++) {
                    var3[var4] = Integer.parseInt(var8[var4].trim());
                }

                return new NbtIntArray(var3);
            } catch (NumberFormatException var5) {
                return new NbtString(this.rawValue);
            }
        } else {
            if (this.rawValue.startsWith("\"") && this.rawValue.endsWith("\"")) {
                this.rawValue = this.rawValue.substring(1, this.rawValue.length() - 1);
            }

            this.rawValue = this.rawValue.replaceAll("\\\\\"", "\"");
            StringBuilder var1 = new StringBuilder();

            for (int var2 = 0; var2 < this.rawValue.length(); var2++) {
                if (var2 < this.rawValue.length() - 1 && this.rawValue.charAt(var2) == '\\' && this.rawValue.charAt(var2 + 1) == '\\') {
                    var1.append('\\');
                    var2++;
                } else {
                    var1.append(this.rawValue.charAt(var2));
                }
            }

            return new NbtString(var1.toString());
        }
    }
}


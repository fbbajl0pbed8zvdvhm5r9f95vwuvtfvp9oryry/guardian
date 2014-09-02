package net.minecraft.nbt;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import java.util.regex.Pattern;

class NbtPrimitiveParser extends NbtParser {
    private static final Pattern field_11540 = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[d|D]");
    private static final Pattern field_11541 = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+[f|F]");
    private static final Pattern field_11542 = Pattern.compile("[-+]?[0-9]+[b|B]");
    private static final Pattern field_11543 = Pattern.compile("[-+]?[0-9]+[l|L]");
    private static final Pattern field_11544 = Pattern.compile("[-+]?[0-9]+[s|S]");
    private static final Pattern field_11545 = Pattern.compile("[-+]?[0-9]+");
    private static final Pattern field_11546 = Pattern.compile("[-+]?[0-9]*\\.?[0-9]+");
    private static final Splitter field_11547 = Splitter.on(',').omitEmptyStrings();
    protected String value;

    public NbtPrimitiveParser(String var1, String var2) {
        this.key = var1;
        this.value = var2;
    }

    @Override
    public NbtElement parse() {
        try {
            if (field_11540.matcher(this.value).matches()) {
                return new NbtDouble(Double.parseDouble(this.value.substring(0, this.value.length() - 1)));
            }

            if (field_11541.matcher(this.value).matches()) {
                return new NbtFloat(Float.parseFloat(this.value.substring(0, this.value.length() - 1)));
            }

            if (field_11542.matcher(this.value).matches()) {
                return new NbtByte(Byte.parseByte(this.value.substring(0, this.value.length() - 1)));
            }

            if (field_11543.matcher(this.value).matches()) {
                return new NbtLong(Long.parseLong(this.value.substring(0, this.value.length() - 1)));
            }

            if (field_11544.matcher(this.value).matches()) {
                return new NbtShort(Short.parseShort(this.value.substring(0, this.value.length() - 1)));
            }

            if (field_11545.matcher(this.value).matches()) {
                return new NbtInt(Integer.parseInt(this.value));
            }

            if (field_11546.matcher(this.value).matches()) {
                return new NbtDouble(Double.parseDouble(this.value));
            }

            if (this.value.equalsIgnoreCase("true") || this.value.equalsIgnoreCase("false")) {
                return new NbtByte((byte)(Boolean.parseBoolean(this.value) ? 1 : 0));
            }
        } catch (NumberFormatException var6) {
            this.value = this.value.replaceAll("\\\\\"", "\"");
            return new NbtString(this.value);
        }

        if (this.value.startsWith("[") && this.value.endsWith("]")) {
            String var7 = this.value.substring(1, this.value.length() - 1);
            String[] var8 = Iterables.toArray(field_11547.split(var7), String.class);

            try {
                int[] var3 = new int[var8.length];

                for (int var4 = 0; var4 < var8.length; var4++) {
                    var3[var4] = Integer.parseInt(var8[var4].trim());
                }

                return new NbtIntArray(var3);
            } catch (NumberFormatException var5) {
                return new NbtString(this.value);
            }
        } else {
            if (this.value.startsWith("\"") && this.value.endsWith("\"")) {
                this.value = this.value.substring(1, this.value.length() - 1);
            }

            this.value = this.value.replaceAll("\\\\\"", "\"");
            StringBuilder var1 = new StringBuilder();

            for (int var2 = 0; var2 < this.value.length(); var2++) {
                if (var2 < this.value.length() - 1 && this.value.charAt(var2) == '\\' && this.value.charAt(var2 + 1) == '\\') {
                    var1.append('\\');
                    var2++;
                } else {
                    var1.append(this.value.charAt(var2));
                }
            }

            return new NbtString(var1.toString());
        }
    }
}


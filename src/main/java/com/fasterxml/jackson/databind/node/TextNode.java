package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.Base64Variants;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.io.CharTypes;
import com.fasterxml.jackson.core.io.NumberInput;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TextNode extends ValueNode {
    static final int INT_SPACE = 32;
    static final TextNode EMPTY_STRING_NODE = new TextNode("");
    final String _value;

    public TextNode(String var1) {
        this._value = var1;
    }

    public static TextNode valueOf(String var0) {
        if (var0 == null) {
            return null;
        } else {
            return var0.length() == 0 ? EMPTY_STRING_NODE : new TextNode(var0);
        }
    }

    @Override
    public JsonToken asToken() {
        return JsonToken.VALUE_STRING;
    }

    @Override
    public boolean isTextual() {
        return true;
    }

    @Override
    public String textValue() {
        return this._value;
    }

    public byte[] getBinaryValue(Base64Variant var1) {
        ByteArrayBuilder var2 = new ByteArrayBuilder(100);
        String var3 = this._value;
        int var4 = 0;
        int var5 = var3.length();

        while (var4 < var5) {
            char var6;
            do {
                var6 = var3.charAt(var4++);
                if (var4 >= var5) {
                    return var2.toByteArray();
                }
            } while (var6 <= ' ');

            int var7 = var1.decodeBase64Char(var6);
            if (var7 < 0) {
                this._reportInvalidBase64(var1, var6, 0);
            }

            int var8 = var7;
            if (var4 >= var5) {
                this._reportBase64EOF();
            }

            var6 = var3.charAt(var4++);
            var7 = var1.decodeBase64Char(var6);
            if (var7 < 0) {
                this._reportInvalidBase64(var1, var6, 1);
            }

            var8 = var8 << 6 | var7;
            if (var4 >= var5) {
                if (!var1.usesPadding()) {
                    var8 >>= 4;
                    var2.append(var8);
                    break;
                }

                this._reportBase64EOF();
            }

            var6 = var3.charAt(var4++);
            var7 = var1.decodeBase64Char(var6);
            if (var7 < 0) {
                if (var7 != -2) {
                    this._reportInvalidBase64(var1, var6, 2);
                }

                if (var4 >= var5) {
                    this._reportBase64EOF();
                }

                var6 = var3.charAt(var4++);
                if (!var1.usesPaddingChar(var6)) {
                    this._reportInvalidBase64(var1, var6, 3, "expected padding character '" + var1.getPaddingChar() + "'");
                }

                var8 >>= 4;
                var2.append(var8);
            } else {
                var8 = var8 << 6 | var7;
                if (var4 >= var5) {
                    if (!var1.usesPadding()) {
                        var8 >>= 2;
                        var2.appendTwoBytes(var8);
                        break;
                    }

                    this._reportBase64EOF();
                }

                var6 = var3.charAt(var4++);
                var7 = var1.decodeBase64Char(var6);
                if (var7 < 0) {
                    if (var7 != -2) {
                        this._reportInvalidBase64(var1, var6, 3);
                    }

                    var8 >>= 2;
                    var2.appendTwoBytes(var8);
                } else {
                    var8 = var8 << 6 | var7;
                    var2.appendThreeBytes(var8);
                }
            }
        }

        return var2.toByteArray();
    }

    @Override
    public byte[] binaryValue() {
        return this.getBinaryValue(Base64Variants.getDefaultVariant());
    }

    @Override
    public String asText() {
        return this._value;
    }

    @Override
    public boolean asBoolean(boolean var1) {
        return this._value != null && "true".equals(this._value.trim()) ? true : var1;
    }

    @Override
    public int asInt(int var1) {
        return NumberInput.parseAsInt(this._value, var1);
    }

    @Override
    public long asLong(long var1) {
        return NumberInput.parseAsLong(this._value, var1);
    }

    @Override
    public double asDouble(double var1) {
        return NumberInput.parseAsDouble(this._value, var1);
    }

    @Override
    public final void serialize(JsonGenerator var1, SerializerProvider var2) {
        if (this._value == null) {
            var1.writeNull();
        } else {
            var1.writeString(this._value);
        }
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        } else if (var1 == null) {
            return false;
        } else {
            return var1.getClass() != this.getClass() ? false : ((TextNode)var1)._value.equals(this._value);
        }
    }

    @Override
    public int hashCode() {
        return this._value.hashCode();
    }

    @Override
    public String toString() {
        int var1 = this._value.length();
        var1 = var1 + 2 + (var1 >> 4);
        StringBuilder var2 = new StringBuilder(var1);
        appendQuoted(var2, this._value);
        return var2.toString();
    }

    protected static void appendQuoted(StringBuilder var0, String var1) {
        var0.append('"');
        CharTypes.appendQuoted(var0, var1);
        var0.append('"');
    }

    protected void _reportInvalidBase64(Base64Variant var1, char var2, int var3) {
        this._reportInvalidBase64(var1, var2, var3, null);
    }

    protected void _reportInvalidBase64(Base64Variant var1, char var2, int var3, String var4) {
        String var5;
        if (var2 <= ' ') {
            var5 = "Illegal white space character (code 0x"
                + Integer.toHexString(var2)
                + ") as character #"
                + (var3 + 1)
                + " of 4-char base64 unit: can only used between units";
        } else if (var1.usesPaddingChar(var2)) {
            var5 = "Unexpected padding character ('"
                + var1.getPaddingChar()
                + "') as character #"
                + (var3 + 1)
                + " of 4-char base64 unit: padding only legal as 3rd or 4th character";
        } else if (Character.isDefined(var2) && !Character.isISOControl(var2)) {
            var5 = "Illegal character '" + var2 + "' (code 0x" + Integer.toHexString(var2) + ") in base64 content";
        } else {
            var5 = "Illegal character (code 0x" + Integer.toHexString(var2) + ") in base64 content";
        }

        if (var4 != null) {
            var5 = var5 + ": " + var4;
        }

        throw new JsonParseException(var5, JsonLocation.NA);
    }

    protected void _reportBase64EOF() {
        throw new JsonParseException("Unexpected end-of-String when base64 content", JsonLocation.NA);
    }
}


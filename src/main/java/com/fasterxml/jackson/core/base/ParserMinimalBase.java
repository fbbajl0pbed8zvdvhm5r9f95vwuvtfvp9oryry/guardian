package com.fasterxml.jackson.core.base;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.io.NumberInput;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.core.util.VersionUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ParserMinimalBase extends JsonParser {
    protected static final int INT_TAB = 9;
    protected static final int INT_LF = 10;
    protected static final int INT_CR = 13;
    protected static final int INT_SPACE = 32;
    protected static final int INT_LBRACKET = 91;
    protected static final int INT_RBRACKET = 93;
    protected static final int INT_LCURLY = 123;
    protected static final int INT_RCURLY = 125;
    protected static final int INT_QUOTE = 34;
    protected static final int INT_BACKSLASH = 92;
    protected static final int INT_SLASH = 47;
    protected static final int INT_COLON = 58;
    protected static final int INT_COMMA = 44;
    protected static final int INT_ASTERISK = 42;
    protected static final int INT_APOSTROPHE = 39;
    protected static final int INT_b = 98;
    protected static final int INT_f = 102;
    protected static final int INT_n = 110;
    protected static final int INT_r = 114;
    protected static final int INT_t = 116;
    protected static final int INT_u = 117;
    protected JsonToken _currToken;
    protected JsonToken _lastClearedToken;

    protected ParserMinimalBase() {
    }

    public ParserMinimalBase(int var1) {
        super(var1);
    }

    @Override
    public Version version() {
        return VersionUtil.versionFor(this.getClass());
    }

    @Override
    public abstract JsonToken nextToken();

    @Override
    public JsonToken getCurrentToken() {
        return this._currToken;
    }

    @Override
    public boolean hasCurrentToken() {
        return this._currToken != null;
    }

    @Override
    public JsonToken nextValue() {
        JsonToken var1 = this.nextToken();
        if (var1 == JsonToken.FIELD_NAME) {
            var1 = this.nextToken();
        }

        return var1;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public JsonParser skipChildren() {
        if (this._currToken != JsonToken.START_OBJECT && this._currToken != JsonToken.START_ARRAY) {
            return this;
        }

        int var1 = 1;

        while (true) {
            JsonToken var2 = this.nextToken();
            if (var2 == null) {
                this._handleEOF();
                return this;
            }

            switch (var2) {
                case START_OBJECT:
                case START_ARRAY:
                    var1++;
                    break;
                case END_OBJECT:
                case END_ARRAY:
                    if (--var1 == 0) {
                        return this;
                    }
            }
        }
    }

    protected abstract void _handleEOF();

    @Override
    public abstract String getCurrentName();

    @Override
    public abstract void close();

    @Override
    public abstract boolean isClosed();

    @Override
    public abstract JsonStreamContext getParsingContext();

    @Override
    public void clearCurrentToken() {
        if (this._currToken != null) {
            this._lastClearedToken = this._currToken;
            this._currToken = null;
        }
    }

    @Override
    public JsonToken getLastClearedToken() {
        return this._lastClearedToken;
    }

    @Override
    public abstract void overrideCurrentName(String string);

    @Override
    public abstract String getText();

    @Override
    public abstract char[] getTextCharacters();

    @Override
    public abstract boolean hasTextCharacters();

    @Override
    public abstract int getTextLength();

    @Override
    public abstract int getTextOffset();

    @Override
    public abstract byte[] getBinaryValue(Base64Variant base64Variant);

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public boolean getValueAsBoolean(boolean var1) {
        if (this._currToken != null) {
            switch (this._currToken) {
                case VALUE_NUMBER_INT:
                    return this.getIntValue() != 0;
                case VALUE_TRUE:
                    return true;
                case VALUE_FALSE:
                case VALUE_NULL:
                    return false;
                case VALUE_EMBEDDED_OBJECT:
                    Object var2 = this.getEmbeddedObject();
                    if (var2 instanceof Boolean) {
                        return (Boolean)var2;
                    }
                case VALUE_STRING:
                    String var3 = this.getText().trim();
                    if ("true".equals(var3)) {
                        return true;
                    }
            }
        }

        return var1;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public int getValueAsInt(int var1) {
        if (this._currToken != null) {
            switch (this._currToken) {
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    return this.getIntValue();
                case VALUE_TRUE:
                    return 1;
                case VALUE_FALSE:
                case VALUE_NULL:
                    return 0;
                case VALUE_EMBEDDED_OBJECT:
                    Object var2 = this.getEmbeddedObject();
                    if (var2 instanceof Number) {
                        return ((Number)var2).intValue();
                    }
                    break;
                case VALUE_STRING:
                    return NumberInput.parseAsInt(this.getText(), var1);
            }
        }

        return var1;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public long getValueAsLong(long var1) {
        if (this._currToken != null) {
            switch (this._currToken) {
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    return this.getLongValue();
                case VALUE_TRUE:
                    return 1L;
                case VALUE_FALSE:
                case VALUE_NULL:
                    return 0L;
                case VALUE_EMBEDDED_OBJECT:
                    Object var3 = this.getEmbeddedObject();
                    if (var3 instanceof Number) {
                        return ((Number)var3).longValue();
                    }
                    break;
                case VALUE_STRING:
                    return NumberInput.parseAsLong(this.getText(), var1);
            }
        }

        return var1;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public double getValueAsDouble(double var1) {
        if (this._currToken != null) {
            switch (this._currToken) {
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    return this.getDoubleValue();
                case VALUE_TRUE:
                    return 1.0;
                case VALUE_FALSE:
                case VALUE_NULL:
                    return 0.0;
                case VALUE_EMBEDDED_OBJECT:
                    Object var3 = this.getEmbeddedObject();
                    if (var3 instanceof Number) {
                        return ((Number)var3).doubleValue();
                    }
                    break;
                case VALUE_STRING:
                    return NumberInput.parseAsDouble(this.getText(), var1);
            }
        }

        return var1;
    }

    protected void _decodeBase64(String var1, ByteArrayBuilder var2, Base64Variant var3) {
        int var4 = 0;
        int var5 = var1.length();

        while (var4 < var5) {
            char var6;
            do {
                var6 = var1.charAt(var4++);
                if (var4 >= var5) {
                    return;
                }
            } while (var6 <= ' ');

            int var7 = var3.decodeBase64Char(var6);
            if (var7 < 0) {
                this._reportInvalidBase64(var3, var6, 0, null);
            }

            int var8 = var7;
            if (var4 >= var5) {
                this._reportBase64EOF();
            }

            var6 = var1.charAt(var4++);
            var7 = var3.decodeBase64Char(var6);
            if (var7 < 0) {
                this._reportInvalidBase64(var3, var6, 1, null);
            }

            var8 = var8 << 6 | var7;
            if (var4 >= var5) {
                if (!var3.usesPadding()) {
                    var8 >>= 4;
                    var2.append(var8);
                    break;
                }

                this._reportBase64EOF();
            }

            var6 = var1.charAt(var4++);
            var7 = var3.decodeBase64Char(var6);
            if (var7 < 0) {
                if (var7 != -2) {
                    this._reportInvalidBase64(var3, var6, 2, null);
                }

                if (var4 >= var5) {
                    this._reportBase64EOF();
                }

                var6 = var1.charAt(var4++);
                if (!var3.usesPaddingChar(var6)) {
                    this._reportInvalidBase64(var3, var6, 3, "expected padding character '" + var3.getPaddingChar() + "'");
                }

                var8 >>= 4;
                var2.append(var8);
            } else {
                var8 = var8 << 6 | var7;
                if (var4 >= var5) {
                    if (!var3.usesPadding()) {
                        var8 >>= 2;
                        var2.appendTwoBytes(var8);
                        break;
                    }

                    this._reportBase64EOF();
                }

                var6 = var1.charAt(var4++);
                var7 = var3.decodeBase64Char(var6);
                if (var7 < 0) {
                    if (var7 != -2) {
                        this._reportInvalidBase64(var3, var6, 3, null);
                    }

                    var8 >>= 2;
                    var2.appendTwoBytes(var8);
                } else {
                    var8 = var8 << 6 | var7;
                    var2.appendThreeBytes(var8);
                }
            }
        }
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

        throw this._constructError(var5);
    }

    protected void _reportBase64EOF() {
        throw this._constructError("Unexpected end-of-String in base64 content");
    }

    protected void _reportUnexpectedChar(int var1, String var2) {
        String var3 = "Unexpected character (" + _getCharDesc(var1) + ")";
        if (var2 != null) {
            var3 = var3 + ": " + var2;
        }

        this._reportError(var3);
    }

    protected void _reportInvalidEOF() {
        this._reportInvalidEOF(" in " + this._currToken);
    }

    protected void _reportInvalidEOF(String var1) {
        this._reportError("Unexpected end-of-input" + var1);
    }

    protected void _reportInvalidEOFInValue() {
        this._reportInvalidEOF(" in a value");
    }

    protected void _throwInvalidSpace(int var1) {
        char var2 = (char)var1;
        String var3 = "Illegal character (" + _getCharDesc(var2) + "): only regular white space (\\r, \\n, \\t) is allowed between tokens";
        this._reportError(var3);
    }

    protected void _throwUnquotedSpace(int var1, String var2) {
        if (!this.isEnabled(JsonParser$Feature.ALLOW_UNQUOTED_CONTROL_CHARS) || var1 >= 32) {
            char var3 = (char)var1;
            String var4 = "Illegal unquoted character (" + _getCharDesc(var3) + "): has to be escaped using backslash to be included in " + var2;
            this._reportError(var4);
        }
    }

    protected char _handleUnrecognizedCharacterEscape(char var1) {
        if (this.isEnabled(JsonParser$Feature.ALLOW_BACKSLASH_ESCAPING_ANY_CHARACTER)) {
            return var1;
        }

        if (var1 == '\'' && this.isEnabled(JsonParser$Feature.ALLOW_SINGLE_QUOTES)) {
            return var1;
        }

        this._reportError("Unrecognized character escape " + _getCharDesc(var1));
        return var1;
    }

    protected static final String _getCharDesc(int var0) {
        char var1 = (char)var0;
        if (Character.isISOControl(var1)) {
            return "(CTRL-CHAR, code " + var0 + ")";
        } else {
            return var0 > 255 ? "'" + var1 + "' (code " + var0 + " / 0x" + Integer.toHexString(var0) + ")" : "'" + var1 + "' (code " + var0 + ")";
        }
    }

    protected final void _reportError(String var1) {
        throw this._constructError(var1);
    }

    protected final void _wrapError(String var1, Throwable var2) {
        throw this._constructError(var1, var2);
    }

    protected final void _throwInternal() {
        throw new RuntimeException("Internal error: this code path should never get executed");
    }

    protected final JsonParseException _constructError(String var1, Throwable var2) {
        return new JsonParseException(var1, this.getCurrentLocation(), var2);
    }
}


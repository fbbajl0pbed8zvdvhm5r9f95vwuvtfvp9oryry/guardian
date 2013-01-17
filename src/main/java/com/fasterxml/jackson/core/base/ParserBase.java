package com.fasterxml.jackson.core.base;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.io.NumberInput;
import com.fasterxml.jackson.core.json.JsonReadContext;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.core.util.TextBuffer;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ParserBase extends ParserMinimalBase {
    protected final IOContext _ioContext;
    protected boolean _closed;
    protected int _inputPtr = 0;
    protected int _inputEnd = 0;
    protected long _currInputProcessed = 0L;
    protected int _currInputRow = 1;
    protected int _currInputRowStart = 0;
    protected long _tokenInputTotal = 0L;
    protected int _tokenInputRow = 1;
    protected int _tokenInputCol = 0;
    protected JsonReadContext _parsingContext;
    protected JsonToken _nextToken;
    protected final TextBuffer _textBuffer;
    protected char[] _nameCopyBuffer = null;
    protected boolean _nameCopied = false;
    protected ByteArrayBuilder _byteArrayBuilder = null;
    protected byte[] _binaryValue;
    protected static final int NR_UNKNOWN = 0;
    protected static final int NR_INT = 1;
    protected static final int NR_LONG = 2;
    protected static final int NR_BIGINT = 4;
    protected static final int NR_DOUBLE = 8;
    protected static final int NR_BIGDECIMAL = 16;
    static final BigInteger BI_MIN_INT = BigInteger.valueOf(-2147483648L);
    static final BigInteger BI_MAX_INT = BigInteger.valueOf(2147483647L);
    static final BigInteger BI_MIN_LONG = BigInteger.valueOf(Long.MIN_VALUE);
    static final BigInteger BI_MAX_LONG = BigInteger.valueOf(Long.MAX_VALUE);
    static final BigDecimal BD_MIN_LONG = new BigDecimal(BI_MIN_LONG);
    static final BigDecimal BD_MAX_LONG = new BigDecimal(BI_MAX_LONG);
    static final BigDecimal BD_MIN_INT = new BigDecimal(BI_MIN_INT);
    static final BigDecimal BD_MAX_INT = new BigDecimal(BI_MAX_INT);
    static final long MIN_INT_L = -2147483648L;
    static final long MAX_INT_L = 2147483647L;
    static final double MIN_LONG_D = -9.223372E18F;
    static final double MAX_LONG_D = 9.223372E18F;
    static final double MIN_INT_D = -2.1474836E9F;
    static final double MAX_INT_D = 2.147483647E9;
    protected static final int INT_0 = 48;
    protected static final int INT_1 = 49;
    protected static final int INT_2 = 50;
    protected static final int INT_3 = 51;
    protected static final int INT_4 = 52;
    protected static final int INT_5 = 53;
    protected static final int INT_6 = 54;
    protected static final int INT_7 = 55;
    protected static final int INT_8 = 56;
    protected static final int INT_9 = 57;
    protected static final int INT_MINUS = 45;
    protected static final int INT_PLUS = 43;
    protected static final int INT_DECIMAL_POINT = 46;
    protected static final int INT_e = 101;
    protected static final int INT_E = 69;
    protected static final char CHAR_NULL = '\u0000';
    protected int _numTypesValid = 0;
    protected int _numberInt;
    protected long _numberLong;
    protected double _numberDouble;
    protected BigInteger _numberBigInt;
    protected BigDecimal _numberBigDecimal;
    protected boolean _numberNegative;
    protected int _intLength;
    protected int _fractLength;
    protected int _expLength;

    public ParserBase(IOContext var1, int var2) {
        this._features = var2;
        this._ioContext = var1;
        this._textBuffer = var1.constructTextBuffer();
        this._parsingContext = JsonReadContext.createRootContext();
    }

    @Override
    public String getCurrentName() {
        if (this._currToken != JsonToken.START_OBJECT && this._currToken != JsonToken.START_ARRAY) {
            return this._parsingContext.getCurrentName();
        }

        JsonReadContext var1 = this._parsingContext.getParent();
        return var1.getCurrentName();
    }

    @Override
    public void overrideCurrentName(String var1) {
        JsonReadContext var2 = this._parsingContext;
        if (this._currToken == JsonToken.START_OBJECT || this._currToken == JsonToken.START_ARRAY) {
            var2 = var2.getParent();
        }

        var2.setCurrentName(var1);
    }

    @Override
    public void close() {
        if (!this._closed) {
            this._closed = true;

            try {
                this._closeInput();
            } finally {
                this._releaseBuffers();
            }
        }
    }

    @Override
    public boolean isClosed() {
        return this._closed;
    }

    public JsonReadContext getParsingContext() {
        return this._parsingContext;
    }

    @Override
    public JsonLocation getTokenLocation() {
        return new JsonLocation(this._ioContext.getSourceReference(), this.getTokenCharacterOffset(), this.getTokenLineNr(), this.getTokenColumnNr());
    }

    @Override
    public JsonLocation getCurrentLocation() {
        int var1 = this._inputPtr - this._currInputRowStart + 1;
        return new JsonLocation(this._ioContext.getSourceReference(), this._currInputProcessed + this._inputPtr - 1L, this._currInputRow, var1);
    }

    @Override
    public boolean hasTextCharacters() {
        if (this._currToken == JsonToken.VALUE_STRING) {
            return true;
        } else {
            return this._currToken == JsonToken.FIELD_NAME ? this._nameCopied : false;
        }
    }

    public long getTokenCharacterOffset() {
        return this._tokenInputTotal;
    }

    public int getTokenLineNr() {
        return this._tokenInputRow;
    }

    public int getTokenColumnNr() {
        int var1 = this._tokenInputCol;
        return var1 < 0 ? var1 : var1 + 1;
    }

    protected final void loadMoreGuaranteed() {
        if (!this.loadMore()) {
            this._reportInvalidEOF();
        }
    }

    protected abstract boolean loadMore();

    protected abstract void _finishString();

    protected abstract void _closeInput();

    public void _releaseBuffers() {
        this._textBuffer.releaseBuffers();
        char[] var1 = this._nameCopyBuffer;
        if (var1 != null) {
            this._nameCopyBuffer = null;
            this._ioContext.releaseNameCopyBuffer(var1);
        }
    }

    @Override
    protected void _handleEOF() {
        if (!this._parsingContext.inRoot()) {
            this._reportInvalidEOF(
                ": expected close marker for "
                    + this._parsingContext.getTypeDesc()
                    + " (from "
                    + this._parsingContext.getStartLocation(this._ioContext.getSourceReference())
                    + ")"
            );
        }
    }

    protected void _reportMismatchedEndMarker(int var1, char var2) {
        String var3 = "" + this._parsingContext.getStartLocation(this._ioContext.getSourceReference());
        this._reportError(
            "Unexpected close marker '" + (char)var1 + "': expected '" + var2 + "' (for " + this._parsingContext.getTypeDesc() + " starting at " + var3 + ")"
        );
    }

    public ByteArrayBuilder _getByteArrayBuilder() {
        if (this._byteArrayBuilder == null) {
            this._byteArrayBuilder = new ByteArrayBuilder();
        } else {
            this._byteArrayBuilder.reset();
        }

        return this._byteArrayBuilder;
    }

    protected final JsonToken reset(boolean var1, int var2, int var3, int var4) {
        return var3 < 1 && var4 < 1 ? this.resetInt(var1, var2) : this.resetFloat(var1, var2, var3, var4);
    }

    protected final JsonToken resetInt(boolean var1, int var2) {
        this._numberNegative = var1;
        this._intLength = var2;
        this._fractLength = 0;
        this._expLength = 0;
        this._numTypesValid = 0;
        return JsonToken.VALUE_NUMBER_INT;
    }

    protected final JsonToken resetFloat(boolean var1, int var2, int var3, int var4) {
        this._numberNegative = var1;
        this._intLength = var2;
        this._fractLength = var3;
        this._expLength = var4;
        this._numTypesValid = 0;
        return JsonToken.VALUE_NUMBER_FLOAT;
    }

    protected final JsonToken resetAsNaN(String var1, double var2) {
        this._textBuffer.resetWithString(var1);
        this._numberDouble = var2;
        this._numTypesValid = 8;
        return JsonToken.VALUE_NUMBER_FLOAT;
    }

    @Override
    public Number getNumberValue() {
        if (this._numTypesValid == 0) {
            this._parseNumericValue(0);
        }

        if (this._currToken == JsonToken.VALUE_NUMBER_INT) {
            if ((this._numTypesValid & 1) != 0) {
                return this._numberInt;
            } else if ((this._numTypesValid & 2) != 0) {
                return this._numberLong;
            } else {
                return (this._numTypesValid & 4) != 0 ? this._numberBigInt : this._numberBigDecimal;
            }
        } else {
            if ((this._numTypesValid & 16) != 0) {
                return this._numberBigDecimal;
            }

            if ((this._numTypesValid & 8) == 0) {
                this._throwInternal();
            }

            return this._numberDouble;
        }
    }

    @Override
    public JsonParser$NumberType getNumberType() {
        if (this._numTypesValid == 0) {
            this._parseNumericValue(0);
        }

        if (this._currToken == JsonToken.VALUE_NUMBER_INT) {
            if ((this._numTypesValid & 1) != 0) {
                return JsonParser$NumberType.INT;
            } else {
                return (this._numTypesValid & 2) != 0 ? JsonParser$NumberType.LONG : JsonParser$NumberType.BIG_INTEGER;
            }
        } else {
            return (this._numTypesValid & 16) != 0 ? JsonParser$NumberType.BIG_DECIMAL : JsonParser$NumberType.DOUBLE;
        }
    }

    @Override
    public int getIntValue() {
        if ((this._numTypesValid & 1) == 0) {
            if (this._numTypesValid == 0) {
                this._parseNumericValue(1);
            }

            if ((this._numTypesValid & 1) == 0) {
                this.convertNumberToInt();
            }
        }

        return this._numberInt;
    }

    @Override
    public long getLongValue() {
        if ((this._numTypesValid & 2) == 0) {
            if (this._numTypesValid == 0) {
                this._parseNumericValue(2);
            }

            if ((this._numTypesValid & 2) == 0) {
                this.convertNumberToLong();
            }
        }

        return this._numberLong;
    }

    @Override
    public BigInteger getBigIntegerValue() {
        if ((this._numTypesValid & 4) == 0) {
            if (this._numTypesValid == 0) {
                this._parseNumericValue(4);
            }

            if ((this._numTypesValid & 4) == 0) {
                this.convertNumberToBigInteger();
            }
        }

        return this._numberBigInt;
    }

    @Override
    public float getFloatValue() {
        double var1 = this.getDoubleValue();
        return (float)var1;
    }

    @Override
    public double getDoubleValue() {
        if ((this._numTypesValid & 8) == 0) {
            if (this._numTypesValid == 0) {
                this._parseNumericValue(8);
            }

            if ((this._numTypesValid & 8) == 0) {
                this.convertNumberToDouble();
            }
        }

        return this._numberDouble;
    }

    @Override
    public BigDecimal getDecimalValue() {
        if ((this._numTypesValid & 16) == 0) {
            if (this._numTypesValid == 0) {
                this._parseNumericValue(16);
            }

            if ((this._numTypesValid & 16) == 0) {
                this.convertNumberToBigDecimal();
            }
        }

        return this._numberBigDecimal;
    }

    protected void _parseNumericValue(int var1) {
        if (this._currToken == JsonToken.VALUE_NUMBER_INT) {
            char[] var2 = this._textBuffer.getTextBuffer();
            int var3 = this._textBuffer.getTextOffset();
            int var4 = this._intLength;
            if (this._numberNegative) {
                var3++;
            }

            if (var4 <= 9) {
                int var7 = NumberInput.parseInt(var2, var3, var4);
                this._numberInt = this._numberNegative ? -var7 : var7;
                this._numTypesValid = 1;
            } else if (var4 <= 18) {
                long var5 = NumberInput.parseLong(var2, var3, var4);
                if (this._numberNegative) {
                    var5 = -var5;
                }

                if (var4 == 10) {
                    if (this._numberNegative) {
                        if (var5 >= -2147483648L) {
                            this._numberInt = (int)var5;
                            this._numTypesValid = 1;
                            return;
                        }
                    } else if (var5 <= 2147483647L) {
                        this._numberInt = (int)var5;
                        this._numTypesValid = 1;
                        return;
                    }
                }

                this._numberLong = var5;
                this._numTypesValid = 2;
            } else {
                this._parseSlowIntValue(var1, var2, var3, var4);
            }
        } else if (this._currToken == JsonToken.VALUE_NUMBER_FLOAT) {
            this._parseSlowFloatValue(var1);
        } else {
            this._reportError("Current token (" + this._currToken + ") not numeric, can not use numeric value accessors");
        }
    }

    private final void _parseSlowFloatValue(int var1) {
        try {
            if (var1 == 16) {
                this._numberBigDecimal = this._textBuffer.contentsAsDecimal();
                this._numTypesValid = 16;
            } else {
                this._numberDouble = this._textBuffer.contentsAsDouble();
                this._numTypesValid = 8;
            }
        } catch (NumberFormatException var3) {
            this._wrapError("Malformed numeric value '" + this._textBuffer.contentsAsString() + "'", var3);
        }
    }

    private final void _parseSlowIntValue(int var1, char[] var2, int var3, int var4) {
        String var5 = this._textBuffer.contentsAsString();

        try {
            if (NumberInput.inLongRange(var2, var3, var4, this._numberNegative)) {
                this._numberLong = Long.parseLong(var5);
                this._numTypesValid = 2;
            } else {
                this._numberBigInt = new BigInteger(var5);
                this._numTypesValid = 4;
            }
        } catch (NumberFormatException var7) {
            this._wrapError("Malformed numeric value '" + var5 + "'", var7);
        }
    }

    protected void convertNumberToInt() {
        if ((this._numTypesValid & 2) != 0) {
            int var1 = (int)this._numberLong;
            if (var1 != this._numberLong) {
                this._reportError("Numeric value (" + this.getText() + ") out of range of int");
            }

            this._numberInt = var1;
        } else if ((this._numTypesValid & 4) != 0) {
            if (BI_MIN_INT.compareTo(this._numberBigInt) > 0 || BI_MAX_INT.compareTo(this._numberBigInt) < 0) {
                this.reportOverflowInt();
            }

            this._numberInt = this._numberBigInt.intValue();
        } else if ((this._numTypesValid & 8) != 0) {
            if (this._numberDouble < -2.1474836E9F || this._numberDouble > 2.147483647E9) {
                this.reportOverflowInt();
            }

            this._numberInt = (int)this._numberDouble;
        } else if ((this._numTypesValid & 16) != 0) {
            if (BD_MIN_INT.compareTo(this._numberBigDecimal) > 0 || BD_MAX_INT.compareTo(this._numberBigDecimal) < 0) {
                this.reportOverflowInt();
            }

            this._numberInt = this._numberBigDecimal.intValue();
        } else {
            this._throwInternal();
        }

        this._numTypesValid |= 1;
    }

    protected void convertNumberToLong() {
        if ((this._numTypesValid & 1) != 0) {
            this._numberLong = this._numberInt;
        } else if ((this._numTypesValid & 4) != 0) {
            if (BI_MIN_LONG.compareTo(this._numberBigInt) > 0 || BI_MAX_LONG.compareTo(this._numberBigInt) < 0) {
                this.reportOverflowLong();
            }

            this._numberLong = this._numberBigInt.longValue();
        } else if ((this._numTypesValid & 8) != 0) {
            if (this._numberDouble < -9.223372E18F || this._numberDouble > 9.223372E18F) {
                this.reportOverflowLong();
            }

            this._numberLong = (long)this._numberDouble;
        } else if ((this._numTypesValid & 16) != 0) {
            if (BD_MIN_LONG.compareTo(this._numberBigDecimal) > 0 || BD_MAX_LONG.compareTo(this._numberBigDecimal) < 0) {
                this.reportOverflowLong();
            }

            this._numberLong = this._numberBigDecimal.longValue();
        } else {
            this._throwInternal();
        }

        this._numTypesValid |= 2;
    }

    protected void convertNumberToBigInteger() {
        if ((this._numTypesValid & 16) != 0) {
            this._numberBigInt = this._numberBigDecimal.toBigInteger();
        } else if ((this._numTypesValid & 2) != 0) {
            this._numberBigInt = BigInteger.valueOf(this._numberLong);
        } else if ((this._numTypesValid & 1) != 0) {
            this._numberBigInt = BigInteger.valueOf(this._numberInt);
        } else if ((this._numTypesValid & 8) != 0) {
            this._numberBigInt = BigDecimal.valueOf(this._numberDouble).toBigInteger();
        } else {
            this._throwInternal();
        }

        this._numTypesValid |= 4;
    }

    protected void convertNumberToDouble() {
        if ((this._numTypesValid & 16) != 0) {
            this._numberDouble = this._numberBigDecimal.doubleValue();
        } else if ((this._numTypesValid & 4) != 0) {
            this._numberDouble = this._numberBigInt.doubleValue();
        } else if ((this._numTypesValid & 2) != 0) {
            this._numberDouble = this._numberLong;
        } else if ((this._numTypesValid & 1) != 0) {
            this._numberDouble = this._numberInt;
        } else {
            this._throwInternal();
        }

        this._numTypesValid |= 8;
    }

    protected void convertNumberToBigDecimal() {
        if ((this._numTypesValid & 8) != 0) {
            this._numberBigDecimal = new BigDecimal(this.getText());
        } else if ((this._numTypesValid & 4) != 0) {
            this._numberBigDecimal = new BigDecimal(this._numberBigInt);
        } else if ((this._numTypesValid & 2) != 0) {
            this._numberBigDecimal = BigDecimal.valueOf(this._numberLong);
        } else if ((this._numTypesValid & 1) != 0) {
            this._numberBigDecimal = BigDecimal.valueOf(this._numberInt);
        } else {
            this._throwInternal();
        }

        this._numTypesValid |= 16;
    }

    protected void reportUnexpectedNumberChar(int var1, String var2) {
        String var3 = "Unexpected character (" + _getCharDesc(var1) + ") in numeric value";
        if (var2 != null) {
            var3 = var3 + ": " + var2;
        }

        this._reportError(var3);
    }

    protected void reportInvalidNumber(String var1) {
        this._reportError("Invalid numeric value: " + var1);
    }

    protected void reportOverflowInt() {
        this._reportError("Numeric value (" + this.getText() + ") out of range of int (" + Integer.MIN_VALUE + " - " + Integer.MAX_VALUE + ")");
    }

    protected void reportOverflowLong() {
        this._reportError("Numeric value (" + this.getText() + ") out of range of long (" + Long.MIN_VALUE + " - " + Long.MAX_VALUE + ")");
    }

    protected char _decodeEscaped() {
        throw new UnsupportedOperationException();
    }

    protected final int _decodeBase64Escape(Base64Variant var1, int var2, int var3) {
        if (var2 != 92) {
            throw this.reportInvalidBase64Char(var1, var2, var3);
        } else {
            char var4 = this._decodeEscaped();
            if (var4 <= ' ' && var3 == 0) {
                return -1;
            } else {
                int var5 = var1.decodeBase64Char((int)var4);
                if (var5 < 0) {
                    throw this.reportInvalidBase64Char(var1, var4, var3);
                } else {
                    return var5;
                }
            }
        }
    }

    protected final int _decodeBase64Escape(Base64Variant var1, char var2, int var3) {
        if (var2 != '\\') {
            throw this.reportInvalidBase64Char(var1, var2, var3);
        } else {
            char var4 = this._decodeEscaped();
            if (var4 <= ' ' && var3 == 0) {
                return -1;
            } else {
                int var5 = var1.decodeBase64Char(var4);
                if (var5 < 0) {
                    throw this.reportInvalidBase64Char(var1, var4, var3);
                } else {
                    return var5;
                }
            }
        }
    }

    protected IllegalArgumentException reportInvalidBase64Char(Base64Variant var1, int var2, int var3) {
        return this.reportInvalidBase64Char(var1, var2, var3, null);
    }

    protected IllegalArgumentException reportInvalidBase64Char(Base64Variant var1, int var2, int var3, String var4) {
        String var5;
        if (var2 <= 32) {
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
            var5 = "Illegal character '" + (char)var2 + "' (code 0x" + Integer.toHexString(var2) + ") in base64 content";
        } else {
            var5 = "Illegal character (code 0x" + Integer.toHexString(var2) + ") in base64 content";
        }

        if (var4 != null) {
            var5 = var5 + ": " + var4;
        }

        return new IllegalArgumentException(var5);
    }
}


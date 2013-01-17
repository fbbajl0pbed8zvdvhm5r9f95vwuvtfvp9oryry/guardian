package com.fasterxml.jackson.core.json;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.base.ParserBase;
import com.fasterxml.jackson.core.io.CharTypes;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.sym.CharsToNameCanonicalizer;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.core.util.TextBuffer;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ReaderBasedJsonParser extends ParserBase {
    protected Reader _reader;
    protected char[] _inputBuffer;
    protected ObjectCodec _objectCodec;
    protected final CharsToNameCanonicalizer _symbols;
    protected final int _hashSeed;
    protected boolean _tokenIncomplete = false;

    public ReaderBasedJsonParser(IOContext var1, int var2, Reader var3, ObjectCodec var4, CharsToNameCanonicalizer var5) {
        super(var1, var2);
        this._reader = var3;
        this._inputBuffer = var1.allocTokenBuffer();
        this._objectCodec = var4;
        this._symbols = var5;
        this._hashSeed = var5.hashSeed();
    }

    @Override
    public Version version() {
        return CoreVersion.instance.version();
    }

    @Override
    public ObjectCodec getCodec() {
        return this._objectCodec;
    }

    @Override
    public void setCodec(ObjectCodec var1) {
        this._objectCodec = var1;
    }

    @Override
    public int releaseBuffered(Writer var1) {
        int var2 = this._inputEnd - this._inputPtr;
        if (var2 < 1) {
            return 0;
        }

        int var3 = this._inputPtr;
        var1.write(this._inputBuffer, var3, var2);
        return var2;
    }

    @Override
    public Object getInputSource() {
        return this._reader;
    }

    @Override
    protected final boolean loadMore() {
        this._currInputProcessed = this._currInputProcessed + this._inputEnd;
        this._currInputRowStart = this._currInputRowStart - this._inputEnd;
        if (this._reader != null) {
            int var1 = this._reader.read(this._inputBuffer, 0, this._inputBuffer.length);
            if (var1 > 0) {
                this._inputPtr = 0;
                this._inputEnd = var1;
                return true;
            }

            this._closeInput();
            if (var1 == 0) {
                throw new IOException("Reader returned 0 characters when trying to read " + this._inputEnd);
            }
        }

        return false;
    }

    protected final char getNextChar(String var1) {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(var1);
        }

        return this._inputBuffer[this._inputPtr++];
    }

    @Override
    protected void _closeInput() {
        if (this._reader != null) {
            if (this._ioContext.isResourceManaged() || this.isEnabled(JsonParser$Feature.AUTO_CLOSE_SOURCE)) {
                this._reader.close();
            }

            this._reader = null;
        }
    }

    @Override
    protected void _releaseBuffers() {
        super._releaseBuffers();
        char[] var1 = this._inputBuffer;
        if (var1 != null) {
            this._inputBuffer = null;
            this._ioContext.releaseTokenBuffer(var1);
        }
    }

    @Override
    public final String getText() {
        JsonToken var1 = this._currToken;
        if (var1 == JsonToken.VALUE_STRING) {
            if (this._tokenIncomplete) {
                this._tokenIncomplete = false;
                this._finishString();
            }

            return this._textBuffer.contentsAsString();
        } else {
            return this._getText2(var1);
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected final String _getText2(JsonToken var1) {
        if (var1 == null) {
            return null;
        }

        switch (var1) {
            case FIELD_NAME:
                return this._parsingContext.getCurrentName();
            case VALUE_STRING:
            case VALUE_NUMBER_INT:
            case VALUE_NUMBER_FLOAT:
                return this._textBuffer.contentsAsString();
            default:
                return var1.asString();
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public char[] getTextCharacters() {
        if (this._currToken != null) {
            switch (this._currToken) {
                case FIELD_NAME:
                    if (!this._nameCopied) {
                        String var1 = this._parsingContext.getCurrentName();
                        int var2 = var1.length();
                        if (this._nameCopyBuffer == null) {
                            this._nameCopyBuffer = this._ioContext.allocNameCopyBuffer(var2);
                        } else if (this._nameCopyBuffer.length < var2) {
                            this._nameCopyBuffer = new char[var2];
                        }

                        var1.getChars(0, var2, this._nameCopyBuffer, 0);
                        this._nameCopied = true;
                    }

                    return this._nameCopyBuffer;
                case VALUE_STRING:
                    if (this._tokenIncomplete) {
                        this._tokenIncomplete = false;
                        this._finishString();
                    }
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    return this._textBuffer.getTextBuffer();
                default:
                    return this._currToken.asCharArray();
            }
        } else {
            return null;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public int getTextLength() {
        if (this._currToken != null) {
            switch (this._currToken) {
                case FIELD_NAME:
                    return this._parsingContext.getCurrentName().length();
                case VALUE_STRING:
                    if (this._tokenIncomplete) {
                        this._tokenIncomplete = false;
                        this._finishString();
                    }
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    return this._textBuffer.size();
                default:
                    return this._currToken.asCharArray().length;
            }
        } else {
            return 0;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public int getTextOffset() {
        if (this._currToken != null) {
            switch (this._currToken) {
                case FIELD_NAME:
                    return 0;
                case VALUE_STRING:
                    if (this._tokenIncomplete) {
                        this._tokenIncomplete = false;
                        this._finishString();
                    }
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    return this._textBuffer.getTextOffset();
            }
        }

        return 0;
    }

    @Override
    public Object getEmbeddedObject() {
        return null;
    }

    @Override
    public byte[] getBinaryValue(Base64Variant var1) {
        if (this._currToken != JsonToken.VALUE_STRING && (this._currToken != JsonToken.VALUE_EMBEDDED_OBJECT || this._binaryValue == null)) {
            this._reportError("Current token (" + this._currToken + ") not VALUE_STRING or VALUE_EMBEDDED_OBJECT, can not access as binary");
        }

        if (this._tokenIncomplete) {
            try {
                this._binaryValue = this._decodeBase64(var1);
            } catch (IllegalArgumentException var3) {
                throw this._constructError("Failed to decode VALUE_STRING as base64 (" + var1 + "): " + var3.getMessage());
            }

            this._tokenIncomplete = false;
        } else if (this._binaryValue == null) {
            ByteArrayBuilder var2 = this._getByteArrayBuilder();
            this._decodeBase64(this.getText(), var2, var1);
            this._binaryValue = var2.toByteArray();
        }

        return this._binaryValue;
    }

    @Override
    public JsonToken nextToken() {
        this._numTypesValid = 0;
        if (this._currToken == JsonToken.FIELD_NAME) {
            return this._nextAfterName();
        }

        if (this._tokenIncomplete) {
            this._skipString();
        }

        int var1 = this._skipWSOrEnd();
        if (var1 < 0) {
            this.close();
            return this._currToken = null;
        }

        this._tokenInputTotal = this._currInputProcessed + this._inputPtr - 1L;
        this._tokenInputRow = this._currInputRow;
        this._tokenInputCol = this._inputPtr - this._currInputRowStart - 1;
        this._binaryValue = null;
        if (var1 == 93) {
            if (!this._parsingContext.inArray()) {
                this._reportMismatchedEndMarker(var1, '}');
            }

            this._parsingContext = this._parsingContext.getParent();
            return this._currToken = JsonToken.END_ARRAY;
        } else if (var1 == 125) {
            if (!this._parsingContext.inObject()) {
                this._reportMismatchedEndMarker(var1, ']');
            }

            this._parsingContext = this._parsingContext.getParent();
            return this._currToken = JsonToken.END_OBJECT;
        } else {
            if (this._parsingContext.expectComma()) {
                if (var1 != 44) {
                    this._reportUnexpectedChar(var1, "was expecting comma to separate " + this._parsingContext.getTypeDesc() + " entries");
                }

                var1 = this._skipWS();
            }

            boolean var2 = this._parsingContext.inObject();
            if (var2) {
                String var3 = this._parseFieldName(var1);
                this._parsingContext.setCurrentName(var3);
                this._currToken = JsonToken.FIELD_NAME;
                var1 = this._skipWS();
                if (var1 != 58) {
                    this._reportUnexpectedChar(var1, "was expecting a colon to separate field name and value");
                }

                var1 = this._skipWS();
            }

            JsonToken var5;
            switch (var1) {
                case 34:
                    this._tokenIncomplete = true;
                    var5 = JsonToken.VALUE_STRING;
                    break;
                case 45:
                case 48:
                case 49:
                case 50:
                case 51:
                case 52:
                case 53:
                case 54:
                case 55:
                case 56:
                case 57:
                    var5 = this.parseNumberText(var1);
                    break;
                case 91:
                    if (!var2) {
                        this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
                    }

                    var5 = JsonToken.START_ARRAY;
                    break;
                case 93:
                case 125:
                    this._reportUnexpectedChar(var1, "expected a value");
                case 116:
                    this._matchToken("true", 1);
                    var5 = JsonToken.VALUE_TRUE;
                    break;
                case 102:
                    this._matchToken("false", 1);
                    var5 = JsonToken.VALUE_FALSE;
                    break;
                case 110:
                    this._matchToken("null", 1);
                    var5 = JsonToken.VALUE_NULL;
                    break;
                case 123:
                    if (!var2) {
                        this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
                    }

                    var5 = JsonToken.START_OBJECT;
                    break;
                default:
                    var5 = this._handleUnexpectedValue(var1);
            }

            if (var2) {
                this._nextToken = var5;
                return this._currToken;
            } else {
                this._currToken = var5;
                return var5;
            }
        }
    }

    private final JsonToken _nextAfterName() {
        this._nameCopied = false;
        JsonToken var1 = this._nextToken;
        this._nextToken = null;
        if (var1 == JsonToken.START_ARRAY) {
            this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
        } else if (var1 == JsonToken.START_OBJECT) {
            this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
        }

        return this._currToken = var1;
    }

    @Override
    public String nextTextValue() {
        if (this._currToken == JsonToken.FIELD_NAME) {
            this._nameCopied = false;
            JsonToken var1 = this._nextToken;
            this._nextToken = null;
            this._currToken = var1;
            if (var1 == JsonToken.VALUE_STRING) {
                if (this._tokenIncomplete) {
                    this._tokenIncomplete = false;
                    this._finishString();
                }

                return this._textBuffer.contentsAsString();
            } else {
                if (var1 == JsonToken.START_ARRAY) {
                    this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
                } else if (var1 == JsonToken.START_OBJECT) {
                    this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
                }

                return null;
            }
        } else {
            return this.nextToken() == JsonToken.VALUE_STRING ? this.getText() : null;
        }
    }

    @Override
    public int nextIntValue(int var1) {
        if (this._currToken == JsonToken.FIELD_NAME) {
            this._nameCopied = false;
            JsonToken var2 = this._nextToken;
            this._nextToken = null;
            this._currToken = var2;
            if (var2 == JsonToken.VALUE_NUMBER_INT) {
                return this.getIntValue();
            }

            if (var2 == JsonToken.START_ARRAY) {
                this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
            } else if (var2 == JsonToken.START_OBJECT) {
                this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
            }

            return var1;
        } else {
            return this.nextToken() == JsonToken.VALUE_NUMBER_INT ? this.getIntValue() : var1;
        }
    }

    @Override
    public long nextLongValue(long var1) {
        if (this._currToken == JsonToken.FIELD_NAME) {
            this._nameCopied = false;
            JsonToken var3 = this._nextToken;
            this._nextToken = null;
            this._currToken = var3;
            if (var3 == JsonToken.VALUE_NUMBER_INT) {
                return this.getLongValue();
            }

            if (var3 == JsonToken.START_ARRAY) {
                this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
            } else if (var3 == JsonToken.START_OBJECT) {
                this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
            }

            return var1;
        } else {
            return this.nextToken() == JsonToken.VALUE_NUMBER_INT ? this.getLongValue() : var1;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public Boolean nextBooleanValue() {
        if (this._currToken == JsonToken.FIELD_NAME) {
            this._nameCopied = false;
            JsonToken var1 = this._nextToken;
            this._nextToken = null;
            this._currToken = var1;
            if (var1 == JsonToken.VALUE_TRUE) {
                return Boolean.TRUE;
            }

            if (var1 == JsonToken.VALUE_FALSE) {
                return Boolean.FALSE;
            }

            if (var1 == JsonToken.START_ARRAY) {
                this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
            } else if (var1 == JsonToken.START_OBJECT) {
                this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
            }

            return null;
        } else {
            switch (this.nextToken()) {
                case VALUE_TRUE:
                    return Boolean.TRUE;
                case VALUE_FALSE:
                    return Boolean.FALSE;
                default:
                    return null;
            }
        }
    }

    @Override
    public void close() {
        super.close();
        this._symbols.release();
    }

    protected final JsonToken parseNumberText(int var1) {
        boolean var2;
        int var3;
        int var4;
        int var6;
        int var7;
        int var8;
        label119: {
            label113: {
                var2 = var1 == 45;
                var3 = this._inputPtr;
                var4 = var3 - 1;
                int var5 = this._inputEnd;
                if (var2) {
                    if (var3 >= this._inputEnd) {
                        break label113;
                    }

                    var1 = this._inputBuffer[var3++];
                    if (var1 > 57 || var1 < 48) {
                        this._inputPtr = var3;
                        return this._handleInvalidNumberStart(var1, true);
                    }
                }

                if (var1 != 48) {
                    label105:
                    for (var6 = 1; var3 < this._inputEnd; var6++) {
                        char var10 = this._inputBuffer[var3++];
                        if (var10 < '0' || var10 > '9') {
                            var7 = 0;
                            label88:
                            if (var10 == '.') {
                                while (var3 < var5) {
                                    var10 = this._inputBuffer[var3++];
                                    if (var10 < '0' || var10 > '9') {
                                        if (var7 == 0) {
                                            this.reportUnexpectedNumberChar(var10, "Decimal point not followed by a digit");
                                        }
                                        break label88;
                                    }

                                    var7++;
                                }
                                break;
                            }

                            var8 = 0;
                            if (var10 != 'e' && var10 != 'E') {
                                break label119;
                            }

                            if (var3 < var5) {
                                var10 = this._inputBuffer[var3++];
                                if (var10 == '-' || var10 == '+') {
                                    if (var3 >= var5) {
                                        break;
                                    }

                                    var10 = this._inputBuffer[var3++];
                                }

                                while (var10 <= '9' && var10 >= '0') {
                                    var8++;
                                    if (var3 >= var5) {
                                        break label105;
                                    }

                                    var10 = this._inputBuffer[var3++];
                                }

                                if (var8 == 0) {
                                    this.reportUnexpectedNumberChar(var10, "Exponent indicator not followed by a digit");
                                }
                                break label119;
                            }
                            break;
                        }
                    }
                }
            }

            this._inputPtr = var2 ? var4 + 1 : var4;
            return this.parseNumberText2(var2);
        }

        this._inputPtr = --var3;
        int var9 = var3 - var4;
        this._textBuffer.resetWithShared(this._inputBuffer, var4, var9);
        return this.reset(var2, var6, var7, var8);
    }

    private final JsonToken parseNumberText2(boolean var1) {
        char[] var2 = this._textBuffer.emptyAndGetCurrentSegment();
        int var3 = 0;
        if (var1) {
            var2[var3++] = '-';
        }

        int var4 = 0;
        char var5 = this._inputPtr < this._inputEnd ? this._inputBuffer[this._inputPtr++] : this.getNextChar("No digit following minus sign");
        if (var5 == '0') {
            var5 = this._verifyNoLeadingZeroes();
        }

        boolean var6 = false;

        while (var5 >= '0' && var5 <= '9') {
            var4++;
            if (var3 >= var2.length) {
                var2 = this._textBuffer.finishCurrentSegment();
                var3 = 0;
            }

            var2[var3++] = var5;
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                var5 = '\u0000';
                var6 = true;
                break;
            }

            var5 = this._inputBuffer[this._inputPtr++];
        }

        if (var4 == 0) {
            this.reportInvalidNumber("Missing integer part (next char " + _getCharDesc(var5) + ")");
        }

        int var7 = 0;
        if (var5 == '.') {
            var2[var3++] = var5;

            while (true) {
                if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                    var6 = true;
                    break;
                }

                var5 = this._inputBuffer[this._inputPtr++];
                if (var5 < '0' || var5 > '9') {
                    break;
                }

                var7++;
                if (var3 >= var2.length) {
                    var2 = this._textBuffer.finishCurrentSegment();
                    var3 = 0;
                }

                var2[var3++] = var5;
            }

            if (var7 == 0) {
                this.reportUnexpectedNumberChar(var5, "Decimal point not followed by a digit");
            }
        }

        int var8 = 0;
        if (var5 == 'e' || var5 == 'E') {
            if (var3 >= var2.length) {
                var2 = this._textBuffer.finishCurrentSegment();
                var3 = 0;
            }

            var2[var3++] = var5;
            var5 = this._inputPtr < this._inputEnd ? this._inputBuffer[this._inputPtr++] : this.getNextChar("expected a digit for number exponent");
            if (var5 == '-' || var5 == '+') {
                if (var3 >= var2.length) {
                    var2 = this._textBuffer.finishCurrentSegment();
                    var3 = 0;
                }

                var2[var3++] = var5;
                var5 = this._inputPtr < this._inputEnd ? this._inputBuffer[this._inputPtr++] : this.getNextChar("expected a digit for number exponent");
            }

            while (var5 <= '9' && var5 >= '0') {
                var8++;
                if (var3 >= var2.length) {
                    var2 = this._textBuffer.finishCurrentSegment();
                    var3 = 0;
                }

                var2[var3++] = var5;
                if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                    var6 = true;
                    break;
                }

                var5 = this._inputBuffer[this._inputPtr++];
            }

            if (var8 == 0) {
                this.reportUnexpectedNumberChar(var5, "Exponent indicator not followed by a digit");
            }
        }

        if (!var6) {
            this._inputPtr--;
        }

        this._textBuffer.setCurrentLength(var3);
        return this.reset(var1, var4, var7, var8);
    }

    private final char _verifyNoLeadingZeroes() {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            return '0';
        }

        char var1 = this._inputBuffer[this._inputPtr];
        if (var1 >= '0' && var1 <= '9') {
            if (!this.isEnabled(JsonParser$Feature.ALLOW_NUMERIC_LEADING_ZEROS)) {
                this.reportInvalidNumber("Leading zeroes not allowed");
            }

            this._inputPtr++;
            if (var1 == '0') {
                while (this._inputPtr < this._inputEnd || this.loadMore()) {
                    var1 = this._inputBuffer[this._inputPtr];
                    if (var1 < '0' || var1 > '9') {
                        return '0';
                    }

                    this._inputPtr++;
                    if (var1 != '0') {
                        break;
                    }
                }
            }

            return var1;
        } else {
            return '0';
        }
    }

    protected JsonToken _handleInvalidNumberStart(int var1, boolean var2) {
        if (var1 == 73) {
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOFInValue();
            }

            var1 = this._inputBuffer[this._inputPtr++];
            if (var1 == 78) {
                String var3 = var2 ? "-INF" : "+INF";
                this._matchToken(var3, 3);
                if (this.isEnabled(JsonParser$Feature.ALLOW_NON_NUMERIC_NUMBERS)) {
                    return this.resetAsNaN(var3, var2 ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY);
                }

                this._reportError("Non-standard token '" + var3 + "': enable JsonParser.Feature.ALLOW_NON_NUMERIC_NUMBERS to allow");
            } else if (var1 == 110) {
                String var4 = var2 ? "-Infinity" : "+Infinity";
                this._matchToken(var4, 3);
                if (this.isEnabled(JsonParser$Feature.ALLOW_NON_NUMERIC_NUMBERS)) {
                    return this.resetAsNaN(var4, var2 ? Double.NEGATIVE_INFINITY : Double.POSITIVE_INFINITY);
                }

                this._reportError("Non-standard token '" + var4 + "': enable JsonParser.Feature.ALLOW_NON_NUMERIC_NUMBERS to allow");
            }
        }

        this.reportUnexpectedNumberChar(var1, "expected digit (0-9) to follow minus sign, for valid numeric value");
        return null;
    }

    protected final String _parseFieldName(int var1) {
        if (var1 != 34) {
            return this._handleUnusualFieldName(var1);
        }

        int var2 = this._inputPtr;
        int var3 = this._hashSeed;
        int var4 = this._inputEnd;
        if (var2 < var4) {
            int[] var5 = CharTypes.getInputCodeLatin1();
            int var6 = var5.length;

            do {
                char var7 = this._inputBuffer[var2];
                if (var7 < var6 && var5[var7] != 0) {
                    if (var7 == '"') {
                        int var8 = this._inputPtr;
                        this._inputPtr = var2 + 1;
                        return this._symbols.findSymbol(this._inputBuffer, var8, var2 - var8, var3);
                    }
                    break;
                }

                var3 = var3 * 33 + var7;
            } while (++var2 < var4);
        }

        int var9 = this._inputPtr;
        this._inputPtr = var2;
        return this._parseFieldName2(var9, var3, 34);
    }

    private String _parseFieldName2(int var1, int var2, int var3) {
        this._textBuffer.resetWithShared(this._inputBuffer, var1, this._inputPtr - var1);
        char[] var4 = this._textBuffer.getCurrentSegment();
        int var5 = this._textBuffer.getCurrentSegmentSize();

        while (true) {
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(": was expecting closing '" + (char)var3 + "' for name");
            }

            char var6 = this._inputBuffer[this._inputPtr++];
            char var7 = var6;
            if (var7 <= '\\') {
                if (var7 == '\\') {
                    var6 = this._decodeEscaped();
                } else if (var7 <= var3) {
                    if (var7 == var3) {
                        this._textBuffer.setCurrentLength(var5);
                        TextBuffer var10 = this._textBuffer;
                        char[] var11 = var10.getTextBuffer();
                        int var8 = var10.getTextOffset();
                        int var9 = var10.size();
                        return this._symbols.findSymbol(var11, var8, var9, var2);
                    }

                    if (var7 < ' ') {
                        this._throwUnquotedSpace(var7, "name");
                    }
                }
            }

            var2 = var2 * 33 + var7;
            var4[var5++] = var6;
            if (var5 >= var4.length) {
                var4 = this._textBuffer.finishCurrentSegment();
                var5 = 0;
            }
        }
    }

    protected final String _handleUnusualFieldName(int var1) {
        if (var1 == 39 && this.isEnabled(JsonParser$Feature.ALLOW_SINGLE_QUOTES)) {
            return this._parseApostropheFieldName();
        }

        if (!this.isEnabled(JsonParser$Feature.ALLOW_UNQUOTED_FIELD_NAMES)) {
            this._reportUnexpectedChar(var1, "was expecting double-quote to start field name");
        }

        int[] var2 = CharTypes.getInputCodeLatin1JsNames();
        int var3 = var2.length;
        boolean var4;
        if (var1 < var3) {
            var4 = var2[var1] == 0 && (var1 < 48 || var1 > 57);
        } else {
            var4 = Character.isJavaIdentifierPart((char)var1);
        }

        if (!var4) {
            this._reportUnexpectedChar(var1, "was expecting either valid name character (for unquoted name) or double-quote (for quoted) to start field name");
        }

        int var5 = this._inputPtr;
        int var6 = this._hashSeed;
        int var7 = this._inputEnd;
        if (var5 < var7) {
            do {
                char var8 = this._inputBuffer[var5];
                if (var8 < var3) {
                    if (var2[var8] != 0) {
                        int var9 = this._inputPtr - 1;
                        this._inputPtr = var5;
                        return this._symbols.findSymbol(this._inputBuffer, var9, var5 - var9, var6);
                    }
                } else if (!Character.isJavaIdentifierPart((char)var8)) {
                    int var11 = this._inputPtr - 1;
                    this._inputPtr = var5;
                    return this._symbols.findSymbol(this._inputBuffer, var11, var5 - var11, var6);
                }

                var6 = var6 * 33 + var8;
            } while (++var5 < var7);
        }

        int var10 = this._inputPtr - 1;
        this._inputPtr = var5;
        return this._parseUnusualFieldName2(var10, var6, var2);
    }

    protected final String _parseApostropheFieldName() {
        int var1 = this._inputPtr;
        int var2 = this._hashSeed;
        int var3 = this._inputEnd;
        if (var1 < var3) {
            int[] var4 = CharTypes.getInputCodeLatin1();
            int var5 = var4.length;

            do {
                char var6 = this._inputBuffer[var1];
                if (var6 == '\'') {
                    int var7 = this._inputPtr;
                    this._inputPtr = var1 + 1;
                    return this._symbols.findSymbol(this._inputBuffer, var7, var1 - var7, var2);
                }

                if (var6 < var5 && var4[var6] != 0) {
                    break;
                }

                var2 = var2 * 33 + var6;
            } while (++var1 < var3);
        }

        int var8 = this._inputPtr;
        this._inputPtr = var1;
        return this._parseFieldName2(var8, var2, 39);
    }

    protected final JsonToken _handleUnexpectedValue(int var1) {
        switch (var1) {
            case 39:
                if (this.isEnabled(JsonParser$Feature.ALLOW_SINGLE_QUOTES)) {
                    return this._handleApostropheValue();
                }
                break;
            case 43:
                if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                    this._reportInvalidEOFInValue();
                }

                return this._handleInvalidNumberStart(this._inputBuffer[this._inputPtr++], false);
            case 78:
                this._matchToken("NaN", 1);
                if (this.isEnabled(JsonParser$Feature.ALLOW_NON_NUMERIC_NUMBERS)) {
                    return this.resetAsNaN("NaN", Double.NaN);
                }

                this._reportError("Non-standard token 'NaN': enable JsonParser.Feature.ALLOW_NON_NUMERIC_NUMBERS to allow");
        }

        this._reportUnexpectedChar(var1, "expected a valid value (number, String, array, object, 'true', 'false' or 'null')");
        return null;
    }

    protected final JsonToken _handleApostropheValue() {
        char[] var1 = this._textBuffer.emptyAndGetCurrentSegment();
        int var2 = this._textBuffer.getCurrentSegmentSize();

        while (true) {
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(": was expecting closing quote for a string value");
            }

            char var3 = this._inputBuffer[this._inputPtr++];
            char var4 = var3;
            if (var4 <= '\\') {
                if (var4 == '\\') {
                    var3 = this._decodeEscaped();
                } else if (var4 <= '\'') {
                    if (var4 == '\'') {
                        this._textBuffer.setCurrentLength(var2);
                        return JsonToken.VALUE_STRING;
                    }

                    if (var4 < ' ') {
                        this._throwUnquotedSpace(var4, "string value");
                    }
                }
            }

            if (var2 >= var1.length) {
                var1 = this._textBuffer.finishCurrentSegment();
                var2 = 0;
            }

            var1[var2++] = var3;
        }
    }

    private String _parseUnusualFieldName2(int var1, int var2, int[] var3) {
        this._textBuffer.resetWithShared(this._inputBuffer, var1, this._inputPtr - var1);
        char[] var4 = this._textBuffer.getCurrentSegment();
        int var5 = this._textBuffer.getCurrentSegmentSize();
        int var6 = var3.length;

        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var7 = this._inputBuffer[this._inputPtr];
            char var8 = var7;
            if (var8 <= var6 ? var3[var8] != 0 : !Character.isJavaIdentifierPart(var7)) {
                break;
            }

            this._inputPtr++;
            var2 = var2 * 33 + var8;
            var4[var5++] = var7;
            if (var5 >= var4.length) {
                var4 = this._textBuffer.finishCurrentSegment();
                var5 = 0;
            }
        }

        this._textBuffer.setCurrentLength(var5);
        TextBuffer var11 = this._textBuffer;
        char[] var12 = var11.getTextBuffer();
        int var9 = var11.getTextOffset();
        int var10 = var11.size();
        return this._symbols.findSymbol(var12, var9, var10, var2);
    }

    @Override
    protected void _finishString() {
        int var1 = this._inputPtr;
        int var2 = this._inputEnd;
        if (var1 < var2) {
            int[] var3 = CharTypes.getInputCodeLatin1();
            int var4 = var3.length;

            do {
                char var5 = this._inputBuffer[var1];
                if (var5 < var4 && var3[var5] != 0) {
                    if (var5 == '"') {
                        this._textBuffer.resetWithShared(this._inputBuffer, this._inputPtr, var1 - this._inputPtr);
                        this._inputPtr = var1 + 1;
                        return;
                    }
                    break;
                }
            } while (++var1 < var2);
        }

        this._textBuffer.resetWithCopy(this._inputBuffer, this._inputPtr, var1 - this._inputPtr);
        this._inputPtr = var1;
        this._finishString2();
    }

    protected void _finishString2() {
        char[] var1 = this._textBuffer.getCurrentSegment();
        int var2 = this._textBuffer.getCurrentSegmentSize();

        while (true) {
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(": was expecting closing quote for a string value");
            }

            char var3 = this._inputBuffer[this._inputPtr++];
            char var4 = var3;
            if (var4 <= '\\') {
                if (var4 == '\\') {
                    var3 = this._decodeEscaped();
                } else if (var4 <= '"') {
                    if (var4 == '"') {
                        this._textBuffer.setCurrentLength(var2);
                        return;
                    }

                    if (var4 < ' ') {
                        this._throwUnquotedSpace(var4, "string value");
                    }
                }
            }

            if (var2 >= var1.length) {
                var1 = this._textBuffer.finishCurrentSegment();
                var2 = 0;
            }

            var1[var2++] = var3;
        }
    }

    protected void _skipString() {
        this._tokenIncomplete = false;
        int var1 = this._inputPtr;
        int var2 = this._inputEnd;
        char[] var3 = this._inputBuffer;

        while (true) {
            if (var1 >= var2) {
                this._inputPtr = var1;
                if (!this.loadMore()) {
                    this._reportInvalidEOF(": was expecting closing quote for a string value");
                }

                var1 = this._inputPtr;
                var2 = this._inputEnd;
            }

            char var4 = var3[var1++];
            char var5 = var4;
            if (var5 <= '\\') {
                if (var5 == '\\') {
                    this._inputPtr = var1;
                    var4 = this._decodeEscaped();
                    var1 = this._inputPtr;
                    var2 = this._inputEnd;
                } else if (var5 <= '"') {
                    if (var5 == '"') {
                        this._inputPtr = var1;
                        return;
                    }

                    if (var5 < ' ') {
                        this._inputPtr = var1;
                        this._throwUnquotedSpace(var5, "string value");
                    }
                }
            }
        }
    }

    protected final void _skipCR() {
        if ((this._inputPtr < this._inputEnd || this.loadMore()) && this._inputBuffer[this._inputPtr] == '\n') {
            this._inputPtr++;
        }

        this._currInputRow++;
        this._currInputRowStart = this._inputPtr;
    }

    protected final void _skipLF() {
        this._currInputRow++;
        this._currInputRowStart = this._inputPtr;
    }

    private final int _skipWS() {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var1 = this._inputBuffer[this._inputPtr++];
            if (var1 > ' ') {
                if (var1 != '/') {
                    return var1;
                }

                this._skipComment();
            } else if (var1 != ' ') {
                if (var1 == '\n') {
                    this._skipLF();
                } else if (var1 == '\r') {
                    this._skipCR();
                } else if (var1 != '\t') {
                    this._throwInvalidSpace(var1);
                }
            }
        }

        throw this._constructError("Unexpected end-of-input within/between " + this._parsingContext.getTypeDesc() + " entries");
    }

    private final int _skipWSOrEnd() {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var1 = this._inputBuffer[this._inputPtr++];
            if (var1 > ' ') {
                if (var1 != '/') {
                    return var1;
                }

                this._skipComment();
            } else if (var1 != ' ') {
                if (var1 == '\n') {
                    this._skipLF();
                } else if (var1 == '\r') {
                    this._skipCR();
                } else if (var1 != '\t') {
                    this._throwInvalidSpace(var1);
                }
            }
        }

        this._handleEOF();
        return -1;
    }

    private final void _skipComment() {
        if (!this.isEnabled(JsonParser$Feature.ALLOW_COMMENTS)) {
            this._reportUnexpectedChar(47, "maybe a (non-standard) comment? (not recognized as one since Feature 'ALLOW_COMMENTS' not enabled for parser)");
        }

        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(" in a comment");
        }

        char var1 = this._inputBuffer[this._inputPtr++];
        if (var1 == '/') {
            this._skipCppComment();
        } else if (var1 == '*') {
            this._skipCComment();
        } else {
            this._reportUnexpectedChar(var1, "was expecting either '*' or '/' for a comment");
        }
    }

    private final void _skipCComment() {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var1 = this._inputBuffer[this._inputPtr++];
            if (var1 <= '*') {
                if (var1 != '*') {
                    if (var1 < ' ') {
                        if (var1 == '\n') {
                            this._skipLF();
                        } else if (var1 == '\r') {
                            this._skipCR();
                        } else if (var1 != '\t') {
                            this._throwInvalidSpace(var1);
                        }
                    }
                } else {
                    if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                        break;
                    }

                    if (this._inputBuffer[this._inputPtr] == '/') {
                        this._inputPtr++;
                        return;
                    }
                }
            }
        }

        this._reportInvalidEOF(" in a comment");
    }

    private final void _skipCppComment() {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var1 = this._inputBuffer[this._inputPtr++];
            if (var1 < ' ') {
                if (var1 == '\n') {
                    this._skipLF();
                    break;
                } else if (var1 != '\r') {
                    if (var1 != '\t') {
                        this._throwInvalidSpace(var1);
                    }
                } else {
                    this._skipCR();
                    break;
                }
            }
        }
    }

    @Override
    protected final char _decodeEscaped() {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(" in character escape sequence");
        }

        char var1 = this._inputBuffer[this._inputPtr++];
        switch (var1) {
            case '"':
            case '/':
            case '\\':
                return var1;
            case 'b':
                return '\b';
            case 'f':
                return '\f';
            case 'n':
                return '\n';
            case 'r':
                return '\r';
            case 't':
                return '\t';
            case 'u':
                int var2 = 0;

                for (int var3 = 0; var3 < 4; var3++) {
                    if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                        this._reportInvalidEOF(" in character escape sequence");
                    }

                    char var4 = this._inputBuffer[this._inputPtr++];
                    int var5 = CharTypes.charToHex(var4);
                    if (var5 < 0) {
                        this._reportUnexpectedChar(var4, "expected a hex-digit for character escape sequence");
                    }

                    var2 = var2 << 4 | var5;
                }

                return (char)var2;
            default:
                return this._handleUnrecognizedCharacterEscape(var1);
        }
    }

    protected final void _matchToken(String var1, int var2) {
        int var3 = var1.length();

        do {
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOFInValue();
            }

            if (this._inputBuffer[this._inputPtr] != var1.charAt(var2)) {
                this._reportInvalidToken(var1.substring(0, var2), "'null', 'true', 'false' or NaN");
            }

            this._inputPtr++;
        } while (++var2 < var3);

        if (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var4 = this._inputBuffer[this._inputPtr];
            if (var4 >= '0' && var4 != ']' && var4 != '}') {
                if (Character.isJavaIdentifierPart(var4)) {
                    this._reportInvalidToken(var1.substring(0, var2), "'null', 'true', 'false' or NaN");
                }
            }
        }
    }

    protected byte[] _decodeBase64(Base64Variant var1) {
        ByteArrayBuilder var2 = this._getByteArrayBuilder();

        while (true) {
            if (this._inputPtr >= this._inputEnd) {
                this.loadMoreGuaranteed();
            }

            char var3 = this._inputBuffer[this._inputPtr++];
            if (var3 > ' ') {
                int var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    if (var3 == '"') {
                        return var2.toByteArray();
                    }

                    var4 = this._decodeBase64Escape(var1, var3, 0);
                    if (var4 < 0) {
                        continue;
                    }
                }

                int var5 = var4;
                if (this._inputPtr >= this._inputEnd) {
                    this.loadMoreGuaranteed();
                }

                var3 = this._inputBuffer[this._inputPtr++];
                var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    var4 = this._decodeBase64Escape(var1, var3, 1);
                }

                var5 = var5 << 6 | var4;
                if (this._inputPtr >= this._inputEnd) {
                    this.loadMoreGuaranteed();
                }

                var3 = this._inputBuffer[this._inputPtr++];
                var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    if (var4 != -2) {
                        if (var3 == '"' && !var1.usesPadding()) {
                            var5 >>= 4;
                            var2.append(var5);
                            return var2.toByteArray();
                        }

                        var4 = this._decodeBase64Escape(var1, var3, 2);
                    }

                    if (var4 == -2) {
                        if (this._inputPtr >= this._inputEnd) {
                            this.loadMoreGuaranteed();
                        }

                        var3 = this._inputBuffer[this._inputPtr++];
                        if (!var1.usesPaddingChar(var3)) {
                            throw this.reportInvalidBase64Char(var1, var3, 3, "expected padding character '" + var1.getPaddingChar() + "'");
                        }

                        var5 >>= 4;
                        var2.append(var5);
                        continue;
                    }
                }

                var5 = var5 << 6 | var4;
                if (this._inputPtr >= this._inputEnd) {
                    this.loadMoreGuaranteed();
                }

                var3 = this._inputBuffer[this._inputPtr++];
                var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    if (var4 != -2) {
                        if (var3 == '"' && !var1.usesPadding()) {
                            var5 >>= 2;
                            var2.appendTwoBytes(var5);
                            return var2.toByteArray();
                        }

                        var4 = this._decodeBase64Escape(var1, var3, 3);
                    }

                    if (var4 == -2) {
                        var5 >>= 2;
                        var2.appendTwoBytes(var5);
                        continue;
                    }
                }

                var5 = var5 << 6 | var4;
                var2.appendThreeBytes(var5);
            }
        }
    }

    protected void _reportInvalidToken(String var1, String var2) {
        StringBuilder var3 = new StringBuilder(var1);

        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            char var4 = this._inputBuffer[this._inputPtr];
            if (!Character.isJavaIdentifierPart(var4)) {
                break;
            }

            this._inputPtr++;
            var3.append(var4);
        }

        this._reportError("Unrecognized token '" + var3.toString() + "': was expecting ");
    }
}


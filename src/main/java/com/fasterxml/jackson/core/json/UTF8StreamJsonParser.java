package com.fasterxml.jackson.core.json;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.base.ParserBase;
import com.fasterxml.jackson.core.io.CharTypes;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.sym.BytesToNameCanonicalizer;
import com.fasterxml.jackson.core.sym.Name;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class UTF8StreamJsonParser extends ParserBase {
    static final byte BYTE_LF = 10;
    private static final int[] sInputCodesUtf8 = CharTypes.getInputCodeUtf8();
    private static final int[] sInputCodesLatin1 = CharTypes.getInputCodeLatin1();
    protected ObjectCodec _objectCodec;
    protected final BytesToNameCanonicalizer _symbols;
    protected int[] _quadBuffer = new int[16];
    protected boolean _tokenIncomplete = false;
    private int _quad1;
    protected InputStream _inputStream;
    protected byte[] _inputBuffer;
    protected boolean _bufferRecyclable;

    public UTF8StreamJsonParser(
        IOContext var1, int var2, InputStream var3, ObjectCodec var4, BytesToNameCanonicalizer var5, byte[] var6, int var7, int var8, boolean var9
    ) {
        super(var1, var2);
        this._inputStream = var3;
        this._objectCodec = var4;
        this._symbols = var5;
        this._inputBuffer = var6;
        this._inputPtr = var7;
        this._inputEnd = var8;
        this._bufferRecyclable = var9;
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
    public Version version() {
        return CoreVersion.instance.version();
    }

    @Override
    public int releaseBuffered(OutputStream var1) {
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
        return this._inputStream;
    }

    @Override
    protected final boolean loadMore() {
        this._currInputProcessed = this._currInputProcessed + this._inputEnd;
        this._currInputRowStart = this._currInputRowStart - this._inputEnd;
        if (this._inputStream != null) {
            int var1 = this._inputStream.read(this._inputBuffer, 0, this._inputBuffer.length);
            if (var1 > 0) {
                this._inputPtr = 0;
                this._inputEnd = var1;
                return true;
            }

            this._closeInput();
            if (var1 == 0) {
                throw new IOException("InputStream.read() returned 0 characters when trying to read " + this._inputBuffer.length + " bytes");
            }
        }

        return false;
    }

    protected final boolean _loadToHaveAtLeast(int var1) {
        if (this._inputStream == null) {
            return false;
        }

        int var2 = this._inputEnd - this._inputPtr;
        if (var2 > 0 && this._inputPtr > 0) {
            this._currInputProcessed = this._currInputProcessed + this._inputPtr;
            this._currInputRowStart = this._currInputRowStart - this._inputPtr;
            System.arraycopy(this._inputBuffer, this._inputPtr, this._inputBuffer, 0, var2);
            this._inputEnd = var2;
        } else {
            this._inputEnd = 0;
        }

        this._inputPtr = 0;

        while (this._inputEnd < var1) {
            int var3 = this._inputStream.read(this._inputBuffer, this._inputEnd, this._inputBuffer.length - this._inputEnd);
            if (var3 < 1) {
                this._closeInput();
                if (var3 == 0) {
                    throw new IOException("InputStream.read() returned 0 characters when trying to read " + var2 + " bytes");
                }

                return false;
            }

            this._inputEnd += var3;
        }

        return true;
    }

    @Override
    protected void _closeInput() {
        if (this._inputStream != null) {
            if (this._ioContext.isResourceManaged() || this.isEnabled(JsonParser$Feature.AUTO_CLOSE_SOURCE)) {
                this._inputStream.close();
            }

            this._inputStream = null;
        }
    }

    @Override
    protected void _releaseBuffers() {
        super._releaseBuffers();
        if (this._bufferRecyclable) {
            byte[] var1 = this._inputBuffer;
            if (var1 != null) {
                this._inputBuffer = null;
                this._ioContext.releaseReadIOBuffer(var1);
            }
        }
    }

    @Override
    public String getText() {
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

            if (!this._parsingContext.inObject()) {
                return this._nextTokenNotInObject(var1);
            }

            Name var2 = this._parseFieldName(var1);
            this._parsingContext.setCurrentName(var2.getName());
            this._currToken = JsonToken.FIELD_NAME;
            var1 = this._skipWS();
            if (var1 != 58) {
                this._reportUnexpectedChar(var1, "was expecting a colon to separate field name and value");
            }

            var1 = this._skipWS();
            if (var1 == 34) {
                this._tokenIncomplete = true;
                this._nextToken = JsonToken.VALUE_STRING;
                return this._currToken;
            }

            JsonToken var3;
            switch (var1) {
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
                    var3 = this.parseNumberText(var1);
                    break;
                case 91:
                    var3 = JsonToken.START_ARRAY;
                    break;
                case 93:
                case 125:
                    this._reportUnexpectedChar(var1, "expected a value");
                case 116:
                    this._matchToken("true", 1);
                    var3 = JsonToken.VALUE_TRUE;
                    break;
                case 102:
                    this._matchToken("false", 1);
                    var3 = JsonToken.VALUE_FALSE;
                    break;
                case 110:
                    this._matchToken("null", 1);
                    var3 = JsonToken.VALUE_NULL;
                    break;
                case 123:
                    var3 = JsonToken.START_OBJECT;
                    break;
                default:
                    var3 = this._handleUnexpectedValue(var1);
            }

            this._nextToken = var3;
            return this._currToken;
        }
    }

    private final JsonToken _nextTokenNotInObject(int var1) {
        if (var1 == 34) {
            this._tokenIncomplete = true;
            return this._currToken = JsonToken.VALUE_STRING;
        }

        switch (var1) {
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
                return this._currToken = this.parseNumberText(var1);
            case 91:
                this._parsingContext = this._parsingContext.createChildArrayContext(this._tokenInputRow, this._tokenInputCol);
                return this._currToken = JsonToken.START_ARRAY;
            case 93:
            case 125:
                this._reportUnexpectedChar(var1, "expected a value");
            case 116:
                this._matchToken("true", 1);
                return this._currToken = JsonToken.VALUE_TRUE;
            case 102:
                this._matchToken("false", 1);
                return this._currToken = JsonToken.VALUE_FALSE;
            case 110:
                this._matchToken("null", 1);
                return this._currToken = JsonToken.VALUE_NULL;
            case 123:
                this._parsingContext = this._parsingContext.createChildObjectContext(this._tokenInputRow, this._tokenInputCol);
                return this._currToken = JsonToken.START_OBJECT;
            default:
                return this._currToken = this._handleUnexpectedValue(var1);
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
    public void close() {
        super.close();
        this._symbols.release();
    }

    @Override
    public boolean nextFieldName(SerializableString var1) {
        this._numTypesValid = 0;
        if (this._currToken == JsonToken.FIELD_NAME) {
            this._nextAfterName();
            return false;
        }

        if (this._tokenIncomplete) {
            this._skipString();
        }

        int var2 = this._skipWSOrEnd();
        if (var2 < 0) {
            this.close();
            this._currToken = null;
            return false;
        }

        this._tokenInputTotal = this._currInputProcessed + this._inputPtr - 1L;
        this._tokenInputRow = this._currInputRow;
        this._tokenInputCol = this._inputPtr - this._currInputRowStart - 1;
        this._binaryValue = null;
        if (var2 == 93) {
            if (!this._parsingContext.inArray()) {
                this._reportMismatchedEndMarker(var2, '}');
            }

            this._parsingContext = this._parsingContext.getParent();
            this._currToken = JsonToken.END_ARRAY;
            return false;
        } else if (var2 == 125) {
            if (!this._parsingContext.inObject()) {
                this._reportMismatchedEndMarker(var2, ']');
            }

            this._parsingContext = this._parsingContext.getParent();
            this._currToken = JsonToken.END_OBJECT;
            return false;
        } else {
            if (this._parsingContext.expectComma()) {
                if (var2 != 44) {
                    this._reportUnexpectedChar(var2, "was expecting comma to separate " + this._parsingContext.getTypeDesc() + " entries");
                }

                var2 = this._skipWS();
            }

            if (!this._parsingContext.inObject()) {
                this._nextTokenNotInObject(var2);
                return false;
            }

            if (var2 == 34) {
                byte[] var3 = var1.asQuotedUTF8();
                int var4 = var3.length;
                if (this._inputPtr + var4 < this._inputEnd) {
                    int var5 = this._inputPtr + var4;
                    if (this._inputBuffer[var5] == 34) {
                        int var6 = 0;
                        int var7 = this._inputPtr;

                        while (true) {
                            if (var6 == var4) {
                                this._inputPtr = var5 + 1;
                                this._parsingContext.setCurrentName(var1.getValue());
                                this._currToken = JsonToken.FIELD_NAME;
                                this._isNextTokenNameYes();
                                return true;
                            }

                            if (var3[var6] != this._inputBuffer[var7 + var6]) {
                                break;
                            }

                            var6++;
                        }
                    }
                }
            }

            this._isNextTokenNameNo(var2);
            return false;
        }
    }

    private final void _isNextTokenNameYes() {
        int var1;
        if (this._inputPtr < this._inputEnd && this._inputBuffer[this._inputPtr] == 58) {
            this._inputPtr++;
            byte var2 = this._inputBuffer[this._inputPtr++];
            if (var2 == 34) {
                this._tokenIncomplete = true;
                this._nextToken = JsonToken.VALUE_STRING;
                return;
            }

            if (var2 == 123) {
                this._nextToken = JsonToken.START_OBJECT;
                return;
            }

            if (var2 == 91) {
                this._nextToken = JsonToken.START_ARRAY;
                return;
            }

            var1 = var2 & 255;
            if (var1 <= 32 || var1 == 47) {
                this._inputPtr--;
                var1 = this._skipWS();
            }
        } else {
            var1 = this._skipColon();
        }

        switch (var1) {
            case 34:
                this._tokenIncomplete = true;
                this._nextToken = JsonToken.VALUE_STRING;
                return;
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
                this._nextToken = this.parseNumberText(var1);
                return;
            case 91:
                this._nextToken = JsonToken.START_ARRAY;
                return;
            case 93:
            case 125:
                this._reportUnexpectedChar(var1, "expected a value");
            case 116:
                this._matchToken("true", 1);
                this._nextToken = JsonToken.VALUE_TRUE;
                return;
            case 102:
                this._matchToken("false", 1);
                this._nextToken = JsonToken.VALUE_FALSE;
                return;
            case 110:
                this._matchToken("null", 1);
                this._nextToken = JsonToken.VALUE_NULL;
                return;
            case 123:
                this._nextToken = JsonToken.START_OBJECT;
                return;
            default:
                this._nextToken = this._handleUnexpectedValue(var1);
        }
    }

    private final void _isNextTokenNameNo(int var1) {
        Name var2 = this._parseFieldName(var1);
        this._parsingContext.setCurrentName(var2.getName());
        this._currToken = JsonToken.FIELD_NAME;
        var1 = this._skipWS();
        if (var1 != 58) {
            this._reportUnexpectedChar(var1, "was expecting a colon to separate field name and value");
        }

        var1 = this._skipWS();
        if (var1 == 34) {
            this._tokenIncomplete = true;
            this._nextToken = JsonToken.VALUE_STRING;
        } else {
            JsonToken var3;
            switch (var1) {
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
                    var3 = this.parseNumberText(var1);
                    break;
                case 91:
                    var3 = JsonToken.START_ARRAY;
                    break;
                case 93:
                case 125:
                    this._reportUnexpectedChar(var1, "expected a value");
                case 116:
                    this._matchToken("true", 1);
                    var3 = JsonToken.VALUE_TRUE;
                    break;
                case 102:
                    this._matchToken("false", 1);
                    var3 = JsonToken.VALUE_FALSE;
                    break;
                case 110:
                    this._matchToken("null", 1);
                    var3 = JsonToken.VALUE_NULL;
                    break;
                case 123:
                    var3 = JsonToken.START_OBJECT;
                    break;
                default:
                    var3 = this._handleUnexpectedValue(var1);
            }

            this._nextToken = var3;
        }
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

    protected final JsonToken parseNumberText(int var1) {
        char[] var2 = this._textBuffer.emptyAndGetCurrentSegment();
        int var3 = 0;
        boolean var4 = var1 == 45;
        if (var4) {
            var2[var3++] = '-';
            if (this._inputPtr >= this._inputEnd) {
                this.loadMoreGuaranteed();
            }

            var1 = this._inputBuffer[this._inputPtr++] & 255;
            if (var1 < 48 || var1 > 57) {
                return this._handleInvalidNumberStart(var1, true);
            }
        }

        if (var1 == 48) {
            var1 = this._verifyNoLeadingZeroes();
        }

        var2[var3++] = (char)var1;
        int var5 = 1;
        int var6 = this._inputPtr + var2.length;
        if (var6 > this._inputEnd) {
            var6 = this._inputEnd;
        }

        while (this._inputPtr < var6) {
            var1 = this._inputBuffer[this._inputPtr++] & 255;
            if (var1 < 48 || var1 > 57) {
                if (var1 != 46 && var1 != 101 && var1 != 69) {
                    this._inputPtr--;
                    this._textBuffer.setCurrentLength(var3);
                    return this.resetInt(var4, var5);
                }

                return this._parseFloatText(var2, var3, var1, var4, var5);
            }

            var5++;
            var2[var3++] = (char)var1;
        }

        return this._parserNumber2(var2, var3, var4, var5);
    }

    private final JsonToken _parserNumber2(char[] var1, int var2, boolean var3, int var4) {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            int var5 = this._inputBuffer[this._inputPtr++] & 255;
            if (var5 > 57 || var5 < 48) {
                if (var5 != 46 && var5 != 101 && var5 != 69) {
                    this._inputPtr--;
                    this._textBuffer.setCurrentLength(var2);
                    return this.resetInt(var3, var4);
                }

                return this._parseFloatText(var1, var2, var5, var3, var4);
            }

            if (var2 >= var1.length) {
                var1 = this._textBuffer.finishCurrentSegment();
                var2 = 0;
            }

            var1[var2++] = (char)var5;
            var4++;
        }

        this._textBuffer.setCurrentLength(var2);
        return this.resetInt(var3, var4);
    }

    private final int _verifyNoLeadingZeroes() {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            return 48;
        }

        int var1 = this._inputBuffer[this._inputPtr] & 255;
        if (var1 >= 48 && var1 <= 57) {
            if (!this.isEnabled(JsonParser$Feature.ALLOW_NUMERIC_LEADING_ZEROS)) {
                this.reportInvalidNumber("Leading zeroes not allowed");
            }

            this._inputPtr++;
            if (var1 == 48) {
                while (this._inputPtr < this._inputEnd || this.loadMore()) {
                    var1 = this._inputBuffer[this._inputPtr] & 255;
                    if (var1 < 48 || var1 > 57) {
                        return 48;
                    }

                    this._inputPtr++;
                    if (var1 != 48) {
                        break;
                    }
                }
            }

            return var1;
        } else {
            return 48;
        }
    }

    private final JsonToken _parseFloatText(char[] var1, int var2, int var3, boolean var4, int var5) {
        int var6 = 0;
        boolean var7 = false;
        if (var3 == 46) {
            var1[var2++] = (char)var3;

            while (true) {
                if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                    var7 = true;
                    break;
                }

                var3 = this._inputBuffer[this._inputPtr++] & 255;
                if (var3 < 48 || var3 > 57) {
                    break;
                }

                var6++;
                if (var2 >= var1.length) {
                    var1 = this._textBuffer.finishCurrentSegment();
                    var2 = 0;
                }

                var1[var2++] = (char)var3;
            }

            if (var6 == 0) {
                this.reportUnexpectedNumberChar(var3, "Decimal point not followed by a digit");
            }
        }

        int var8 = 0;
        if (var3 == 101 || var3 == 69) {
            if (var2 >= var1.length) {
                var1 = this._textBuffer.finishCurrentSegment();
                var2 = 0;
            }

            var1[var2++] = (char)var3;
            if (this._inputPtr >= this._inputEnd) {
                this.loadMoreGuaranteed();
            }

            var3 = this._inputBuffer[this._inputPtr++] & 255;
            if (var3 == 45 || var3 == 43) {
                if (var2 >= var1.length) {
                    var1 = this._textBuffer.finishCurrentSegment();
                    var2 = 0;
                }

                var1[var2++] = (char)var3;
                if (this._inputPtr >= this._inputEnd) {
                    this.loadMoreGuaranteed();
                }

                var3 = this._inputBuffer[this._inputPtr++] & 255;
            }

            while (var3 <= 57 && var3 >= 48) {
                var8++;
                if (var2 >= var1.length) {
                    var1 = this._textBuffer.finishCurrentSegment();
                    var2 = 0;
                }

                var1[var2++] = (char)var3;
                if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                    var7 = true;
                    break;
                }

                var3 = this._inputBuffer[this._inputPtr++] & 255;
            }

            if (var8 == 0) {
                this.reportUnexpectedNumberChar(var3, "Exponent indicator not followed by a digit");
            }
        }

        if (!var7) {
            this._inputPtr--;
        }

        this._textBuffer.setCurrentLength(var2);
        return this.resetFloat(var4, var5, var6, var8);
    }

    protected final Name _parseFieldName(int var1) {
        if (var1 != 34) {
            return this._handleUnusualFieldName(var1);
        }

        if (this._inputPtr + 9 > this._inputEnd) {
            return this.slowParseFieldName();
        }

        byte[] var2 = this._inputBuffer;
        int[] var3 = sInputCodesLatin1;
        int var4 = var2[this._inputPtr++] & 255;
        if (var3[var4] == 0) {
            var1 = var2[this._inputPtr++] & 255;
            if (var3[var1] == 0) {
                var4 = var4 << 8 | var1;
                var1 = var2[this._inputPtr++] & 255;
                if (var3[var1] == 0) {
                    var4 = var4 << 8 | var1;
                    var1 = var2[this._inputPtr++] & 255;
                    if (var3[var1] == 0) {
                        var4 = var4 << 8 | var1;
                        var1 = var2[this._inputPtr++] & 255;
                        if (var3[var1] == 0) {
                            this._quad1 = var4;
                            return this.parseMediumFieldName(var1, var3);
                        } else {
                            return var1 == 34 ? this.findName(var4, 4) : this.parseFieldName(var4, var1, 4);
                        }
                    } else {
                        return var1 == 34 ? this.findName(var4, 3) : this.parseFieldName(var4, var1, 3);
                    }
                } else {
                    return var1 == 34 ? this.findName(var4, 2) : this.parseFieldName(var4, var1, 2);
                }
            } else {
                return var1 == 34 ? this.findName(var4, 1) : this.parseFieldName(var4, var1, 1);
            }
        } else {
            return var4 == 34 ? BytesToNameCanonicalizer.getEmptyName() : this.parseFieldName(0, var4, 0);
        }
    }

    protected final Name parseMediumFieldName(int var1, int[] var2) {
        int var3 = this._inputBuffer[this._inputPtr++] & 255;
        if (var2[var3] != 0) {
            return var3 == 34 ? this.findName(this._quad1, var1, 1) : this.parseFieldName(this._quad1, var1, var3, 1);
        }

        var1 = var1 << 8 | var3;
        var3 = this._inputBuffer[this._inputPtr++] & 255;
        if (var2[var3] != 0) {
            return var3 == 34 ? this.findName(this._quad1, var1, 2) : this.parseFieldName(this._quad1, var1, var3, 2);
        }

        var1 = var1 << 8 | var3;
        var3 = this._inputBuffer[this._inputPtr++] & 255;
        if (var2[var3] != 0) {
            return var3 == 34 ? this.findName(this._quad1, var1, 3) : this.parseFieldName(this._quad1, var1, var3, 3);
        }

        var1 = var1 << 8 | var3;
        var3 = this._inputBuffer[this._inputPtr++] & 255;
        if (var2[var3] != 0) {
            return var3 == 34 ? this.findName(this._quad1, var1, 4) : this.parseFieldName(this._quad1, var1, var3, 4);
        }

        this._quadBuffer[0] = this._quad1;
        this._quadBuffer[1] = var1;
        return this.parseLongFieldName(var3);
    }

    protected Name parseLongFieldName(int var1) {
        int[] var2 = sInputCodesLatin1;
        int var3 = 2;

        while (this._inputEnd - this._inputPtr >= 4) {
            int var4 = this._inputBuffer[this._inputPtr++] & 255;
            if (var2[var4] != 0) {
                if (var4 == 34) {
                    return this.findName(this._quadBuffer, var3, var1, 1);
                }

                return this.parseEscapedFieldName(this._quadBuffer, var3, var1, var4, 1);
            }

            var1 = var1 << 8 | var4;
            var4 = this._inputBuffer[this._inputPtr++] & 255;
            if (var2[var4] != 0) {
                if (var4 == 34) {
                    return this.findName(this._quadBuffer, var3, var1, 2);
                }

                return this.parseEscapedFieldName(this._quadBuffer, var3, var1, var4, 2);
            }

            var1 = var1 << 8 | var4;
            var4 = this._inputBuffer[this._inputPtr++] & 255;
            if (var2[var4] != 0) {
                if (var4 == 34) {
                    return this.findName(this._quadBuffer, var3, var1, 3);
                }

                return this.parseEscapedFieldName(this._quadBuffer, var3, var1, var4, 3);
            }

            var1 = var1 << 8 | var4;
            var4 = this._inputBuffer[this._inputPtr++] & 255;
            if (var2[var4] != 0) {
                if (var4 == 34) {
                    return this.findName(this._quadBuffer, var3, var1, 4);
                }

                return this.parseEscapedFieldName(this._quadBuffer, var3, var1, var4, 4);
            }

            if (var3 >= this._quadBuffer.length) {
                this._quadBuffer = growArrayBy(this._quadBuffer, var3);
            }

            this._quadBuffer[var3++] = var1;
            var1 = var4;
        }

        return this.parseEscapedFieldName(this._quadBuffer, var3, 0, var1, 0);
    }

    protected Name slowParseFieldName() {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(": was expecting closing '\"' for name");
        }

        int var1 = this._inputBuffer[this._inputPtr++] & 255;
        return var1 == 34 ? BytesToNameCanonicalizer.getEmptyName() : this.parseEscapedFieldName(this._quadBuffer, 0, 0, var1, 0);
    }

    private final Name parseFieldName(int var1, int var2, int var3) {
        return this.parseEscapedFieldName(this._quadBuffer, 0, var1, var2, var3);
    }

    private final Name parseFieldName(int var1, int var2, int var3, int var4) {
        this._quadBuffer[0] = var1;
        return this.parseEscapedFieldName(this._quadBuffer, 1, var2, var3, var4);
    }

    protected Name parseEscapedFieldName(int[] var1, int var2, int var3, int var4, int var5) {
        int[] var6 = sInputCodesLatin1;

        while (true) {
            if (var6[var4] != 0) {
                if (var4 == 34) {
                    if (var5 > 0) {
                        if (var2 >= var1.length) {
                            this._quadBuffer = var1 = growArrayBy(var1, var1.length);
                        }

                        var1[var2++] = var3;
                    }

                    Name var7 = this._symbols.findName(var1, var2);
                    if (var7 == null) {
                        var7 = this.addName(var1, var2, var5);
                    }

                    return var7;
                }

                if (var4 != 92) {
                    this._throwUnquotedSpace(var4, "name");
                } else {
                    var4 = this._decodeEscaped();
                }

                if (var4 > 127) {
                    if (var5 >= 4) {
                        if (var2 >= var1.length) {
                            this._quadBuffer = var1 = growArrayBy(var1, var1.length);
                        }

                        var1[var2++] = var3;
                        var3 = 0;
                        var5 = 0;
                    }

                    if (var4 < 2048) {
                        var3 = var3 << 8 | 192 | var4 >> 6;
                        var5++;
                    } else {
                        var3 = var3 << 8 | 224 | var4 >> 12;
                        if (++var5 >= 4) {
                            if (var2 >= var1.length) {
                                this._quadBuffer = var1 = growArrayBy(var1, var1.length);
                            }

                            var1[var2++] = var3;
                            var3 = 0;
                            var5 = 0;
                        }

                        var3 = var3 << 8 | 128 | var4 >> 6 & 63;
                        var5++;
                    }

                    var4 = 128 | var4 & 63;
                }
            }

            if (var5 < 4) {
                var5++;
                var3 = var3 << 8 | var4;
            } else {
                if (var2 >= var1.length) {
                    this._quadBuffer = var1 = growArrayBy(var1, var1.length);
                }

                var1[var2++] = var3;
                var3 = var4;
                var5 = 1;
            }

            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(" in field name");
            }

            var4 = this._inputBuffer[this._inputPtr++] & 255;
        }
    }

    protected final Name _handleUnusualFieldName(int var1) {
        if (var1 == 39 && this.isEnabled(JsonParser$Feature.ALLOW_SINGLE_QUOTES)) {
            return this._parseApostropheFieldName();
        }

        if (!this.isEnabled(JsonParser$Feature.ALLOW_UNQUOTED_FIELD_NAMES)) {
            this._reportUnexpectedChar(var1, "was expecting double-quote to start field name");
        }

        int[] var2 = CharTypes.getInputCodeUtf8JsNames();
        if (var2[var1] != 0) {
            this._reportUnexpectedChar(var1, "was expecting either valid name character (for unquoted name) or double-quote (for quoted) to start field name");
        }

        int[] var3 = this._quadBuffer;
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;

        while (true) {
            if (var6 < 4) {
                var6++;
                var5 = var5 << 8 | var1;
            } else {
                if (var4 >= var3.length) {
                    this._quadBuffer = var3 = growArrayBy(var3, var3.length);
                }

                var3[var4++] = var5;
                var5 = var1;
                var6 = 1;
            }

            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(" in field name");
            }

            var1 = this._inputBuffer[this._inputPtr] & 255;
            if (var2[var1] != 0) {
                if (var6 > 0) {
                    if (var4 >= var3.length) {
                        this._quadBuffer = var3 = growArrayBy(var3, var3.length);
                    }

                    var3[var4++] = var5;
                }

                Name var7 = this._symbols.findName(var3, var4);
                if (var7 == null) {
                    var7 = this.addName(var3, var4, var6);
                }

                return var7;
            }

            this._inputPtr++;
        }
    }

    protected final Name _parseApostropheFieldName() {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(": was expecting closing ''' for name");
        }

        int var1 = this._inputBuffer[this._inputPtr++] & 255;
        if (var1 == 39) {
            return BytesToNameCanonicalizer.getEmptyName();
        }

        int[] var2 = this._quadBuffer;
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;
        int[] var6 = sInputCodesLatin1;

        while (var1 != 39) {
            if (var1 != 34 && var6[var1] != 0) {
                if (var1 != 92) {
                    this._throwUnquotedSpace(var1, "name");
                } else {
                    var1 = this._decodeEscaped();
                }

                if (var1 > 127) {
                    if (var5 >= 4) {
                        if (var3 >= var2.length) {
                            this._quadBuffer = var2 = growArrayBy(var2, var2.length);
                        }

                        var2[var3++] = var4;
                        var4 = 0;
                        var5 = 0;
                    }

                    if (var1 < 2048) {
                        var4 = var4 << 8 | 192 | var1 >> 6;
                        var5++;
                    } else {
                        var4 = var4 << 8 | 224 | var1 >> 12;
                        if (++var5 >= 4) {
                            if (var3 >= var2.length) {
                                this._quadBuffer = var2 = growArrayBy(var2, var2.length);
                            }

                            var2[var3++] = var4;
                            var4 = 0;
                            var5 = 0;
                        }

                        var4 = var4 << 8 | 128 | var1 >> 6 & 63;
                        var5++;
                    }

                    var1 = 128 | var1 & 63;
                }
            }

            if (var5 < 4) {
                var5++;
                var4 = var4 << 8 | var1;
            } else {
                if (var3 >= var2.length) {
                    this._quadBuffer = var2 = growArrayBy(var2, var2.length);
                }

                var2[var3++] = var4;
                var4 = var1;
                var5 = 1;
            }

            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(" in field name");
            }

            var1 = this._inputBuffer[this._inputPtr++] & 255;
        }

        if (var5 > 0) {
            if (var3 >= var2.length) {
                this._quadBuffer = var2 = growArrayBy(var2, var2.length);
            }

            var2[var3++] = var4;
        }

        Name var7 = this._symbols.findName(var2, var3);
        if (var7 == null) {
            var7 = this.addName(var2, var3, var5);
        }

        return var7;
    }

    private final Name findName(int var1, int var2) {
        Name var3 = this._symbols.findName(var1);
        if (var3 != null) {
            return var3;
        }

        this._quadBuffer[0] = var1;
        return this.addName(this._quadBuffer, 1, var2);
    }

    private final Name findName(int var1, int var2, int var3) {
        Name var4 = this._symbols.findName(var1, var2);
        if (var4 != null) {
            return var4;
        }

        this._quadBuffer[0] = var1;
        this._quadBuffer[1] = var2;
        return this.addName(this._quadBuffer, 2, var3);
    }

    private final Name findName(int[] var1, int var2, int var3, int var4) {
        if (var2 >= var1.length) {
            this._quadBuffer = var1 = growArrayBy(var1, var1.length);
        }

        var1[var2++] = var3;
        Name var5 = this._symbols.findName(var1, var2);
        return var5 == null ? this.addName(var1, var2, var4) : var5;
    }

    private final Name addName(int[] var1, int var2, int var3) {
        int var4 = (var2 << 2) - 4 + var3;
        int var5;
        if (var3 < 4) {
            var5 = var1[var2 - 1];
            var1[var2 - 1] = var5 << (4 - var3 << 3);
        } else {
            var5 = 0;
        }

        char[] var6 = this._textBuffer.emptyAndGetCurrentSegment();
        int var7 = 0;
        int var8 = 0;

        while (var8 < var4) {
            int var9 = var1[var8 >> 2];
            int var10 = var8 & 3;
            var9 = var9 >> (3 - var10 << 3) & 0xFF;
            var8++;
            if (var9 > 127) {
                byte var11;
                if ((var9 & 224) == 192) {
                    var9 &= 31;
                    var11 = 1;
                } else if ((var9 & 240) == 224) {
                    var9 &= 15;
                    var11 = 2;
                } else if ((var9 & 248) == 240) {
                    var9 &= 7;
                    var11 = 3;
                } else {
                    this._reportInvalidInitial(var9);
                    var9 = 1;
                    var11 = 1;
                }

                if (var8 + var11 > var4) {
                    this._reportInvalidEOF(" in field name");
                }

                int var12 = var1[var8 >> 2];
                var10 = var8 & 3;
                var12 >>= 3 - var10 << 3;
                var8++;
                if ((var12 & 192) != 128) {
                    this._reportInvalidOther(var12);
                }

                var9 = var9 << 6 | var12 & 63;
                if (var11 > 1) {
                    var12 = var1[var8 >> 2];
                    var10 = var8 & 3;
                    var12 >>= 3 - var10 << 3;
                    var8++;
                    if ((var12 & 192) != 128) {
                        this._reportInvalidOther(var12);
                    }

                    var9 = var9 << 6 | var12 & 63;
                    if (var11 > 2) {
                        var12 = var1[var8 >> 2];
                        var10 = var8 & 3;
                        var12 >>= 3 - var10 << 3;
                        var8++;
                        if ((var12 & 192) != 128) {
                            this._reportInvalidOther(var12 & 0xFF);
                        }

                        var9 = var9 << 6 | var12 & 63;
                    }
                }

                if (var11 > 2) {
                    var9 -= 65536;
                    if (var7 >= var6.length) {
                        var6 = this._textBuffer.expandCurrentSegment();
                    }

                    var6[var7++] = (char)(55296 + (var9 >> 10));
                    var9 = 56320 | var9 & 1023;
                }
            }

            if (var7 >= var6.length) {
                var6 = this._textBuffer.expandCurrentSegment();
            }

            var6[var7++] = (char)var9;
        }

        String var13 = new String(var6, 0, var7);
        if (var3 < 4) {
            var1[var2 - 1] = var5;
        }

        return this._symbols.addName(var13, var1, var2);
    }

    @Override
    protected void _finishString() {
        int var1 = this._inputPtr;
        if (var1 >= this._inputEnd) {
            this.loadMoreGuaranteed();
            var1 = this._inputPtr;
        }

        int var2 = 0;
        char[] var3 = this._textBuffer.emptyAndGetCurrentSegment();
        int[] var4 = sInputCodesUtf8;
        int var5 = Math.min(this._inputEnd, var1 + var3.length);
        byte[] var6 = this._inputBuffer;

        while (var1 < var5) {
            int var7 = var6[var1] & 255;
            if (var4[var7] != 0) {
                if (var7 == 34) {
                    this._inputPtr = var1 + 1;
                    this._textBuffer.setCurrentLength(var2);
                    return;
                }
                break;
            }

            var1++;
            var3[var2++] = (char)var7;
        }

        this._inputPtr = var1;
        this._finishString2(var3, var2);
    }

    private final void _finishString2(char[] var1, int var2) {
        int[] var4 = sInputCodesUtf8;
        byte[] var5 = this._inputBuffer;

        label56:
        while (true) {
            int var6 = this._inputPtr;
            if (var6 >= this._inputEnd) {
                this.loadMoreGuaranteed();
                var6 = this._inputPtr;
            }

            if (var2 >= var1.length) {
                var1 = this._textBuffer.finishCurrentSegment();
                var2 = 0;
            }

            int var7 = Math.min(this._inputEnd, var6 + (var1.length - var2));

            while (var6 < var7) {
                int var3 = var5[var6++] & 255;
                if (var4[var3] != 0) {
                    this._inputPtr = var6;
                    if (var3 == 34) {
                        this._textBuffer.setCurrentLength(var2);
                        return;
                    }

                    switch (var4[var3]) {
                        case 1:
                            var3 = this._decodeEscaped();
                            break;
                        case 2:
                            var3 = this._decodeUtf8_2(var3);
                            break;
                        case 3:
                            if (this._inputEnd - this._inputPtr >= 2) {
                                var3 = this._decodeUtf8_3fast(var3);
                            } else {
                                var3 = this._decodeUtf8_3(var3);
                            }
                            break;
                        case 4:
                            var3 = this._decodeUtf8_4(var3);
                            var1[var2++] = (char)(55296 | var3 >> 10);
                            if (var2 >= var1.length) {
                                var1 = this._textBuffer.finishCurrentSegment();
                                var2 = 0;
                            }

                            var3 = 56320 | var3 & 1023;
                            break;
                        default:
                            if (var3 < 32) {
                                this._throwUnquotedSpace(var3, "string value");
                            } else {
                                this._reportInvalidChar(var3);
                            }
                    }

                    if (var2 >= var1.length) {
                        var1 = this._textBuffer.finishCurrentSegment();
                        var2 = 0;
                    }

                    var1[var2++] = (char)var3;
                    continue label56;
                }

                var1[var2++] = (char)var3;
            }

            this._inputPtr = var6;
        }
    }

    protected void _skipString() {
        this._tokenIncomplete = false;
        int[] var1 = sInputCodesUtf8;
        byte[] var2 = this._inputBuffer;

        label36:
        while (true) {
            int var4 = this._inputPtr;
            int var5 = this._inputEnd;
            if (var4 >= var5) {
                this.loadMoreGuaranteed();
                var4 = this._inputPtr;
                var5 = this._inputEnd;
            }

            while (var4 < var5) {
                int var3 = var2[var4++] & 255;
                if (var1[var3] != 0) {
                    this._inputPtr = var4;
                    if (var3 == 34) {
                        return;
                    }

                    switch (var1[var3]) {
                        case 1:
                            this._decodeEscaped();
                            continue label36;
                        case 2:
                            this._skipUtf8_2(var3);
                            continue label36;
                        case 3:
                            this._skipUtf8_3(var3);
                            continue label36;
                        case 4:
                            this._skipUtf8_4(var3);
                            continue label36;
                        default:
                            if (var3 < 32) {
                                this._throwUnquotedSpace(var3, "string value");
                            } else {
                                this._reportInvalidChar(var3);
                            }
                            continue label36;
                    }
                }
            }

            this._inputPtr = var4;
        }
    }

    protected JsonToken _handleUnexpectedValue(int var1) {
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

                return this._handleInvalidNumberStart(this._inputBuffer[this._inputPtr++] & 255, false);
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

    protected JsonToken _handleApostropheValue() {
        int var1 = 0;
        int var2 = 0;
        char[] var3 = this._textBuffer.emptyAndGetCurrentSegment();
        int[] var4 = sInputCodesUtf8;
        byte[] var5 = this._inputBuffer;

        while (true) {
            if (this._inputPtr >= this._inputEnd) {
                this.loadMoreGuaranteed();
            }

            if (var2 >= var3.length) {
                var3 = this._textBuffer.finishCurrentSegment();
                var2 = 0;
            }

            int var6 = this._inputEnd;
            int var7 = this._inputPtr + (var3.length - var2);
            if (var7 < var6) {
                var6 = var7;
            }

            while (this._inputPtr < var6) {
                var1 = var5[this._inputPtr++] & 255;
                if (var1 == 39 || var4[var1] != 0) {
                    if (var1 == 39) {
                        this._textBuffer.setCurrentLength(var2);
                        return JsonToken.VALUE_STRING;
                    }

                    switch (var4[var1]) {
                        case 1:
                            if (var1 != 34) {
                                var1 = this._decodeEscaped();
                            }
                            break;
                        case 2:
                            var1 = this._decodeUtf8_2(var1);
                            break;
                        case 3:
                            if (this._inputEnd - this._inputPtr >= 2) {
                                var1 = this._decodeUtf8_3fast(var1);
                            } else {
                                var1 = this._decodeUtf8_3(var1);
                            }
                            break;
                        case 4:
                            var1 = this._decodeUtf8_4(var1);
                            var3[var2++] = (char)(55296 | var1 >> 10);
                            if (var2 >= var3.length) {
                                var3 = this._textBuffer.finishCurrentSegment();
                                var2 = 0;
                            }

                            var1 = 56320 | var1 & 1023;
                            break;
                        default:
                            if (var1 < 32) {
                                this._throwUnquotedSpace(var1, "string value");
                            }

                            this._reportInvalidChar(var1);
                    }

                    if (var2 >= var3.length) {
                        var3 = this._textBuffer.finishCurrentSegment();
                        var2 = 0;
                    }

                    var3[var2++] = (char)var1;
                    break;
                }

                var3[var2++] = (char)var1;
            }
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

    protected final void _matchToken(String var1, int var2) {
        int var3 = var1.length();

        do {
            if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                this._reportInvalidEOF(" in a value");
            }

            if (this._inputBuffer[this._inputPtr] != var1.charAt(var2)) {
                this._reportInvalidToken(var1.substring(0, var2), "'null', 'true', 'false' or NaN");
            }

            this._inputPtr++;
        } while (++var2 < var3);

        if (this._inputPtr < this._inputEnd || this.loadMore()) {
            int var4 = this._inputBuffer[this._inputPtr] & 255;
            if (var4 >= 48 && var4 != 93 && var4 != 125) {
                char var5 = (char)this._decodeCharForError(var4);
                if (Character.isJavaIdentifierPart(var5)) {
                    this._inputPtr++;
                    this._reportInvalidToken(var1.substring(0, var2), "'null', 'true', 'false' or NaN");
                }
            }
        }
    }

    protected void _reportInvalidToken(String var1, String var2) {
        StringBuilder var3 = new StringBuilder(var1);

        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            byte var4 = this._inputBuffer[this._inputPtr++];
            char var5 = (char)this._decodeCharForError(var4);
            if (!Character.isJavaIdentifierPart(var5)) {
                break;
            }

            var3.append(var5);
        }

        this._reportError("Unrecognized token '" + var3.toString() + "': was expecting " + var2);
    }

    private final int _skipWS() {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            int var1 = this._inputBuffer[this._inputPtr++] & 255;
            if (var1 > 32) {
                if (var1 != 47) {
                    return var1;
                }

                this._skipComment();
            } else if (var1 != 32) {
                if (var1 == 10) {
                    this._skipLF();
                } else if (var1 == 13) {
                    this._skipCR();
                } else if (var1 != 9) {
                    this._throwInvalidSpace(var1);
                }
            }
        }

        throw this._constructError("Unexpected end-of-input within/between " + this._parsingContext.getTypeDesc() + " entries");
    }

    private final int _skipWSOrEnd() {
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            int var1 = this._inputBuffer[this._inputPtr++] & 255;
            if (var1 > 32) {
                if (var1 != 47) {
                    return var1;
                }

                this._skipComment();
            } else if (var1 != 32) {
                if (var1 == 10) {
                    this._skipLF();
                } else if (var1 == 13) {
                    this._skipCR();
                } else if (var1 != 9) {
                    this._throwInvalidSpace(var1);
                }
            }
        }

        this._handleEOF();
        return -1;
    }

    private final int _skipColon() {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        int var1 = this._inputBuffer[this._inputPtr++];
        if (var1 == 58) {
            if (this._inputPtr < this._inputEnd) {
                var1 = this._inputBuffer[this._inputPtr] & 255;
                if (var1 > 32 && var1 != 47) {
                    this._inputPtr++;
                    return var1;
                }
            }
        } else {
            var1 &= 255;

            label63:
            while (true) {
                switch (var1) {
                    case 9:
                    case 13:
                    case 32:
                        this._skipCR();
                        break;
                    case 10:
                        this._skipLF();
                        break;
                    case 47:
                        this._skipComment();
                        break;
                    default:
                        if (var1 < 32) {
                            this._throwInvalidSpace(var1);
                        }

                        if (this._inputPtr >= this._inputEnd) {
                            this.loadMoreGuaranteed();
                        }

                        var1 = this._inputBuffer[this._inputPtr++] & 255;
                        if (var1 != 58) {
                            this._reportUnexpectedChar(var1, "was expecting a colon to separate field name and value");
                        }
                        break label63;
                }
            }
        }

        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            var1 = this._inputBuffer[this._inputPtr++] & 255;
            if (var1 > 32) {
                if (var1 != 47) {
                    return var1;
                }

                this._skipComment();
            } else if (var1 != 32) {
                if (var1 == 10) {
                    this._skipLF();
                } else if (var1 == 13) {
                    this._skipCR();
                } else if (var1 != 9) {
                    this._throwInvalidSpace(var1);
                }
            }
        }

        throw this._constructError("Unexpected end-of-input within/between " + this._parsingContext.getTypeDesc() + " entries");
    }

    private final void _skipComment() {
        if (!this.isEnabled(JsonParser$Feature.ALLOW_COMMENTS)) {
            this._reportUnexpectedChar(47, "maybe a (non-standard) comment? (not recognized as one since Feature 'ALLOW_COMMENTS' not enabled for parser)");
        }

        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(" in a comment");
        }

        int var1 = this._inputBuffer[this._inputPtr++] & 255;
        if (var1 == 47) {
            this._skipCppComment();
        } else if (var1 == 42) {
            this._skipCComment();
        } else {
            this._reportUnexpectedChar(var1, "was expecting either '*' or '/' for a comment");
        }
    }

    private final void _skipCComment() {
        int[] var1 = CharTypes.getInputCodeComment();

        label33:
        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            int var2 = this._inputBuffer[this._inputPtr++] & 255;
            int var3 = var1[var2];
            if (var3 != 0) {
                switch (var3) {
                    case 2:
                        this._skipUtf8_2(var2);
                        break;
                    case 3:
                        this._skipUtf8_3(var2);
                        break;
                    case 4:
                        this._skipUtf8_4(var2);
                        break;
                    case 10:
                        this._skipLF();
                        break;
                    case 13:
                        this._skipCR();
                        break;
                    case 42:
                        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                            break label33;
                        }

                        if (this._inputBuffer[this._inputPtr] == 47) {
                            this._inputPtr++;
                            return;
                        }
                        break;
                    default:
                        this._reportInvalidChar(var2);
                }
            }
        }

        this._reportInvalidEOF(" in a comment");
    }

    private final void _skipCppComment() {
        int[] var1 = CharTypes.getInputCodeComment();

        while (this._inputPtr < this._inputEnd || this.loadMore()) {
            int var2 = this._inputBuffer[this._inputPtr++] & 255;
            int var3 = var1[var2];
            if (var3 != 0) {
                switch (var3) {
                    case 2:
                        this._skipUtf8_2(var2);
                        break;
                    case 3:
                        this._skipUtf8_3(var2);
                        break;
                    case 4:
                        this._skipUtf8_4(var2);
                        break;
                    case 10:
                        this._skipLF();
                        return;
                    case 13:
                        this._skipCR();
                        return;
                    case 42:
                        break;
                    default:
                        this._reportInvalidChar(var2);
                }
            }
        }
    }

    @Override
    protected final char _decodeEscaped() {
        if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
            this._reportInvalidEOF(" in character escape sequence");
        }

        byte var1 = this._inputBuffer[this._inputPtr++];
        switch (var1) {
            case 34:
            case 47:
            case 92:
                return (char)var1;
            case 98:
                return '\b';
            case 102:
                return '\f';
            case 110:
                return '\n';
            case 114:
                return '\r';
            case 116:
                return '\t';
            case 117:
                int var2 = 0;

                for (int var3 = 0; var3 < 4; var3++) {
                    if (this._inputPtr >= this._inputEnd && !this.loadMore()) {
                        this._reportInvalidEOF(" in character escape sequence");
                    }

                    byte var4 = this._inputBuffer[this._inputPtr++];
                    int var5 = CharTypes.charToHex(var4);
                    if (var5 < 0) {
                        this._reportUnexpectedChar(var4, "expected a hex-digit for character escape sequence");
                    }

                    var2 = var2 << 4 | var5;
                }

                return (char)var2;
            default:
                return this._handleUnrecognizedCharacterEscape((char)this._decodeCharForError(var1));
        }
    }

    protected int _decodeCharForError(int var1) {
        int var2 = var1;
        if (var2 < 0) {
            byte var3;
            if ((var2 & 224) == 192) {
                var2 &= 31;
                var3 = 1;
            } else if ((var2 & 240) == 224) {
                var2 &= 15;
                var3 = 2;
            } else if ((var2 & 248) == 240) {
                var2 &= 7;
                var3 = 3;
            } else {
                this._reportInvalidInitial(var2 & 0xFF);
                var3 = 1;
            }

            int var4 = this.nextByte();
            if ((var4 & 192) != 128) {
                this._reportInvalidOther(var4 & 0xFF);
            }

            var2 = var2 << 6 | var4 & 63;
            if (var3 > 1) {
                var4 = this.nextByte();
                if ((var4 & 192) != 128) {
                    this._reportInvalidOther(var4 & 0xFF);
                }

                var2 = var2 << 6 | var4 & 63;
                if (var3 > 2) {
                    var4 = this.nextByte();
                    if ((var4 & 192) != 128) {
                        this._reportInvalidOther(var4 & 0xFF);
                    }

                    var2 = var2 << 6 | var4 & 63;
                }
            }
        }

        return var2;
    }

    private final int _decodeUtf8_2(int var1) {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        return (var1 & 31) << 6 | var2 & 63;
    }

    private final int _decodeUtf8_3(int var1) {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var1 &= 15;
        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        int var3 = var1 << 6 | var2 & 63;
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        return var3 << 6 | var2 & 63;
    }

    private final int _decodeUtf8_3fast(int var1) {
        var1 &= 15;
        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        int var3 = var1 << 6 | var2 & 63;
        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        return var3 << 6 | var2 & 63;
    }

    private final int _decodeUtf8_4(int var1) {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        var1 = (var1 & 7) << 6 | var2 & 63;
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        var1 = var1 << 6 | var2 & 63;
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        return (var1 << 6 | var2 & 63) - 65536;
    }

    private final void _skipUtf8_2(int var1) {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }
    }

    private final void _skipUtf8_3(int var1) {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }
    }

    private final void _skipUtf8_4(int var1) {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        byte var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }

        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        var2 = this._inputBuffer[this._inputPtr++];
        if ((var2 & 192) != 128) {
            this._reportInvalidOther(var2 & 255, this._inputPtr);
        }
    }

    protected final void _skipCR() {
        if ((this._inputPtr < this._inputEnd || this.loadMore()) && this._inputBuffer[this._inputPtr] == 10) {
            this._inputPtr++;
        }

        this._currInputRow++;
        this._currInputRowStart = this._inputPtr;
    }

    protected final void _skipLF() {
        this._currInputRow++;
        this._currInputRowStart = this._inputPtr;
    }

    private int nextByte() {
        if (this._inputPtr >= this._inputEnd) {
            this.loadMoreGuaranteed();
        }

        return this._inputBuffer[this._inputPtr++] & 0xFF;
    }

    protected void _reportInvalidChar(int var1) {
        if (var1 < 32) {
            this._throwInvalidSpace(var1);
        }

        this._reportInvalidInitial(var1);
    }

    protected void _reportInvalidInitial(int var1) {
        this._reportError("Invalid UTF-8 start byte 0x" + Integer.toHexString(var1));
    }

    protected void _reportInvalidOther(int var1) {
        this._reportError("Invalid UTF-8 middle byte 0x" + Integer.toHexString(var1));
    }

    protected void _reportInvalidOther(int var1, int var2) {
        this._inputPtr = var2;
        this._reportInvalidOther(var1);
    }

    public static int[] growArrayBy(int[] var0, int var1) {
        if (var0 == null) {
            return new int[var1];
        }

        int[] var2 = var0;
        int var3 = var0.length;
        var0 = new int[var3 + var1];
        System.arraycopy(var2, 0, var0, 0, var3);
        return var0;
    }

    protected byte[] _decodeBase64(Base64Variant var1) {
        ByteArrayBuilder var2 = this._getByteArrayBuilder();

        while (true) {
            if (this._inputPtr >= this._inputEnd) {
                this.loadMoreGuaranteed();
            }

            int var3 = this._inputBuffer[this._inputPtr++] & 255;
            if (var3 > 32) {
                int var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    if (var3 == 34) {
                        return var2.toByteArray();
                    }

                    var4 = this._decodeBase64Escape(var1, (int)var3, 0);
                    if (var4 < 0) {
                        continue;
                    }
                }

                int var5 = var4;
                if (this._inputPtr >= this._inputEnd) {
                    this.loadMoreGuaranteed();
                }

                var3 = this._inputBuffer[this._inputPtr++] & 255;
                var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    var4 = this._decodeBase64Escape(var1, (int)var3, 1);
                }

                var5 = var5 << 6 | var4;
                if (this._inputPtr >= this._inputEnd) {
                    this.loadMoreGuaranteed();
                }

                var3 = this._inputBuffer[this._inputPtr++] & 255;
                var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    if (var4 != -2) {
                        if (var3 == 34 && !var1.usesPadding()) {
                            var5 >>= 4;
                            var2.append(var5);
                            return var2.toByteArray();
                        }

                        var4 = this._decodeBase64Escape(var1, (int)var3, 2);
                    }

                    if (var4 == -2) {
                        if (this._inputPtr >= this._inputEnd) {
                            this.loadMoreGuaranteed();
                        }

                        var3 = this._inputBuffer[this._inputPtr++] & 255;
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

                var3 = this._inputBuffer[this._inputPtr++] & 255;
                var4 = var1.decodeBase64Char(var3);
                if (var4 < 0) {
                    if (var4 != -2) {
                        if (var3 == 34 && !var1.usesPadding()) {
                            var5 >>= 2;
                            var2.appendTwoBytes(var5);
                            return var2.toByteArray();
                        }

                        var4 = this._decodeBase64Escape(var1, (int)var3, 3);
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
}


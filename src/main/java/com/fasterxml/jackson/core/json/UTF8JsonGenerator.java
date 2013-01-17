package com.fasterxml.jackson.core.json;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.base.GeneratorBase;
import com.fasterxml.jackson.core.io.CharTypes;
import com.fasterxml.jackson.core.io.CharacterEscapes;
import com.fasterxml.jackson.core.io.IOContext;
import com.fasterxml.jackson.core.io.NumberOutput;
import com.fasterxml.jackson.core.util.VersionUtil;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UTF8JsonGenerator extends GeneratorBase {
    private static final byte BYTE_u = 117;
    private static final byte BYTE_0 = 48;
    private static final byte BYTE_LBRACKET = 91;
    private static final byte BYTE_RBRACKET = 93;
    private static final byte BYTE_LCURLY = 123;
    private static final byte BYTE_RCURLY = 125;
    private static final byte BYTE_BACKSLASH = 92;
    private static final byte BYTE_SPACE = 32;
    private static final byte BYTE_COMMA = 44;
    private static final byte BYTE_COLON = 58;
    private static final byte BYTE_QUOTE = 34;
    protected static final int SURR1_FIRST = 55296;
    protected static final int SURR1_LAST = 56319;
    protected static final int SURR2_FIRST = 56320;
    protected static final int SURR2_LAST = 57343;
    private static final int MAX_BYTES_TO_BUFFER = 512;
    static final byte[] HEX_CHARS = CharTypes.copyHexBytes();
    private static final byte[] NULL_BYTES = new byte[]{110, 117, 108, 108};
    private static final byte[] TRUE_BYTES = new byte[]{116, 114, 117, 101};
    private static final byte[] FALSE_BYTES = new byte[]{102, 97, 108, 115, 101};
    protected static final int[] sOutputEscapes = CharTypes.get7BitOutputEscapes();
    protected final IOContext _ioContext;
    protected final OutputStream _outputStream;
    protected int[] _outputEscapes = sOutputEscapes;
    protected int _maximumNonEscapedChar;
    protected CharacterEscapes _characterEscapes;
    protected byte[] _outputBuffer;
    protected int _outputTail = 0;
    protected final int _outputEnd;
    protected final int _outputMaxContiguous;
    protected char[] _charBuffer;
    protected final int _charBufferLength;
    protected byte[] _entityBuffer;
    protected boolean _bufferRecyclable;

    public UTF8JsonGenerator(IOContext var1, int var2, ObjectCodec var3, OutputStream var4) {
        super(var2, var3);
        this._ioContext = var1;
        this._outputStream = var4;
        this._bufferRecyclable = true;
        this._outputBuffer = var1.allocWriteEncodingBuffer();
        this._outputEnd = this._outputBuffer.length;
        this._outputMaxContiguous = this._outputEnd >> 3;
        this._charBuffer = var1.allocConcatBuffer();
        this._charBufferLength = this._charBuffer.length;
        if (this.isEnabled(JsonGenerator$Feature.ESCAPE_NON_ASCII)) {
            this.setHighestNonEscapedChar(127);
        }
    }

    public UTF8JsonGenerator(IOContext var1, int var2, ObjectCodec var3, OutputStream var4, byte[] var5, int var6, boolean var7) {
        super(var2, var3);
        this._ioContext = var1;
        this._outputStream = var4;
        this._bufferRecyclable = var7;
        this._outputTail = var6;
        this._outputBuffer = var5;
        this._outputEnd = this._outputBuffer.length;
        this._outputMaxContiguous = this._outputEnd >> 3;
        this._charBuffer = var1.allocConcatBuffer();
        this._charBufferLength = this._charBuffer.length;
        if (this.isEnabled(JsonGenerator$Feature.ESCAPE_NON_ASCII)) {
            this.setHighestNonEscapedChar(127);
        }
    }

    @Override
    public Version version() {
        return VersionUtil.versionFor(this.getClass());
    }

    @Override
    public JsonGenerator setHighestNonEscapedChar(int var1) {
        this._maximumNonEscapedChar = var1 < 0 ? 0 : var1;
        return this;
    }

    @Override
    public int getHighestEscapedChar() {
        return this._maximumNonEscapedChar;
    }

    @Override
    public JsonGenerator setCharacterEscapes(CharacterEscapes var1) {
        this._characterEscapes = var1;
        if (var1 == null) {
            this._outputEscapes = sOutputEscapes;
        } else {
            this._outputEscapes = var1.getEscapeCodesForAscii();
        }

        return this;
    }

    @Override
    public CharacterEscapes getCharacterEscapes() {
        return this._characterEscapes;
    }

    @Override
    public Object getOutputTarget() {
        return this._outputStream;
    }

    @Override
    public final void writeStringField(String var1, String var2) {
        this.writeFieldName(var1);
        this.writeString(var2);
    }

    @Override
    public final void writeFieldName(String var1) {
        int var2 = this._writeContext.writeFieldName(var1);
        if (var2 == 4) {
            this._reportError("Can not write a field name, expecting a value");
        }

        if (this._cfgPrettyPrinter != null) {
            this._writePPFieldName(var1, var2 == 1);
        } else {
            if (var2 == 1) {
                if (this._outputTail >= this._outputEnd) {
                    this._flushBuffer();
                }

                this._outputBuffer[this._outputTail++] = 44;
            }

            this._writeFieldName(var1);
        }
    }

    @Override
    public final void writeFieldName(SerializableString var1) {
        int var2 = this._writeContext.writeFieldName(var1.getValue());
        if (var2 == 4) {
            this._reportError("Can not write a field name, expecting a value");
        }

        if (this._cfgPrettyPrinter != null) {
            this._writePPFieldName(var1, var2 == 1);
        } else {
            if (var2 == 1) {
                if (this._outputTail >= this._outputEnd) {
                    this._flushBuffer();
                }

                this._outputBuffer[this._outputTail++] = 44;
            }

            this._writeFieldName(var1);
        }
    }

    @Override
    public final void writeStartArray() {
        this._verifyValueWrite("start an array");
        this._writeContext = this._writeContext.createChildArrayContext();
        if (this._cfgPrettyPrinter != null) {
            this._cfgPrettyPrinter.writeStartArray(this);
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 91;
        }
    }

    @Override
    public final void writeEndArray() {
        if (!this._writeContext.inArray()) {
            this._reportError("Current context not an ARRAY but " + this._writeContext.getTypeDesc());
        }

        if (this._cfgPrettyPrinter != null) {
            this._cfgPrettyPrinter.writeEndArray(this, this._writeContext.getEntryCount());
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 93;
        }

        this._writeContext = this._writeContext.getParent();
    }

    @Override
    public final void writeStartObject() {
        this._verifyValueWrite("start an object");
        this._writeContext = this._writeContext.createChildObjectContext();
        if (this._cfgPrettyPrinter != null) {
            this._cfgPrettyPrinter.writeStartObject(this);
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 123;
        }
    }

    @Override
    public final void writeEndObject() {
        if (!this._writeContext.inObject()) {
            this._reportError("Current context not an object but " + this._writeContext.getTypeDesc());
        }

        if (this._cfgPrettyPrinter != null) {
            this._cfgPrettyPrinter.writeEndObject(this, this._writeContext.getEntryCount());
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 125;
        }

        this._writeContext = this._writeContext.getParent();
    }

    protected final void _writeFieldName(String var1) {
        if (!this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES)) {
            this._writeStringSegments(var1);
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
            int var2 = var1.length();
            if (var2 <= this._charBufferLength) {
                var1.getChars(0, var2, this._charBuffer, 0);
                if (var2 <= this._outputMaxContiguous) {
                    if (this._outputTail + var2 > this._outputEnd) {
                        this._flushBuffer();
                    }

                    this._writeStringSegment(this._charBuffer, 0, var2);
                } else {
                    this._writeStringSegments(this._charBuffer, 0, var2);
                }
            } else {
                this._writeStringSegments(var1);
            }

            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
        }
    }

    protected final void _writeFieldName(SerializableString var1) {
        if (!this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES)) {
            int var3 = var1.appendQuotedUTF8(this._outputBuffer, this._outputTail);
            if (var3 < 0) {
                this._writeBytes(var1.asQuotedUTF8());
            } else {
                this._outputTail += var3;
            }
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
            int var2 = var1.appendQuotedUTF8(this._outputBuffer, this._outputTail);
            if (var2 < 0) {
                this._writeBytes(var1.asQuotedUTF8());
            } else {
                this._outputTail += var2;
            }

            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
        }
    }

    protected final void _writePPFieldName(String var1, boolean var2) {
        if (var2) {
            this._cfgPrettyPrinter.writeObjectEntrySeparator(this);
        } else {
            this._cfgPrettyPrinter.beforeObjectEntries(this);
        }

        if (this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES)) {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
            int var3 = var1.length();
            if (var3 <= this._charBufferLength) {
                var1.getChars(0, var3, this._charBuffer, 0);
                if (var3 <= this._outputMaxContiguous) {
                    if (this._outputTail + var3 > this._outputEnd) {
                        this._flushBuffer();
                    }

                    this._writeStringSegment(this._charBuffer, 0, var3);
                } else {
                    this._writeStringSegments(this._charBuffer, 0, var3);
                }
            } else {
                this._writeStringSegments(var1);
            }

            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
        } else {
            this._writeStringSegments(var1);
        }
    }

    protected final void _writePPFieldName(SerializableString var1, boolean var2) {
        if (var2) {
            this._cfgPrettyPrinter.writeObjectEntrySeparator(this);
        } else {
            this._cfgPrettyPrinter.beforeObjectEntries(this);
        }

        boolean var3 = this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES);
        if (var3) {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
        }

        this._writeBytes(var1.asQuotedUTF8());
        if (var3) {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = 34;
        }
    }

    @Override
    public void writeString(String var1) {
        this._verifyValueWrite("write text value");
        if (var1 == null) {
            this._writeNull();
        } else {
            int var2 = var1.length();
            if (var2 > this._charBufferLength) {
                this._writeLongString(var1);
            } else {
                var1.getChars(0, var2, this._charBuffer, 0);
                if (var2 > this._outputMaxContiguous) {
                    this._writeLongString(this._charBuffer, 0, var2);
                } else {
                    if (this._outputTail + var2 >= this._outputEnd) {
                        this._flushBuffer();
                    }

                    this._outputBuffer[this._outputTail++] = 34;
                    this._writeStringSegment(this._charBuffer, 0, var2);
                    if (this._outputTail >= this._outputEnd) {
                        this._flushBuffer();
                    }

                    this._outputBuffer[this._outputTail++] = 34;
                }
            }
        }
    }

    private final void _writeLongString(String var1) {
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this._writeStringSegments(var1);
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    private final void _writeLongString(char[] var1, int var2, int var3) {
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this._writeStringSegments(this._charBuffer, 0, var3);
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeString(char[] var1, int var2, int var3) {
        this._verifyValueWrite("write text value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        if (var3 <= this._outputMaxContiguous) {
            if (this._outputTail + var3 > this._outputEnd) {
                this._flushBuffer();
            }

            this._writeStringSegment(var1, var2, var3);
        } else {
            this._writeStringSegments(var1, var2, var3);
        }

        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public final void writeString(SerializableString var1) {
        this._verifyValueWrite("write text value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        int var2 = var1.appendQuotedUTF8(this._outputBuffer, this._outputTail);
        if (var2 < 0) {
            this._writeBytes(var1.asQuotedUTF8());
        } else {
            this._outputTail += var2;
        }

        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeRawUTF8String(byte[] var1, int var2, int var3) {
        this._verifyValueWrite("write text value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this._writeBytes(var1, var2, var3);
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeUTF8String(byte[] var1, int var2, int var3) {
        this._verifyValueWrite("write text value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        if (var3 <= this._outputMaxContiguous) {
            this._writeUTF8Segment(var1, var2, var3);
        } else {
            this._writeUTF8Segments(var1, var2, var3);
        }

        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeRaw(String var1) {
        int var2 = 0;
        int var3 = var1.length();

        while (var3 > 0) {
            char[] var4 = this._charBuffer;
            int var5 = var4.length;
            int var6 = var3 < var5 ? var3 : var5;
            var1.getChars(var2, var2 + var6, var4, 0);
            this.writeRaw(var4, 0, var6);
            var2 += var6;
            var3 -= var6;
        }
    }

    @Override
    public void writeRaw(String var1, int var2, int var3) {
        while (var3 > 0) {
            char[] var4 = this._charBuffer;
            int var5 = var4.length;
            int var6 = var3 < var5 ? var3 : var5;
            var1.getChars(var2, var2 + var6, var4, 0);
            this.writeRaw(var4, 0, var6);
            var2 += var6;
            var3 -= var6;
        }
    }

    @Override
    public final void writeRaw(char[] var1, int var2, int var3) {
        int var4 = var3 + var3 + var3;
        if (this._outputTail + var4 > this._outputEnd) {
            if (this._outputEnd < var4) {
                this._writeSegmentedRaw(var1, var2, var3);
                return;
            }

            this._flushBuffer();
        }

        var3 += var2;

        label32:
        while (var2 < var3) {
            do {
                char var6 = var1[var2];
                if (var6 > 127) {
                    var6 = var1[var2++];
                    if (var6 < 2048) {
                        this._outputBuffer[this._outputTail++] = (byte)(192 | var6 >> 6);
                        this._outputBuffer[this._outputTail++] = (byte)(128 | var6 & 63);
                    } else {
                        this._outputRawMultiByteChar(var6, var1, var2, var3);
                    }
                    continue label32;
                }

                this._outputBuffer[this._outputTail++] = (byte)var6;
            } while (++var2 < var3);

            return;
        }
    }

    @Override
    public void writeRaw(char var1) {
        if (this._outputTail + 3 >= this._outputEnd) {
            this._flushBuffer();
        }

        byte[] var2 = this._outputBuffer;
        if (var1 <= 127) {
            var2[this._outputTail++] = (byte)var1;
        } else if (var1 < 2048) {
            var2[this._outputTail++] = (byte)(192 | var1 >> 6);
            var2[this._outputTail++] = (byte)(128 | var1 & 63);
        } else {
            this._outputRawMultiByteChar(var1, null, 0, 0);
        }
    }

    private final void _writeSegmentedRaw(char[] var1, int var2, int var3) {
        int var4 = this._outputEnd;
        byte[] var5 = this._outputBuffer;

        label33:
        while (var2 < var3) {
            do {
                char var6 = var1[var2];
                if (var6 >= 128) {
                    if (this._outputTail + 3 >= this._outputEnd) {
                        this._flushBuffer();
                    }

                    var6 = var1[var2++];
                    if (var6 < 2048) {
                        var5[this._outputTail++] = (byte)(192 | var6 >> 6);
                        var5[this._outputTail++] = (byte)(128 | var6 & 63);
                    } else {
                        this._outputRawMultiByteChar(var6, var1, var2, var3);
                    }
                    continue label33;
                }

                if (this._outputTail >= var4) {
                    this._flushBuffer();
                }

                var5[this._outputTail++] = (byte)var6;
            } while (++var2 < var3);

            return;
        }
    }

    @Override
    public void writeBinary(Base64Variant var1, byte[] var2, int var3, int var4) {
        this._verifyValueWrite("write binary value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this._writeBinary(var1, var2, var3, var3 + var4);
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeNumber(int var1) {
        this._verifyValueWrite("write number");
        if (this._outputTail + 11 >= this._outputEnd) {
            this._flushBuffer();
        }

        if (this._cfgNumbersAsStrings) {
            this._writeQuotedInt(var1);
        } else {
            this._outputTail = NumberOutput.outputInt(var1, this._outputBuffer, this._outputTail);
        }
    }

    private final void _writeQuotedInt(int var1) {
        if (this._outputTail + 13 >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this._outputTail = NumberOutput.outputInt(var1, this._outputBuffer, this._outputTail);
        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeNumber(long var1) {
        this._verifyValueWrite("write number");
        if (this._cfgNumbersAsStrings) {
            this._writeQuotedLong(var1);
        } else {
            if (this._outputTail + 21 >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputTail = NumberOutput.outputLong(var1, this._outputBuffer, this._outputTail);
        }
    }

    private final void _writeQuotedLong(long var1) {
        if (this._outputTail + 23 >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this._outputTail = NumberOutput.outputLong(var1, this._outputBuffer, this._outputTail);
        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeNumber(BigInteger var1) {
        this._verifyValueWrite("write number");
        if (var1 == null) {
            this._writeNull();
        } else if (this._cfgNumbersAsStrings) {
            this._writeQuotedRaw(var1);
        } else {
            this.writeRaw(var1.toString());
        }
    }

    @Override
    public void writeNumber(double var1) {
        if (!this._cfgNumbersAsStrings && (!Double.isNaN(var1) && !Double.isInfinite(var1) || !this.isEnabled(JsonGenerator$Feature.QUOTE_NON_NUMERIC_NUMBERS))
            )
         {
            this._verifyValueWrite("write number");
            this.writeRaw(String.valueOf(var1));
        } else {
            this.writeString(String.valueOf(var1));
        }
    }

    @Override
    public void writeNumber(float var1) {
        if (!this._cfgNumbersAsStrings && (!Float.isNaN(var1) && !Float.isInfinite(var1) || !this.isEnabled(JsonGenerator$Feature.QUOTE_NON_NUMERIC_NUMBERS))) {
            this._verifyValueWrite("write number");
            this.writeRaw(String.valueOf(var1));
        } else {
            this.writeString(String.valueOf(var1));
        }
    }

    @Override
    public void writeNumber(BigDecimal var1) {
        this._verifyValueWrite("write number");
        if (var1 == null) {
            this._writeNull();
        } else if (this._cfgNumbersAsStrings) {
            this._writeQuotedRaw(var1);
        } else {
            this.writeRaw(var1.toString());
        }
    }

    @Override
    public void writeNumber(String var1) {
        this._verifyValueWrite("write number");
        if (this._cfgNumbersAsStrings) {
            this._writeQuotedRaw(var1);
        } else {
            this.writeRaw(var1);
        }
    }

    private final void _writeQuotedRaw(Object var1) {
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
        this.writeRaw(var1.toString());
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = 34;
    }

    @Override
    public void writeBoolean(boolean var1) {
        this._verifyValueWrite("write boolean value");
        if (this._outputTail + 5 >= this._outputEnd) {
            this._flushBuffer();
        }

        byte[] var2 = var1 ? TRUE_BYTES : FALSE_BYTES;
        int var3 = var2.length;
        System.arraycopy(var2, 0, this._outputBuffer, this._outputTail, var3);
        this._outputTail += var3;
    }

    @Override
    public void writeNull() {
        this._verifyValueWrite("write null value");
        this._writeNull();
    }

    @Override
    protected final void _verifyValueWrite(String var1) {
        int var2 = this._writeContext.writeValue();
        if (var2 == 5) {
            this._reportError("Can not " + var1 + ", expecting field name");
        }

        if (this._cfgPrettyPrinter == null) {
            byte var3;
            switch (var2) {
                case 0:
                default:
                    return;
                case 1:
                    var3 = 44;
                    break;
                case 2:
                    var3 = 58;
                    break;
                case 3:
                    var3 = 32;
            }

            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail] = var3;
            this._outputTail++;
        } else {
            this._verifyPrettyValueWrite(var1, var2);
        }
    }

    protected final void _verifyPrettyValueWrite(String var1, int var2) {
        switch (var2) {
            case 0:
                if (this._writeContext.inArray()) {
                    this._cfgPrettyPrinter.beforeArrayValues(this);
                } else if (this._writeContext.inObject()) {
                    this._cfgPrettyPrinter.beforeObjectEntries(this);
                }
                break;
            case 1:
                this._cfgPrettyPrinter.writeArrayValueSeparator(this);
                break;
            case 2:
                this._cfgPrettyPrinter.writeObjectFieldValueSeparator(this);
                break;
            case 3:
                this._cfgPrettyPrinter.writeRootValueSeparator(this);
                break;
            default:
                this._cantHappen();
        }
    }

    @Override
    public final void flush() {
        this._flushBuffer();
        if (this._outputStream != null && this.isEnabled(JsonGenerator$Feature.FLUSH_PASSED_TO_STREAM)) {
            this._outputStream.flush();
        }
    }

    @Override
    public void close() {
        super.close();
        if (this._outputBuffer != null && this.isEnabled(JsonGenerator$Feature.AUTO_CLOSE_JSON_CONTENT)) {
            while (true) {
                JsonWriteContext var1 = this.getOutputContext();
                if (var1.inArray()) {
                    this.writeEndArray();
                } else {
                    if (!var1.inObject()) {
                        break;
                    }

                    this.writeEndObject();
                }
            }
        }

        this._flushBuffer();
        if (this._outputStream != null) {
            if (this._ioContext.isResourceManaged() || this.isEnabled(JsonGenerator$Feature.AUTO_CLOSE_TARGET)) {
                this._outputStream.close();
            } else if (this.isEnabled(JsonGenerator$Feature.FLUSH_PASSED_TO_STREAM)) {
                this._outputStream.flush();
            }
        }

        this._releaseBuffers();
    }

    @Override
    protected void _releaseBuffers() {
        byte[] var1 = this._outputBuffer;
        if (var1 != null && this._bufferRecyclable) {
            this._outputBuffer = null;
            this._ioContext.releaseWriteEncodingBuffer(var1);
        }

        char[] var2 = this._charBuffer;
        if (var2 != null) {
            this._charBuffer = null;
            this._ioContext.releaseConcatBuffer(var2);
        }
    }

    private final void _writeBytes(byte[] var1) {
        int var2 = var1.length;
        if (this._outputTail + var2 > this._outputEnd) {
            this._flushBuffer();
            if (var2 > 512) {
                this._outputStream.write(var1, 0, var2);
                return;
            }
        }

        System.arraycopy(var1, 0, this._outputBuffer, this._outputTail, var2);
        this._outputTail += var2;
    }

    private final void _writeBytes(byte[] var1, int var2, int var3) {
        if (this._outputTail + var3 > this._outputEnd) {
            this._flushBuffer();
            if (var3 > 512) {
                this._outputStream.write(var1, var2, var3);
                return;
            }
        }

        System.arraycopy(var1, var2, this._outputBuffer, this._outputTail, var3);
        this._outputTail += var3;
    }

    private final void _writeStringSegments(String var1) {
        int var2 = var1.length();
        int var3 = 0;
        char[] var4 = this._charBuffer;

        while (var2 > 0) {
            int var5 = Math.min(this._outputMaxContiguous, var2);
            var1.getChars(var3, var3 + var5, var4, 0);
            if (this._outputTail + var5 > this._outputEnd) {
                this._flushBuffer();
            }

            this._writeStringSegment(var4, 0, var5);
            var3 += var5;
            var2 -= var5;
        }
    }

    private final void _writeStringSegments(char[] var1, int var2, int var3) {
        do {
            int var4 = Math.min(this._outputMaxContiguous, var3);
            if (this._outputTail + var4 > this._outputEnd) {
                this._flushBuffer();
            }

            this._writeStringSegment(var1, var2, var4);
            var2 += var4;
            var3 -= var4;
        } while (var3 > 0);
    }

    private final void _writeStringSegment(char[] var1, int var2, int var3) {
        var3 += var2;
        int var4 = this._outputTail;
        byte[] var5 = this._outputBuffer;
        int[] var6 = this._outputEscapes;

        while (var2 < var3) {
            char var7 = var1[var2];
            if (var7 > 127 || var6[var7] != 0) {
                break;
            }

            var5[var4++] = (byte)var7;
            var2++;
        }

        this._outputTail = var4;
        if (var2 < var3) {
            if (this._characterEscapes != null) {
                this._writeCustomStringSegment2(var1, var2, var3);
            } else if (this._maximumNonEscapedChar == 0) {
                this._writeStringSegment2(var1, var2, var3);
            } else {
                this._writeStringSegmentASCII2(var1, var2, var3);
            }
        }
    }

    private final void _writeStringSegment2(char[] var1, int var2, int var3) {
        if (this._outputTail + 6 * (var3 - var2) > this._outputEnd) {
            this._flushBuffer();
        }

        int var4 = this._outputTail;
        byte[] var5 = this._outputBuffer;
        int[] var6 = this._outputEscapes;

        while (var2 < var3) {
            char var7 = var1[var2++];
            if (var7 <= 127) {
                if (var6[var7] == 0) {
                    var5[var4++] = (byte)var7;
                } else {
                    int var8 = var6[var7];
                    if (var8 > 0) {
                        var5[var4++] = 92;
                        var5[var4++] = (byte)var8;
                    } else {
                        var4 = this._writeGenericEscape(var7, var4);
                    }
                }
            } else if (var7 <= 2047) {
                var5[var4++] = (byte)(192 | var7 >> 6);
                var5[var4++] = (byte)(128 | var7 & 63);
            } else {
                var4 = this._outputMultiByteChar(var7, var4);
            }
        }

        this._outputTail = var4;
    }

    private final void _writeStringSegmentASCII2(char[] var1, int var2, int var3) {
        if (this._outputTail + 6 * (var3 - var2) > this._outputEnd) {
            this._flushBuffer();
        }

        int var4 = this._outputTail;
        byte[] var5 = this._outputBuffer;
        int[] var6 = this._outputEscapes;
        int var7 = this._maximumNonEscapedChar;

        while (var2 < var3) {
            char var8 = var1[var2++];
            if (var8 <= 127) {
                if (var6[var8] == 0) {
                    var5[var4++] = (byte)var8;
                } else {
                    int var9 = var6[var8];
                    if (var9 > 0) {
                        var5[var4++] = 92;
                        var5[var4++] = (byte)var9;
                    } else {
                        var4 = this._writeGenericEscape(var8, var4);
                    }
                }
            } else if (var8 > var7) {
                var4 = this._writeGenericEscape(var8, var4);
            } else if (var8 <= 2047) {
                var5[var4++] = (byte)(192 | var8 >> 6);
                var5[var4++] = (byte)(128 | var8 & 63);
            } else {
                var4 = this._outputMultiByteChar(var8, var4);
            }
        }

        this._outputTail = var4;
    }

    private final void _writeCustomStringSegment2(char[] var1, int var2, int var3) {
        if (this._outputTail + 6 * (var3 - var2) > this._outputEnd) {
            this._flushBuffer();
        }

        int var4 = this._outputTail;
        byte[] var5 = this._outputBuffer;
        int[] var6 = this._outputEscapes;
        int var7 = this._maximumNonEscapedChar <= 0 ? 65535 : this._maximumNonEscapedChar;
        CharacterEscapes var8 = this._characterEscapes;

        while (var2 < var3) {
            char var9 = var1[var2++];
            if (var9 <= 127) {
                if (var6[var9] == 0) {
                    var5[var4++] = (byte)var9;
                } else {
                    int var10 = var6[var9];
                    if (var10 > 0) {
                        var5[var4++] = 92;
                        var5[var4++] = (byte)var10;
                    } else if (var10 == -2) {
                        SerializableString var11 = var8.getEscapeSequence(var9);
                        if (var11 == null) {
                            throw new JsonGenerationException(
                                "Invalid custom escape definitions; custom escape not found for character code 0x"
                                    + Integer.toHexString(var9)
                                    + ", although was supposed to have one"
                            );
                        }

                        var4 = this._writeCustomEscape(var5, var4, var11, var3 - var2);
                    } else {
                        var4 = this._writeGenericEscape(var9, var4);
                    }
                }
            } else if (var9 > var7) {
                var4 = this._writeGenericEscape(var9, var4);
            } else {
                SerializableString var14 = var8.getEscapeSequence(var9);
                if (var14 != null) {
                    var4 = this._writeCustomEscape(var5, var4, var14, var3 - var2);
                } else if (var9 <= 2047) {
                    var5[var4++] = (byte)(192 | var9 >> 6);
                    var5[var4++] = (byte)(128 | var9 & 63);
                } else {
                    var4 = this._outputMultiByteChar(var9, var4);
                }
            }
        }

        this._outputTail = var4;
    }

    private int _writeCustomEscape(byte[] var1, int var2, SerializableString var3, int var4) {
        byte[] var5 = var3.asUnquotedUTF8();
        int var6 = var5.length;
        if (var6 > 6) {
            return this._handleLongCustomEscape(var1, var2, this._outputEnd, var5, var4);
        }

        System.arraycopy(var5, 0, var1, var2, var6);
        return var2 + var6;
    }

    private int _handleLongCustomEscape(byte[] var1, int var2, int var3, byte[] var4, int var5) {
        int var6 = var4.length;
        if (var2 + var6 > var3) {
            this._outputTail = var2;
            this._flushBuffer();
            var2 = this._outputTail;
            if (var6 > var1.length) {
                this._outputStream.write(var4, 0, var6);
                return var2;
            }

            System.arraycopy(var4, 0, var1, var2, var6);
            var2 += var6;
        }

        if (var2 + 6 * var5 > var3) {
            this._flushBuffer();
            return this._outputTail;
        } else {
            return var2;
        }
    }

    private final void _writeUTF8Segments(byte[] var1, int var2, int var3) {
        do {
            int var4 = Math.min(this._outputMaxContiguous, var3);
            this._writeUTF8Segment(var1, var2, var4);
            var2 += var4;
            var3 -= var4;
        } while (var3 > 0);
    }

    private final void _writeUTF8Segment(byte[] var1, int var2, int var3) {
        int[] var4 = this._outputEscapes;
        int var5 = var2;
        int var6 = var2 + var3;

        while (var5 < var6) {
            byte var7 = var1[var5++];
            if (var7 >= 0 && var4[var7] != 0) {
                this._writeUTF8Segment2(var1, var2, var3);
                return;
            }
        }

        if (this._outputTail + var3 > this._outputEnd) {
            this._flushBuffer();
        }

        System.arraycopy(var1, var2, this._outputBuffer, this._outputTail, var3);
        this._outputTail += var3;
    }

    private final void _writeUTF8Segment2(byte[] var1, int var2, int var3) {
        int var4 = this._outputTail;
        if (var4 + var3 * 6 > this._outputEnd) {
            this._flushBuffer();
            var4 = this._outputTail;
        }

        byte[] var5 = this._outputBuffer;
        int[] var6 = this._outputEscapes;
        var3 += var2;

        while (var2 < var3) {
            byte var7 = var1[var2++];
            byte var8 = var7;
            if (var8 >= 0 && var6[var8] != 0) {
                int var9 = var6[var8];
                if (var9 > 0) {
                    var5[var4++] = 92;
                    var5[var4++] = (byte)var9;
                } else {
                    var4 = this._writeGenericEscape(var8, var4);
                }
            } else {
                var5[var4++] = var7;
            }
        }

        this._outputTail = var4;
    }

    protected void _writeBinary(Base64Variant var1, byte[] var2, int var3, int var4) {
        int var5 = var4 - 3;
        int var6 = this._outputEnd - 6;
        int var7 = var1.getMaxLineLength() >> 2;

        while (var3 <= var5) {
            if (this._outputTail > var6) {
                this._flushBuffer();
            }

            int var8 = var2[var3++] << 8;
            var8 |= var2[var3++] & 255;
            var8 = var8 << 8 | var2[var3++] & 255;
            this._outputTail = var1.encodeBase64Chunk(var8, this._outputBuffer, this._outputTail);
            if (--var7 <= 0) {
                this._outputBuffer[this._outputTail++] = 92;
                this._outputBuffer[this._outputTail++] = 110;
                var7 = var1.getMaxLineLength() >> 2;
            }
        }

        int var16 = var4 - var3;
        if (var16 > 0) {
            if (this._outputTail > var6) {
                this._flushBuffer();
            }

            int var9 = var2[var3++] << 16;
            if (var16 == 2) {
                var9 |= (var2[var3++] & 255) << 8;
            }

            this._outputTail = var1.encodeBase64Partial(var9, var16, this._outputBuffer, this._outputTail);
        }
    }

    private final int _outputRawMultiByteChar(int var1, char[] var2, int var3, int var4) {
        if (var1 >= 55296 && var1 <= 57343) {
            if (var3 >= var4) {
                this._reportError("Split surrogate on writeRaw() input (last character)");
            }

            this._outputSurrogates(var1, var2[var3]);
            return var3 + 1;
        } else {
            byte[] var5 = this._outputBuffer;
            var5[this._outputTail++] = (byte)(224 | var1 >> 12);
            var5[this._outputTail++] = (byte)(128 | var1 >> 6 & 63);
            var5[this._outputTail++] = (byte)(128 | var1 & 63);
            return var3;
        }
    }

    protected final void _outputSurrogates(int var1, int var2) {
        int var3 = this._decodeSurrogate(var1, var2);
        if (this._outputTail + 4 > this._outputEnd) {
            this._flushBuffer();
        }

        byte[] var4 = this._outputBuffer;
        var4[this._outputTail++] = (byte)(240 | var3 >> 18);
        var4[this._outputTail++] = (byte)(128 | var3 >> 12 & 63);
        var4[this._outputTail++] = (byte)(128 | var3 >> 6 & 63);
        var4[this._outputTail++] = (byte)(128 | var3 & 63);
    }

    private final int _outputMultiByteChar(int var1, int var2) {
        byte[] var3 = this._outputBuffer;
        if (var1 >= 55296 && var1 <= 57343) {
            var3[var2++] = 92;
            var3[var2++] = 117;
            var3[var2++] = HEX_CHARS[var1 >> 12 & 15];
            var3[var2++] = HEX_CHARS[var1 >> 8 & 15];
            var3[var2++] = HEX_CHARS[var1 >> 4 & 15];
            var3[var2++] = HEX_CHARS[var1 & 15];
        } else {
            var3[var2++] = (byte)(224 | var1 >> 12);
            var3[var2++] = (byte)(128 | var1 >> 6 & 63);
            var3[var2++] = (byte)(128 | var1 & 63);
        }

        return var2;
    }

    protected final int _decodeSurrogate(int var1, int var2) {
        if (var2 < 56320 || var2 > 57343) {
            String var3 = "Incomplete surrogate pair: first char 0x" + Integer.toHexString(var1) + ", second 0x" + Integer.toHexString(var2);
            this._reportError(var3);
        }

        return 65536 + (var1 - 55296 << 10) + (var2 - 56320);
    }

    private final void _writeNull() {
        if (this._outputTail + 4 >= this._outputEnd) {
            this._flushBuffer();
        }

        System.arraycopy(NULL_BYTES, 0, this._outputBuffer, this._outputTail, 4);
        this._outputTail += 4;
    }

    private int _writeGenericEscape(int var1, int var2) {
        byte[] var3 = this._outputBuffer;
        var3[var2++] = 92;
        var3[var2++] = 117;
        if (var1 > 255) {
            int var4 = var1 >> 8 & 0xFF;
            var3[var2++] = HEX_CHARS[var4 >> 4];
            var3[var2++] = HEX_CHARS[var4 & 15];
            var1 &= 255;
        } else {
            var3[var2++] = 48;
            var3[var2++] = 48;
        }

        var3[var2++] = HEX_CHARS[var1 >> 4];
        var3[var2++] = HEX_CHARS[var1 & 15];
        return var2;
    }

    protected final void _flushBuffer() {
        int var1 = this._outputTail;
        if (var1 > 0) {
            this._outputTail = 0;
            this._outputStream.write(this._outputBuffer, 0, var1);
        }
    }
}


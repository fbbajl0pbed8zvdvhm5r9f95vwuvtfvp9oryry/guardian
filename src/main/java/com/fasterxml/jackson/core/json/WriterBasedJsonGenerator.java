package com.fasterxml.jackson.core.json;

import com.fasterxml.jackson.core.Base64Variant;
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
import java.io.Writer;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class WriterBasedJsonGenerator extends GeneratorBase {
    protected static final int SHORT_WRITE = 32;
    protected static final char[] HEX_CHARS = CharTypes.copyHexChars();
    protected static final int[] sOutputEscapes = CharTypes.get7BitOutputEscapes();
    protected final IOContext _ioContext;
    protected final Writer _writer;
    protected int[] _outputEscapes = sOutputEscapes;
    protected int _maximumNonEscapedChar;
    protected CharacterEscapes _characterEscapes;
    protected SerializableString _currentEscape;
    protected char[] _outputBuffer;
    protected int _outputHead = 0;
    protected int _outputTail = 0;
    protected int _outputEnd;
    protected char[] _entityBuffer;

    public WriterBasedJsonGenerator(IOContext var1, int var2, ObjectCodec var3, Writer var4) {
        super(var2, var3);
        this._ioContext = var1;
        this._writer = var4;
        this._outputBuffer = var1.allocConcatBuffer();
        this._outputEnd = this._outputBuffer.length;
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
        return this._writer;
    }

    @Override
    public final void writeFieldName(String var1) {
        int var2 = this._writeContext.writeFieldName(var1);
        if (var2 == 4) {
            this._reportError("Can not write a field name, expecting a value");
        }

        this._writeFieldName(var1, var2 == 1);
    }

    @Override
    public final void writeStringField(String var1, String var2) {
        this.writeFieldName(var1);
        this.writeString(var2);
    }

    @Override
    public final void writeFieldName(SerializableString var1) {
        int var2 = this._writeContext.writeFieldName(var1.getValue());
        if (var2 == 4) {
            this._reportError("Can not write a field name, expecting a value");
        }

        this._writeFieldName(var1, var2 == 1);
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

            this._outputBuffer[this._outputTail++] = '[';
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

            this._outputBuffer[this._outputTail++] = ']';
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

            this._outputBuffer[this._outputTail++] = '{';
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

            this._outputBuffer[this._outputTail++] = '}';
        }

        this._writeContext = this._writeContext.getParent();
    }

    protected void _writeFieldName(String var1, boolean var2) {
        if (this._cfgPrettyPrinter != null) {
            this._writePPFieldName(var1, var2);
        } else {
            if (this._outputTail + 1 >= this._outputEnd) {
                this._flushBuffer();
            }

            if (var2) {
                this._outputBuffer[this._outputTail++] = ',';
            }

            if (!this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES)) {
                this._writeString(var1);
            } else {
                this._outputBuffer[this._outputTail++] = '"';
                this._writeString(var1);
                if (this._outputTail >= this._outputEnd) {
                    this._flushBuffer();
                }

                this._outputBuffer[this._outputTail++] = '"';
            }
        }
    }

    public void _writeFieldName(SerializableString var1, boolean var2) {
        if (this._cfgPrettyPrinter != null) {
            this._writePPFieldName(var1, var2);
        } else {
            if (this._outputTail + 1 >= this._outputEnd) {
                this._flushBuffer();
            }

            if (var2) {
                this._outputBuffer[this._outputTail++] = ',';
            }

            char[] var3 = var1.asQuotedChars();
            if (!this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES)) {
                this.writeRaw(var3, 0, var3.length);
            } else {
                this._outputBuffer[this._outputTail++] = '"';
                int var4 = var3.length;
                if (this._outputTail + var4 + 1 >= this._outputEnd) {
                    this.writeRaw(var3, 0, var4);
                    if (this._outputTail >= this._outputEnd) {
                        this._flushBuffer();
                    }

                    this._outputBuffer[this._outputTail++] = '"';
                } else {
                    System.arraycopy(var3, 0, this._outputBuffer, this._outputTail, var4);
                    this._outputTail += var4;
                    this._outputBuffer[this._outputTail++] = '"';
                }
            }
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

            this._outputBuffer[this._outputTail++] = '"';
            this._writeString(var1);
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = '"';
        } else {
            this._writeString(var1);
        }
    }

    protected final void _writePPFieldName(SerializableString var1, boolean var2) {
        if (var2) {
            this._cfgPrettyPrinter.writeObjectEntrySeparator(this);
        } else {
            this._cfgPrettyPrinter.beforeObjectEntries(this);
        }

        char[] var3 = var1.asQuotedChars();
        if (this.isEnabled(JsonGenerator$Feature.QUOTE_FIELD_NAMES)) {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = '"';
            this.writeRaw(var3, 0, var3.length);
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = '"';
        } else {
            this.writeRaw(var3, 0, var3.length);
        }
    }

    @Override
    public void writeString(String var1) {
        this._verifyValueWrite("write text value");
        if (var1 == null) {
            this._writeNull();
        } else {
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = '"';
            this._writeString(var1);
            if (this._outputTail >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = '"';
        }
    }

    @Override
    public void writeString(char[] var1, int var2, int var3) {
        this._verifyValueWrite("write text value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
        this._writeString(var1, var2, var3);
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
    }

    @Override
    public final void writeString(SerializableString var1) {
        this._verifyValueWrite("write text value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
        char[] var2 = var1.asQuotedChars();
        int var3 = var2.length;
        if (var3 < 32) {
            int var4 = this._outputEnd - this._outputTail;
            if (var3 > var4) {
                this._flushBuffer();
            }

            System.arraycopy(var2, 0, this._outputBuffer, this._outputTail, var3);
            this._outputTail += var3;
        } else {
            this._flushBuffer();
            this._writer.write(var2, 0, var3);
        }

        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
    }

    @Override
    public void writeRawUTF8String(byte[] var1, int var2, int var3) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeUTF8String(byte[] var1, int var2, int var3) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRaw(String var1) {
        int var2 = var1.length();
        int var3 = this._outputEnd - this._outputTail;
        if (var3 == 0) {
            this._flushBuffer();
            var3 = this._outputEnd - this._outputTail;
        }

        if (var3 >= var2) {
            var1.getChars(0, var2, this._outputBuffer, this._outputTail);
            this._outputTail += var2;
        } else {
            this.writeRawLong(var1);
        }
    }

    @Override
    public void writeRaw(String var1, int var2, int var3) {
        int var4 = this._outputEnd - this._outputTail;
        if (var4 < var3) {
            this._flushBuffer();
            var4 = this._outputEnd - this._outputTail;
        }

        if (var4 >= var3) {
            var1.getChars(var2, var2 + var3, this._outputBuffer, this._outputTail);
            this._outputTail += var3;
        } else {
            this.writeRawLong(var1.substring(var2, var2 + var3));
        }
    }

    @Override
    public void writeRaw(char[] var1, int var2, int var3) {
        if (var3 < 32) {
            int var4 = this._outputEnd - this._outputTail;
            if (var3 > var4) {
                this._flushBuffer();
            }

            System.arraycopy(var1, var2, this._outputBuffer, this._outputTail, var3);
            this._outputTail += var3;
        } else {
            this._flushBuffer();
            this._writer.write(var1, var2, var3);
        }
    }

    @Override
    public void writeRaw(char var1) {
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = var1;
    }

    private void writeRawLong(String var1) {
        int var2 = this._outputEnd - this._outputTail;
        var1.getChars(0, var2, this._outputBuffer, this._outputTail);
        this._outputTail += var2;
        this._flushBuffer();
        int var3 = var2;
        int var4 = var1.length() - var2;

        while (var4 > this._outputEnd) {
            int var5 = this._outputEnd;
            var1.getChars(var3, var3 + var5, this._outputBuffer, 0);
            this._outputHead = 0;
            this._outputTail = var5;
            this._flushBuffer();
            var3 += var5;
            var4 -= var5;
        }

        var1.getChars(var3, var3 + var4, this._outputBuffer, 0);
        this._outputHead = 0;
        this._outputTail = var4;
    }

    @Override
    public void writeBinary(Base64Variant var1, byte[] var2, int var3, int var4) {
        this._verifyValueWrite("write binary value");
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
        this._writeBinary(var1, var2, var3, var3 + var4);
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
    }

    @Override
    public void writeNumber(int var1) {
        this._verifyValueWrite("write number");
        if (this._cfgNumbersAsStrings) {
            this._writeQuotedInt(var1);
        } else {
            if (this._outputTail + 11 >= this._outputEnd) {
                this._flushBuffer();
            }

            this._outputTail = NumberOutput.outputInt(var1, this._outputBuffer, this._outputTail);
        }
    }

    private final void _writeQuotedInt(int var1) {
        if (this._outputTail + 13 >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
        this._outputTail = NumberOutput.outputInt(var1, this._outputBuffer, this._outputTail);
        this._outputBuffer[this._outputTail++] = '"';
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

        this._outputBuffer[this._outputTail++] = '"';
        this._outputTail = NumberOutput.outputLong(var1, this._outputBuffer, this._outputTail);
        this._outputBuffer[this._outputTail++] = '"';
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

        this._outputBuffer[this._outputTail++] = '"';
        this.writeRaw(var1.toString());
        if (this._outputTail >= this._outputEnd) {
            this._flushBuffer();
        }

        this._outputBuffer[this._outputTail++] = '"';
    }

    @Override
    public void writeBoolean(boolean var1) {
        this._verifyValueWrite("write boolean value");
        if (this._outputTail + 5 >= this._outputEnd) {
            this._flushBuffer();
        }

        int var2 = this._outputTail;
        char[] var3 = this._outputBuffer;
        if (var1) {
            var3[var2] = 't';
            var3[++var2] = 'r';
            var3[++var2] = 'u';
            var3[++var2] = 'e';
        } else {
            var3[var2] = 'f';
            var3[++var2] = 'a';
            var3[++var2] = 'l';
            var3[++var2] = 's';
            var3[++var2] = 'e';
        }

        this._outputTail = var2 + 1;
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

            this._outputBuffer[this._outputTail] = (char)var3;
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
        if (this._writer != null && this.isEnabled(JsonGenerator$Feature.FLUSH_PASSED_TO_STREAM)) {
            this._writer.flush();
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
        if (this._writer != null) {
            if (this._ioContext.isResourceManaged() || this.isEnabled(JsonGenerator$Feature.AUTO_CLOSE_TARGET)) {
                this._writer.close();
            } else if (this.isEnabled(JsonGenerator$Feature.FLUSH_PASSED_TO_STREAM)) {
                this._writer.flush();
            }
        }

        this._releaseBuffers();
    }

    @Override
    protected void _releaseBuffers() {
        char[] var1 = this._outputBuffer;
        if (var1 != null) {
            this._outputBuffer = null;
            this._ioContext.releaseConcatBuffer(var1);
        }
    }

    private void _writeString(String var1) {
        int var2 = var1.length();
        if (var2 > this._outputEnd) {
            this._writeLongString(var1);
        } else {
            if (this._outputTail + var2 > this._outputEnd) {
                this._flushBuffer();
            }

            var1.getChars(0, var2, this._outputBuffer, this._outputTail);
            if (this._characterEscapes != null) {
                this._writeStringCustom(var2);
            } else if (this._maximumNonEscapedChar != 0) {
                this._writeStringASCII(var2, this._maximumNonEscapedChar);
            } else {
                this._writeString2(var2);
            }
        }
    }

    private void _writeString2(int var1) {
        int var2 = this._outputTail + var1;
        int[] var3 = this._outputEscapes;
        int var4 = var3.length;

        label26:
        while (this._outputTail < var2) {
            do {
                int var5 = this._outputBuffer[this._outputTail];
                if (var5 < var4 && var3[var5] != 0) {
                    var5 = this._outputTail - this._outputHead;
                    if (var5 > 0) {
                        this._writer.write(this._outputBuffer, this._outputHead, var5);
                    }

                    char var6 = this._outputBuffer[this._outputTail++];
                    this._prependOrWriteCharacterEscape(var6, var3[var6]);
                    continue label26;
                }
            } while (++this._outputTail < var2);

            return;
        }
    }

    private void _writeLongString(String var1) {
        this._flushBuffer();
        int var2 = var1.length();
        int var3 = 0;

        do {
            int var4 = this._outputEnd;
            int var5 = var3 + var4 > var2 ? var2 - var3 : var4;
            var1.getChars(var3, var3 + var5, this._outputBuffer, 0);
            if (this._characterEscapes != null) {
                this._writeSegmentCustom(var5);
            } else if (this._maximumNonEscapedChar != 0) {
                this._writeSegmentASCII(var5, this._maximumNonEscapedChar);
            } else {
                this._writeSegment(var5);
            }

            var3 += var5;
        } while (var3 < var2);
    }

    private final void _writeSegment(int var1) {
        int[] var2 = this._outputEscapes;
        int var3 = var2.length;
        int var4 = 0;
        int var5 = var4;

        while (var4 < var1) {
            char var6;
            do {
                var6 = this._outputBuffer[var4];
            } while ((var6 >= var3 || var2[var6] == 0) && ++var4 < var1);

            int var7 = var4 - var5;
            if (var7 > 0) {
                this._writer.write(this._outputBuffer, var5, var7);
                if (var4 >= var1) {
                    break;
                }
            }

            var5 = this._prependOrWriteCharacterEscape(this._outputBuffer, ++var4, var1, var6, var2[var6]);
        }
    }

    private final void _writeString(char[] var1, int var2, int var3) {
        if (this._characterEscapes != null) {
            this._writeStringCustom(var1, var2, var3);
        } else if (this._maximumNonEscapedChar != 0) {
            this._writeStringASCII(var1, var2, var3, this._maximumNonEscapedChar);
        } else {
            var3 += var2;
            int[] var4 = this._outputEscapes;
            int var5 = var4.length;

            while (var2 < var3) {
                int var6 = var2;

                char var7;
                do {
                    var7 = var1[var2];
                } while ((var7 >= var5 || var4[var7] == 0) && ++var2 < var3);

                var7 = var2 - var6;
                if (var7 < 32) {
                    if (this._outputTail + var7 > this._outputEnd) {
                        this._flushBuffer();
                    }

                    if (var7 > 0) {
                        System.arraycopy(var1, var6, this._outputBuffer, this._outputTail, var7);
                        this._outputTail += var7;
                    }
                } else {
                    this._flushBuffer();
                    this._writer.write(var1, var6, var7);
                }

                if (var2 >= var3) {
                    break;
                }

                char var8 = var1[var2++];
                this._appendCharacterEscape(var8, var4[var8]);
            }
        }
    }

    private void _writeStringASCII(int var1, int var2) {
        int var3 = this._outputTail + var1;
        int[] var4 = this._outputEscapes;
        int var5 = Math.min(var4.length, var2 + 1);
        int var6 = 0;

        while (this._outputTail < var3) {
            char var7;
            while (true) {
                var7 = this._outputBuffer[this._outputTail];
                if (var7 < var5) {
                    var6 = var4[var7];
                    if (var6 != 0) {
                        break;
                    }
                } else if (var7 > var2) {
                    var6 = -1;
                    break;
                }

                if (++this._outputTail >= var3) {
                    return;
                }
            }

            int var8 = this._outputTail - this._outputHead;
            if (var8 > 0) {
                this._writer.write(this._outputBuffer, this._outputHead, var8);
            }

            this._outputTail++;
            this._prependOrWriteCharacterEscape(var7, var6);
        }
    }

    private final void _writeSegmentASCII(int var1, int var2) {
        int[] var3 = this._outputEscapes;
        int var4 = Math.min(var3.length, var2 + 1);
        int var5 = 0;
        int var6 = 0;
        int var7 = var5;

        while (var5 < var1) {
            char var8;
            do {
                var8 = this._outputBuffer[var5];
                if (var8 < var4) {
                    var6 = var3[var8];
                    if (var6 != 0) {
                        break;
                    }
                } else if (var8 > var2) {
                    var6 = -1;
                    break;
                }
            } while (++var5 < var1);

            int var9 = var5 - var7;
            if (var9 > 0) {
                this._writer.write(this._outputBuffer, var7, var9);
                if (var5 >= var1) {
                    break;
                }
            }

            var7 = this._prependOrWriteCharacterEscape(this._outputBuffer, ++var5, var1, var8, var6);
        }
    }

    private final void _writeStringASCII(char[] var1, int var2, int var3, int var4) {
        var3 += var2;
        int[] var5 = this._outputEscapes;
        int var6 = Math.min(var5.length, var4 + 1);
        int var7 = 0;

        while (var2 < var3) {
            int var8 = var2;

            char var9;
            do {
                var9 = var1[var2];
                if (var9 < var6) {
                    var7 = var5[var9];
                    if (var7 != 0) {
                        break;
                    }
                } else if (var9 > var4) {
                    var7 = -1;
                    break;
                }
            } while (++var2 < var3);

            int var10 = var2 - var8;
            if (var10 < 32) {
                if (this._outputTail + var10 > this._outputEnd) {
                    this._flushBuffer();
                }

                if (var10 > 0) {
                    System.arraycopy(var1, var8, this._outputBuffer, this._outputTail, var10);
                    this._outputTail += var10;
                }
            } else {
                this._flushBuffer();
                this._writer.write(var1, var8, var10);
            }

            if (var2 >= var3) {
                break;
            }

            var2++;
            this._appendCharacterEscape(var9, var7);
        }
    }

    private void _writeStringCustom(int var1) {
        int var2 = this._outputTail + var1;
        int[] var3 = this._outputEscapes;
        int var4 = this._maximumNonEscapedChar < 1 ? 65535 : this._maximumNonEscapedChar;
        int var5 = Math.min(var3.length, var4 + 1);
        int var6 = 0;
        CharacterEscapes var7 = this._characterEscapes;

        while (this._outputTail < var2) {
            char var8;
            while (true) {
                var8 = this._outputBuffer[this._outputTail];
                if (var8 < var5) {
                    var6 = var3[var8];
                    if (var6 != 0) {
                        break;
                    }
                } else {
                    if (var8 > var4) {
                        var6 = -1;
                        break;
                    }

                    if ((this._currentEscape = var7.getEscapeSequence(var8)) != null) {
                        var6 = -2;
                        break;
                    }
                }

                if (++this._outputTail >= var2) {
                    return;
                }
            }

            int var9 = this._outputTail - this._outputHead;
            if (var9 > 0) {
                this._writer.write(this._outputBuffer, this._outputHead, var9);
            }

            this._outputTail++;
            this._prependOrWriteCharacterEscape(var8, var6);
        }
    }

    private final void _writeSegmentCustom(int var1) {
        int[] var2 = this._outputEscapes;
        int var3 = this._maximumNonEscapedChar < 1 ? 65535 : this._maximumNonEscapedChar;
        int var4 = Math.min(var2.length, var3 + 1);
        CharacterEscapes var5 = this._characterEscapes;
        int var6 = 0;
        int var7 = 0;
        int var8 = var6;

        while (var6 < var1) {
            char var9;
            do {
                var9 = this._outputBuffer[var6];
                if (var9 < var4) {
                    var7 = var2[var9];
                    if (var7 != 0) {
                        break;
                    }
                } else {
                    if (var9 > var3) {
                        var7 = -1;
                        break;
                    }

                    if ((this._currentEscape = var5.getEscapeSequence(var9)) != null) {
                        var7 = -2;
                        break;
                    }
                }
            } while (++var6 < var1);

            int var10 = var6 - var8;
            if (var10 > 0) {
                this._writer.write(this._outputBuffer, var8, var10);
                if (var6 >= var1) {
                    break;
                }
            }

            var8 = this._prependOrWriteCharacterEscape(this._outputBuffer, ++var6, var1, var9, var7);
        }
    }

    private final void _writeStringCustom(char[] var1, int var2, int var3) {
        var3 += var2;
        int[] var4 = this._outputEscapes;
        int var5 = this._maximumNonEscapedChar < 1 ? 65535 : this._maximumNonEscapedChar;
        int var6 = Math.min(var4.length, var5 + 1);
        CharacterEscapes var7 = this._characterEscapes;
        int var8 = 0;

        while (var2 < var3) {
            int var9 = var2;

            char var10;
            do {
                var10 = var1[var2];
                if (var10 < var6) {
                    var8 = var4[var10];
                    if (var8 != 0) {
                        break;
                    }
                } else {
                    if (var10 > var5) {
                        var8 = -1;
                        break;
                    }

                    if ((this._currentEscape = var7.getEscapeSequence(var10)) != null) {
                        var8 = -2;
                        break;
                    }
                }
            } while (++var2 < var3);

            int var11 = var2 - var9;
            if (var11 < 32) {
                if (this._outputTail + var11 > this._outputEnd) {
                    this._flushBuffer();
                }

                if (var11 > 0) {
                    System.arraycopy(var1, var9, this._outputBuffer, this._outputTail, var11);
                    this._outputTail += var11;
                }
            } else {
                this._flushBuffer();
                this._writer.write(var1, var9, var11);
            }

            if (var2 >= var3) {
                break;
            }

            var2++;
            this._appendCharacterEscape(var10, var8);
        }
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
                this._outputBuffer[this._outputTail++] = '\\';
                this._outputBuffer[this._outputTail++] = 'n';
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

    private final void _writeNull() {
        if (this._outputTail + 4 >= this._outputEnd) {
            this._flushBuffer();
        }

        int var1 = this._outputTail;
        char[] var2 = this._outputBuffer;
        var2[var1] = 'n';
        var2[++var1] = 'u';
        var2[++var1] = 'l';
        var2[++var1] = 'l';
        this._outputTail = var1 + 1;
    }

    private final void _prependOrWriteCharacterEscape(char var1, int var2) {
        if (var2 >= 0) {
            if (this._outputTail >= 2) {
                int var9 = this._outputTail - 2;
                this._outputHead = var9;
                this._outputBuffer[var9++] = '\\';
                this._outputBuffer[var9] = (char)var2;
            } else {
                char[] var8 = this._entityBuffer;
                if (var8 == null) {
                    var8 = this._allocateEntityBuffer();
                }

                this._outputHead = this._outputTail;
                var8[1] = (char)var2;
                this._writer.write(var8, 0, 2);
            }
        } else if (var2 != -2) {
            if (this._outputTail >= 6) {
                char[] var7 = this._outputBuffer;
                int var12 = this._outputTail - 6;
                this._outputHead = var12;
                var7[var12] = '\\';
                var7[++var12] = 'u';
                if (var1 > 255) {
                    int var20 = var1 >> '\b' & 0xFF;
                    var7[++var12] = HEX_CHARS[var20 >> 4];
                    var7[++var12] = HEX_CHARS[var20 & 15];
                    var1 = (char)(var1 & 0xFF);
                } else {
                    var7[++var12] = '0';
                    var7[++var12] = '0';
                }

                var7[++var12] = HEX_CHARS[var1 >> 4];
                var7[++var12] = HEX_CHARS[var1 & 15];
            } else {
                char[] var6 = this._entityBuffer;
                if (var6 == null) {
                    var6 = this._allocateEntityBuffer();
                }

                this._outputHead = this._outputTail;
                if (var1 > 255) {
                    int var11 = var1 >> '\b' & 0xFF;
                    int var19 = var1 & 255;
                    var6[10] = HEX_CHARS[var11 >> 4];
                    var6[11] = HEX_CHARS[var11 & 15];
                    var6[12] = HEX_CHARS[var19 >> 4];
                    var6[13] = HEX_CHARS[var19 & 15];
                    this._writer.write(var6, 8, 6);
                } else {
                    var6[6] = HEX_CHARS[var1 >> 4];
                    var6[7] = HEX_CHARS[var1 & 15];
                    this._writer.write(var6, 2, 6);
                }
            }
        } else {
            String var3;
            if (this._currentEscape == null) {
                var3 = this._characterEscapes.getEscapeSequence(var1).getValue();
            } else {
                var3 = this._currentEscape.getValue();
                this._currentEscape = null;
            }

            int var4 = var3.length();
            if (this._outputTail >= var4) {
                int var5 = this._outputTail - var4;
                this._outputHead = var5;
                var3.getChars(0, var4, this._outputBuffer, var5);
            } else {
                this._outputHead = this._outputTail;
                this._writer.write(var3);
            }
        }
    }

    private final int _prependOrWriteCharacterEscape(char[] var1, int var2, int var3, char var4, int var5) {
        if (var5 >= 0) {
            if (var2 > 1 && var2 < var3) {
                var2 -= 2;
                var1[var2] = '\\';
                var1[var2 + 1] = (char)var5;
            } else {
                char[] var18 = this._entityBuffer;
                if (var18 == null) {
                    var18 = this._allocateEntityBuffer();
                }

                var18[1] = (char)var5;
                this._writer.write(var18, 0, 2);
            }

            return var2;
        } else if (var5 != -2) {
            if (var2 > 5 && var2 < var3) {
                var2 -= 6;
                var1[var2++] = '\\';
                var1[var2++] = 'u';
                if (var4 > 255) {
                    int var17 = var4 >> '\b' & 0xFF;
                    var1[var2++] = HEX_CHARS[var17 >> 4];
                    var1[var2++] = HEX_CHARS[var17 & 15];
                    var4 = (char)(var4 & 0xFF);
                } else {
                    var1[var2++] = '0';
                    var1[var2++] = '0';
                }

                var1[var2++] = HEX_CHARS[var4 >> 4];
                var1[var2] = HEX_CHARS[var4 & 15];
                var2 -= 5;
            } else {
                char[] var16 = this._entityBuffer;
                if (var16 == null) {
                    var16 = this._allocateEntityBuffer();
                }

                this._outputHead = this._outputTail;
                if (var4 > 255) {
                    int var19 = var4 >> '\b' & 0xFF;
                    int var8 = var4 & 255;
                    var16[10] = HEX_CHARS[var19 >> 4];
                    var16[11] = HEX_CHARS[var19 & 15];
                    var16[12] = HEX_CHARS[var8 >> 4];
                    var16[13] = HEX_CHARS[var8 & 15];
                    this._writer.write(var16, 8, 6);
                } else {
                    var16[6] = HEX_CHARS[var4 >> 4];
                    var16[7] = HEX_CHARS[var4 & 15];
                    this._writer.write(var16, 2, 6);
                }
            }

            return var2;
        } else {
            String var6;
            if (this._currentEscape == null) {
                var6 = this._characterEscapes.getEscapeSequence(var4).getValue();
            } else {
                var6 = this._currentEscape.getValue();
                this._currentEscape = null;
            }

            int var7 = var6.length();
            if (var2 >= var7 && var2 < var3) {
                var2 -= var7;
                var6.getChars(0, var7, var1, var2);
            } else {
                this._writer.write(var6);
            }

            return var2;
        }
    }

    private final void _appendCharacterEscape(char var1, int var2) {
        if (var2 >= 0) {
            if (this._outputTail + 2 > this._outputEnd) {
                this._flushBuffer();
            }

            this._outputBuffer[this._outputTail++] = '\\';
            this._outputBuffer[this._outputTail++] = (char)var2;
        } else if (var2 != -2) {
            if (this._outputTail + 2 > this._outputEnd) {
                this._flushBuffer();
            }

            int var6 = this._outputTail;
            char[] var13 = this._outputBuffer;
            var13[var6++] = '\\';
            var13[var6++] = 'u';
            if (var1 > 255) {
                int var5 = var1 >> '\b' & 0xFF;
                var13[var6++] = HEX_CHARS[var5 >> 4];
                var13[var6++] = HEX_CHARS[var5 & 15];
                var1 = (char)(var1 & 0xFF);
            } else {
                var13[var6++] = '0';
                var13[var6++] = '0';
            }

            var13[var6++] = HEX_CHARS[var1 >> 4];
            var13[var6] = HEX_CHARS[var1 & 15];
            this._outputTail = var6;
        } else {
            String var3;
            if (this._currentEscape == null) {
                var3 = this._characterEscapes.getEscapeSequence(var1).getValue();
            } else {
                var3 = this._currentEscape.getValue();
                this._currentEscape = null;
            }

            int var4 = var3.length();
            if (this._outputTail + var4 > this._outputEnd) {
                this._flushBuffer();
                if (var4 > this._outputEnd) {
                    this._writer.write(var3);
                    return;
                }
            }

            var3.getChars(0, var4, this._outputBuffer, this._outputTail);
            this._outputTail += var4;
        }
    }

    private char[] _allocateEntityBuffer() {
        char[] var1 = new char[14];
        var1[0] = '\\';
        var1[2] = '\\';
        var1[3] = 'u';
        var1[4] = '0';
        var1[5] = '0';
        var1[8] = '\\';
        var1[9] = 'u';
        this._entityBuffer = var1;
        return var1;
    }

    protected final void _flushBuffer() {
        int var1 = this._outputTail - this._outputHead;
        if (var1 > 0) {
            int var2 = this._outputHead;
            this._outputTail = this._outputHead = 0;
            this._writer.write(this._outputBuffer, var2, var1);
        }
    }
}


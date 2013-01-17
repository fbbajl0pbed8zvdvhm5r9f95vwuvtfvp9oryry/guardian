package com.fasterxml.jackson.core;

import com.fasterxml.jackson.core.io.CharacterEscapes;
import java.io.Closeable;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JsonGenerator implements Versioned, Closeable {
    protected PrettyPrinter _cfgPrettyPrinter;

    public void setSchema(FormatSchema var1) {
        throw new UnsupportedOperationException(
            "Generator of type " + this.getClass().getName() + " does not support schema of type '" + var1.getSchemaType() + "'"
        );
    }

    public FormatSchema getSchema() {
        return null;
    }

    public boolean canUseSchema(FormatSchema var1) {
        return false;
    }

    @Override
    public abstract Version version();

    public Object getOutputTarget() {
        return null;
    }

    public abstract JsonGenerator enable(JsonGenerator$Feature feature);

    public abstract JsonGenerator disable(JsonGenerator$Feature feature);

    public final JsonGenerator configure(JsonGenerator$Feature var1, boolean var2) {
        if (var2) {
            this.enable(var1);
        } else {
            this.disable(var1);
        }

        return this;
    }

    public abstract boolean isEnabled(JsonGenerator$Feature feature);

    public abstract JsonGenerator setCodec(ObjectCodec objectCodec);

    public abstract ObjectCodec getCodec();

    public JsonGenerator setPrettyPrinter(PrettyPrinter var1) {
        this._cfgPrettyPrinter = var1;
        return this;
    }

    public abstract JsonGenerator useDefaultPrettyPrinter();

    public JsonGenerator setHighestNonEscapedChar(int var1) {
        return this;
    }

    public int getHighestEscapedChar() {
        return 0;
    }

    public CharacterEscapes getCharacterEscapes() {
        return null;
    }

    public JsonGenerator setCharacterEscapes(CharacterEscapes var1) {
        return this;
    }

    public abstract void writeStartArray();

    public abstract void writeEndArray();

    public abstract void writeStartObject();

    public abstract void writeEndObject();

    public abstract void writeFieldName(String string);

    public abstract void writeFieldName(SerializableString serializableString);

    public abstract void writeString(String string);

    public abstract void writeString(char[] cs, int i, int j);

    public abstract void writeString(SerializableString serializableString);

    public abstract void writeRawUTF8String(byte[] bs, int i, int j);

    public abstract void writeUTF8String(byte[] bs, int i, int j);

    public abstract void writeRaw(String string);

    public abstract void writeRaw(String string, int i, int j);

    public abstract void writeRaw(char[] cs, int i, int j);

    public abstract void writeRaw(char c);

    public abstract void writeRawValue(String string);

    public abstract void writeRawValue(String string, int i, int j);

    public abstract void writeRawValue(char[] cs, int i, int j);

    public abstract void writeBinary(Base64Variant base64Variant, byte[] bs, int i, int j);

    public void writeBinary(byte[] var1, int var2, int var3) {
        this.writeBinary(Base64Variants.getDefaultVariant(), var1, var2, var3);
    }

    public void writeBinary(byte[] var1) {
        this.writeBinary(Base64Variants.getDefaultVariant(), var1, 0, var1.length);
    }

    public abstract void writeNumber(int i);

    public abstract void writeNumber(long l);

    public abstract void writeNumber(BigInteger bigInteger);

    public abstract void writeNumber(double d);

    public abstract void writeNumber(float f);

    public abstract void writeNumber(BigDecimal bigDecimal);

    public abstract void writeNumber(String string);

    public abstract void writeBoolean(boolean bl);

    public abstract void writeNull();

    public abstract void writeObject(Object object);

    public abstract void writeTree(TreeNode treeNode);

    public void writeStringField(String var1, String var2) {
        this.writeFieldName(var1);
        this.writeString(var2);
    }

    public final void writeBooleanField(String var1, boolean var2) {
        this.writeFieldName(var1);
        this.writeBoolean(var2);
    }

    public final void writeNullField(String var1) {
        this.writeFieldName(var1);
        this.writeNull();
    }

    public final void writeNumberField(String var1, int var2) {
        this.writeFieldName(var1);
        this.writeNumber(var2);
    }

    public final void writeNumberField(String var1, long var2) {
        this.writeFieldName(var1);
        this.writeNumber(var2);
    }

    public final void writeNumberField(String var1, double var2) {
        this.writeFieldName(var1);
        this.writeNumber(var2);
    }

    public final void writeNumberField(String var1, float var2) {
        this.writeFieldName(var1);
        this.writeNumber(var2);
    }

    public final void writeNumberField(String var1, BigDecimal var2) {
        this.writeFieldName(var1);
        this.writeNumber(var2);
    }

    public final void writeBinaryField(String var1, byte[] var2) {
        this.writeFieldName(var1);
        this.writeBinary(var2);
    }

    public final void writeArrayFieldStart(String var1) {
        this.writeFieldName(var1);
        this.writeStartArray();
    }

    public final void writeObjectFieldStart(String var1) {
        this.writeFieldName(var1);
        this.writeStartObject();
    }

    public final void writeObjectField(String var1, Object var2) {
        this.writeFieldName(var1);
        this.writeObject(var2);
    }

    public abstract void copyCurrentEvent(JsonParser jsonParser);

    public abstract void copyCurrentStructure(JsonParser jsonParser);

    public abstract JsonStreamContext getOutputContext();

    public abstract void flush();

    public abstract boolean isClosed();

    @Override
    public abstract void close();
}


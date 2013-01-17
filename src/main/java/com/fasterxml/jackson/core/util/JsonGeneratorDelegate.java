package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.FormatSchema;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.core.Version;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonGeneratorDelegate extends JsonGenerator {
    protected JsonGenerator delegate;

    public JsonGeneratorDelegate(JsonGenerator var1) {
        this.delegate = var1;
    }

    @Override
    public void close() {
        this.delegate.close();
    }

    @Override
    public void copyCurrentEvent(JsonParser var1) {
        this.delegate.copyCurrentEvent(var1);
    }

    @Override
    public void copyCurrentStructure(JsonParser var1) {
        this.delegate.copyCurrentStructure(var1);
    }

    @Override
    public JsonGenerator disable(JsonGenerator$Feature var1) {
        return this.delegate.disable(var1);
    }

    @Override
    public JsonGenerator enable(JsonGenerator$Feature var1) {
        return this.delegate.enable(var1);
    }

    @Override
    public void flush() {
        this.delegate.flush();
    }

    @Override
    public ObjectCodec getCodec() {
        return this.delegate.getCodec();
    }

    @Override
    public JsonStreamContext getOutputContext() {
        return this.delegate.getOutputContext();
    }

    @Override
    public void setSchema(FormatSchema var1) {
        this.delegate.setSchema(var1);
    }

    @Override
    public boolean canUseSchema(FormatSchema var1) {
        return this.delegate.canUseSchema(var1);
    }

    @Override
    public Version version() {
        return this.delegate.version();
    }

    @Override
    public Object getOutputTarget() {
        return this.delegate.getOutputTarget();
    }

    @Override
    public boolean isClosed() {
        return this.delegate.isClosed();
    }

    @Override
    public boolean isEnabled(JsonGenerator$Feature var1) {
        return this.delegate.isEnabled(var1);
    }

    @Override
    public JsonGenerator setCodec(ObjectCodec var1) {
        this.delegate.setCodec(var1);
        return this;
    }

    @Override
    public JsonGenerator useDefaultPrettyPrinter() {
        this.delegate.useDefaultPrettyPrinter();
        return this;
    }

    @Override
    public void writeBinary(Base64Variant var1, byte[] var2, int var3, int var4) {
        this.delegate.writeBinary(var1, var2, var3, var4);
    }

    @Override
    public void writeBoolean(boolean var1) {
        this.delegate.writeBoolean(var1);
    }

    @Override
    public void writeEndArray() {
        this.delegate.writeEndArray();
    }

    @Override
    public void writeEndObject() {
        this.delegate.writeEndObject();
    }

    @Override
    public void writeFieldName(String var1) {
        this.delegate.writeFieldName(var1);
    }

    @Override
    public void writeFieldName(SerializableString var1) {
        this.delegate.writeFieldName(var1);
    }

    @Override
    public void writeNull() {
        this.delegate.writeNull();
    }

    @Override
    public void writeNumber(int var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeNumber(long var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeNumber(BigInteger var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeNumber(double var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeNumber(float var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeNumber(BigDecimal var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeNumber(String var1) {
        this.delegate.writeNumber(var1);
    }

    @Override
    public void writeObject(Object var1) {
        this.delegate.writeObject(var1);
    }

    @Override
    public void writeRaw(String var1) {
        this.delegate.writeRaw(var1);
    }

    @Override
    public void writeRaw(String var1, int var2, int var3) {
        this.delegate.writeRaw(var1, var2, var3);
    }

    @Override
    public void writeRaw(char[] var1, int var2, int var3) {
        this.delegate.writeRaw(var1, var2, var3);
    }

    @Override
    public void writeRaw(char var1) {
        this.delegate.writeRaw(var1);
    }

    @Override
    public void writeRawValue(String var1) {
        this.delegate.writeRawValue(var1);
    }

    @Override
    public void writeRawValue(String var1, int var2, int var3) {
        this.delegate.writeRawValue(var1, var2, var3);
    }

    @Override
    public void writeRawValue(char[] var1, int var2, int var3) {
        this.delegate.writeRawValue(var1, var2, var3);
    }

    @Override
    public void writeStartArray() {
        this.delegate.writeStartArray();
    }

    @Override
    public void writeStartObject() {
        this.delegate.writeStartObject();
    }

    @Override
    public void writeString(String var1) {
        this.delegate.writeString(var1);
    }

    @Override
    public void writeString(char[] var1, int var2, int var3) {
        this.delegate.writeString(var1, var2, var3);
    }

    @Override
    public void writeString(SerializableString var1) {
        this.delegate.writeString(var1);
    }

    @Override
    public void writeRawUTF8String(byte[] var1, int var2, int var3) {
        this.delegate.writeRawUTF8String(var1, var2, var3);
    }

    @Override
    public void writeUTF8String(byte[] var1, int var2, int var3) {
        this.delegate.writeUTF8String(var1, var2, var3);
    }

    @Override
    public void writeTree(TreeNode var1) {
        this.delegate.writeTree(var1);
    }
}


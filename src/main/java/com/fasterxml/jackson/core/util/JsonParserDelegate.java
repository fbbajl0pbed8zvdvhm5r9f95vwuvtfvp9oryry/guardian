package com.fasterxml.jackson.core.util;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.FormatSchema;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.Version;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonParserDelegate extends JsonParser {
    protected JsonParser delegate;

    public JsonParserDelegate(JsonParser var1) {
        this.delegate = var1;
    }

    @Override
    public void setCodec(ObjectCodec var1) {
        this.delegate.setCodec(var1);
    }

    @Override
    public ObjectCodec getCodec() {
        return this.delegate.getCodec();
    }

    @Override
    public JsonParser enable(JsonParser$Feature var1) {
        this.delegate.enable(var1);
        return this;
    }

    @Override
    public JsonParser disable(JsonParser$Feature var1) {
        this.delegate.disable(var1);
        return this;
    }

    @Override
    public boolean isEnabled(JsonParser$Feature var1) {
        return this.delegate.isEnabled(var1);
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
    public Object getInputSource() {
        return this.delegate.getInputSource();
    }

    @Override
    public void close() {
        this.delegate.close();
    }

    @Override
    public boolean isClosed() {
        return this.delegate.isClosed();
    }

    @Override
    public JsonToken getCurrentToken() {
        return this.delegate.getCurrentToken();
    }

    @Override
    public boolean hasCurrentToken() {
        return this.delegate.hasCurrentToken();
    }

    @Override
    public String getCurrentName() {
        return this.delegate.getCurrentName();
    }

    @Override
    public JsonLocation getCurrentLocation() {
        return this.delegate.getCurrentLocation();
    }

    @Override
    public JsonStreamContext getParsingContext() {
        return this.delegate.getParsingContext();
    }

    @Override
    public void clearCurrentToken() {
        this.delegate.clearCurrentToken();
    }

    @Override
    public JsonToken getLastClearedToken() {
        return this.delegate.getLastClearedToken();
    }

    @Override
    public void overrideCurrentName(String var1) {
        this.delegate.overrideCurrentName(var1);
    }

    @Override
    public String getText() {
        return this.delegate.getText();
    }

    @Override
    public boolean hasTextCharacters() {
        return this.delegate.hasTextCharacters();
    }

    @Override
    public char[] getTextCharacters() {
        return this.delegate.getTextCharacters();
    }

    @Override
    public int getTextLength() {
        return this.delegate.getTextLength();
    }

    @Override
    public int getTextOffset() {
        return this.delegate.getTextOffset();
    }

    @Override
    public BigInteger getBigIntegerValue() {
        return this.delegate.getBigIntegerValue();
    }

    @Override
    public boolean getBooleanValue() {
        return this.delegate.getBooleanValue();
    }

    @Override
    public byte getByteValue() {
        return this.delegate.getByteValue();
    }

    @Override
    public short getShortValue() {
        return this.delegate.getShortValue();
    }

    @Override
    public BigDecimal getDecimalValue() {
        return this.delegate.getDecimalValue();
    }

    @Override
    public double getDoubleValue() {
        return this.delegate.getDoubleValue();
    }

    @Override
    public float getFloatValue() {
        return this.delegate.getFloatValue();
    }

    @Override
    public int getIntValue() {
        return this.delegate.getIntValue();
    }

    @Override
    public long getLongValue() {
        return this.delegate.getLongValue();
    }

    @Override
    public JsonParser$NumberType getNumberType() {
        return this.delegate.getNumberType();
    }

    @Override
    public Number getNumberValue() {
        return this.delegate.getNumberValue();
    }

    @Override
    public Object getEmbeddedObject() {
        return this.delegate.getEmbeddedObject();
    }

    @Override
    public byte[] getBinaryValue(Base64Variant var1) {
        return this.delegate.getBinaryValue(var1);
    }

    @Override
    public JsonLocation getTokenLocation() {
        return this.delegate.getTokenLocation();
    }

    @Override
    public JsonToken nextToken() {
        return this.delegate.nextToken();
    }

    @Override
    public JsonToken nextValue() {
        return this.delegate.nextValue();
    }

    @Override
    public JsonParser skipChildren() {
        this.delegate.skipChildren();
        return this;
    }
}


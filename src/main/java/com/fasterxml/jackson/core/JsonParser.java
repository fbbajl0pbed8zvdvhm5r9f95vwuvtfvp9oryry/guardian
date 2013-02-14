package com.fasterxml.jackson.core;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.Closeable;
import java.io.OutputStream;
import java.io.Writer;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JsonParser implements Versioned, Closeable {
    private static final int MIN_BYTE_I = -128;
    private static final int MAX_BYTE_I = 255;
    private static final int MIN_SHORT_I = -32768;
    private static final int MAX_SHORT_I = 32767;
    protected int _features;

    public JsonParser() {
    }

    public JsonParser(int var1) {
        this._features = var1;
    }

    public abstract ObjectCodec getCodec();

    public abstract void setCodec(ObjectCodec objectCodec);

    public void setSchema(FormatSchema var1) {
        throw new UnsupportedOperationException(
            "Parser of type " + this.getClass().getName() + " does not support schema of type '" + var1.getSchemaType() + "'"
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

    public Object getInputSource() {
        return null;
    }

    @Override
    public abstract void close();

    public int releaseBuffered(OutputStream var1) {
        return -1;
    }

    public int releaseBuffered(Writer var1) {
        return -1;
    }

    public JsonParser enable(JsonParser$Feature var1) {
        this._features = this._features | var1.getMask();
        return this;
    }

    public JsonParser disable(JsonParser$Feature var1) {
        this._features = this._features & ~var1.getMask();
        return this;
    }

    public JsonParser configure(JsonParser$Feature var1, boolean var2) {
        if (var2) {
            this.enable(var1);
        } else {
            this.disable(var1);
        }

        return this;
    }

    public boolean isEnabled(JsonParser$Feature var1) {
        return (this._features & var1.getMask()) != 0;
    }

    public abstract JsonToken nextToken();

    public abstract JsonToken nextValue();

    public boolean nextFieldName(SerializableString var1) {
        return this.nextToken() == JsonToken.FIELD_NAME && var1.getValue().equals(this.getCurrentName());
    }

    public String nextTextValue() {
        return this.nextToken() == JsonToken.VALUE_STRING ? this.getText() : null;
    }

    public int nextIntValue(int var1) {
        return this.nextToken() == JsonToken.VALUE_NUMBER_INT ? this.getIntValue() : var1;
    }

    public long nextLongValue(long var1) {
        return this.nextToken() == JsonToken.VALUE_NUMBER_INT ? this.getLongValue() : var1;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public Boolean nextBooleanValue() {
        switch (this.nextToken()) {
            case VALUE_TRUE:
                return Boolean.TRUE;
            case VALUE_FALSE:
                return Boolean.FALSE;
            default:
                return null;
        }
    }

    public abstract JsonParser skipChildren();

    public abstract boolean isClosed();

    public abstract JsonToken getCurrentToken();

    public abstract boolean hasCurrentToken();

    public abstract String getCurrentName();

    public abstract JsonStreamContext getParsingContext();

    public abstract JsonLocation getTokenLocation();

    public abstract JsonLocation getCurrentLocation();

    public boolean isExpectedStartArrayToken() {
        return this.getCurrentToken() == JsonToken.START_ARRAY;
    }

    public abstract void clearCurrentToken();

    public abstract JsonToken getLastClearedToken();

    public abstract void overrideCurrentName(String string);

    public abstract String getText();

    public abstract char[] getTextCharacters();

    public abstract int getTextLength();

    public abstract int getTextOffset();

    public abstract boolean hasTextCharacters();

    public abstract Number getNumberValue();

    public abstract JsonParser$NumberType getNumberType();

    public byte getByteValue() {
        int var1 = this.getIntValue();
        if (var1 >= -128 && var1 <= 255) {
            return (byte)var1;
        } else {
            throw this._constructError("Numeric value (" + this.getText() + ") out of range of Java byte");
        }
    }

    public short getShortValue() {
        int var1 = this.getIntValue();
        if (var1 >= -32768 && var1 <= 32767) {
            return (short)var1;
        } else {
            throw this._constructError("Numeric value (" + this.getText() + ") out of range of Java short");
        }
    }

    public abstract int getIntValue();

    public abstract long getLongValue();

    public abstract BigInteger getBigIntegerValue();

    public abstract float getFloatValue();

    public abstract double getDoubleValue();

    public abstract BigDecimal getDecimalValue();

    public boolean getBooleanValue() {
        JsonToken var1 = this.getCurrentToken();
        if (var1 == JsonToken.VALUE_TRUE) {
            return true;
        } else if (var1 == JsonToken.VALUE_FALSE) {
            return false;
        } else {
            throw new JsonParseException("Current token (" + var1 + ") not of boolean type", this.getCurrentLocation());
        }
    }

    public abstract Object getEmbeddedObject();

    public abstract byte[] getBinaryValue(Base64Variant base64Variant);

    public byte[] getBinaryValue() {
        return this.getBinaryValue(Base64Variants.getDefaultVariant());
    }

    public int getValueAsInt() {
        return this.getValueAsInt(0);
    }

    public int getValueAsInt(int var1) {
        return var1;
    }

    public long getValueAsLong() {
        return this.getValueAsLong(0L);
    }

    public long getValueAsLong(long var1) {
        return var1;
    }

    public double getValueAsDouble() {
        return this.getValueAsDouble(0.0);
    }

    public double getValueAsDouble(double var1) {
        return var1;
    }

    public boolean getValueAsBoolean() {
        return this.getValueAsBoolean(false);
    }

    public boolean getValueAsBoolean(boolean var1) {
        return var1;
    }

    public <T> T readValueAs(Class<T> var1) {
        ObjectCodec var2 = this.getCodec();
        if (var2 == null) {
            throw new IllegalStateException("No ObjectCodec defined for the parser, can not deserialize JSON into Java objects");
        } else {
            return var2.readValue(this, var1);
        }
    }

    public <T> T readValueAs(TypeReference<?> var1) {
        ObjectCodec var2 = this.getCodec();
        if (var2 == null) {
            throw new IllegalStateException("No ObjectCodec defined for the parser, can not deserialize JSON into Java objects");
        } else {
            return var2.readValue(this, var1);
        }
    }

    public <T> Iterator<T> readValuesAs(Class<T> var1) {
        ObjectCodec var2 = this.getCodec();
        if (var2 == null) {
            throw new IllegalStateException("No ObjectCodec defined for the parser, can not deserialize JSON into Java objects");
        } else {
            return var2.readValues(this, var1);
        }
    }

    public <T> Iterator<T> readValuesAs(TypeReference<?> var1) {
        ObjectCodec var2 = this.getCodec();
        if (var2 == null) {
            throw new IllegalStateException("No ObjectCodec defined for the parser, can not deserialize JSON into Java objects");
        } else {
            return var2.readValues(this, var1);
        }
    }

    public <T extends TreeNode> T readValueAsTree() {
        ObjectCodec var1 = this.getCodec();
        if (var1 == null) {
            throw new IllegalStateException("No ObjectCodec defined for the parser, can not deserialize JSON into JsonNode tree");
        } else {
            return var1.readTree(this);
        }
    }

    protected JsonParseException _constructError(String var1) {
        return new JsonParseException(var1, this.getCurrentLocation());
    }
}


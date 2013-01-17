package com.fasterxml.jackson.core.base;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.json.JsonWriteContext;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.core.util.VersionUtil;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class GeneratorBase extends JsonGenerator {
    protected ObjectCodec _objectCodec;
    protected int _features;
    protected boolean _cfgNumbersAsStrings;
    protected JsonWriteContext _writeContext;
    protected boolean _closed;

    public GeneratorBase(int var1, ObjectCodec var2) {
        this._features = var1;
        this._writeContext = JsonWriteContext.createRootContext();
        this._objectCodec = var2;
        this._cfgNumbersAsStrings = this.isEnabled(JsonGenerator$Feature.WRITE_NUMBERS_AS_STRINGS);
    }

    @Override
    public Version version() {
        return VersionUtil.versionFor(this.getClass());
    }

    @Override
    public JsonGenerator enable(JsonGenerator$Feature var1) {
        this._features = this._features | var1.getMask();
        if (var1 == JsonGenerator$Feature.WRITE_NUMBERS_AS_STRINGS) {
            this._cfgNumbersAsStrings = true;
        } else if (var1 == JsonGenerator$Feature.ESCAPE_NON_ASCII) {
            this.setHighestNonEscapedChar(127);
        }

        return this;
    }

    @Override
    public JsonGenerator disable(JsonGenerator$Feature var1) {
        this._features = this._features & ~var1.getMask();
        if (var1 == JsonGenerator$Feature.WRITE_NUMBERS_AS_STRINGS) {
            this._cfgNumbersAsStrings = false;
        } else if (var1 == JsonGenerator$Feature.ESCAPE_NON_ASCII) {
            this.setHighestNonEscapedChar(0);
        }

        return this;
    }

    @Override
    public final boolean isEnabled(JsonGenerator$Feature var1) {
        return (this._features & var1.getMask()) != 0;
    }

    @Override
    public JsonGenerator useDefaultPrettyPrinter() {
        return this.setPrettyPrinter(new DefaultPrettyPrinter());
    }

    @Override
    public JsonGenerator setCodec(ObjectCodec var1) {
        this._objectCodec = var1;
        return this;
    }

    @Override
    public final ObjectCodec getCodec() {
        return this._objectCodec;
    }

    public final JsonWriteContext getOutputContext() {
        return this._writeContext;
    }

    @Override
    public void writeFieldName(SerializableString var1) {
        this.writeFieldName(var1.getValue());
    }

    @Override
    public void writeString(SerializableString var1) {
        this.writeString(var1.getValue());
    }

    @Override
    public void writeRawValue(String var1) {
        this._verifyValueWrite("write raw value");
        this.writeRaw(var1);
    }

    @Override
    public void writeRawValue(String var1, int var2, int var3) {
        this._verifyValueWrite("write raw value");
        this.writeRaw(var1, var2, var3);
    }

    @Override
    public void writeRawValue(char[] var1, int var2, int var3) {
        this._verifyValueWrite("write raw value");
        this.writeRaw(var1, var2, var3);
    }

    @Override
    public void writeObject(Object var1) {
        if (var1 == null) {
            this.writeNull();
        } else {
            if (this._objectCodec != null) {
                this._objectCodec.writeValue(this, var1);
                return;
            }

            this._writeSimpleObject(var1);
        }
    }

    @Override
    public void writeTree(TreeNode var1) {
        if (var1 == null) {
            this.writeNull();
        } else {
            if (this._objectCodec == null) {
                throw new IllegalStateException("No ObjectCodec defined for the generator, can not serialize JsonNode-based trees");
            }

            this._objectCodec.writeValue(this, var1);
        }
    }

    @Override
    public abstract void flush();

    @Override
    public void close() {
        this._closed = true;
    }

    @Override
    public boolean isClosed() {
        return this._closed;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public final void copyCurrentEvent(JsonParser var1) {
        JsonToken var2 = var1.getCurrentToken();
        if (var2 == null) {
            this._reportError("No current event to copy");
        }

        switch (var2) {
            case START_OBJECT:
                this.writeStartObject();
                break;
            case END_OBJECT:
                this.writeEndObject();
                break;
            case START_ARRAY:
                this.writeStartArray();
                break;
            case END_ARRAY:
                this.writeEndArray();
                break;
            case FIELD_NAME:
                this.writeFieldName(var1.getCurrentName());
                break;
            case VALUE_STRING:
                if (var1.hasTextCharacters()) {
                    this.writeString(var1.getTextCharacters(), var1.getTextOffset(), var1.getTextLength());
                } else {
                    this.writeString(var1.getText());
                }
                break;
            case VALUE_NUMBER_INT:
                switch (var1.getNumberType()) {
                    case INT:
                        this.writeNumber(var1.getIntValue());
                        return;
                    case BIG_INTEGER:
                        this.writeNumber(var1.getBigIntegerValue());
                        return;
                    default:
                        this.writeNumber(var1.getLongValue());
                        return;
                }
            case VALUE_NUMBER_FLOAT:
                switch (var1.getNumberType()) {
                    case BIG_DECIMAL:
                        this.writeNumber(var1.getDecimalValue());
                        return;
                    case FLOAT:
                        this.writeNumber(var1.getFloatValue());
                        return;
                    default:
                        this.writeNumber(var1.getDoubleValue());
                        return;
                }
            case VALUE_TRUE:
                this.writeBoolean(true);
                break;
            case VALUE_FALSE:
                this.writeBoolean(false);
                break;
            case VALUE_NULL:
                this.writeNull();
                break;
            case VALUE_EMBEDDED_OBJECT:
                this.writeObject(var1.getEmbeddedObject());
                break;
            default:
                this._cantHappen();
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public final void copyCurrentStructure(JsonParser var1) {
        JsonToken var2 = var1.getCurrentToken();
        if (var2 == JsonToken.FIELD_NAME) {
            this.writeFieldName(var1.getCurrentName());
            var2 = var1.nextToken();
        }

        switch (var2) {
            case START_OBJECT:
                this.writeStartObject();

                while (var1.nextToken() != JsonToken.END_OBJECT) {
                    this.copyCurrentStructure(var1);
                }

                this.writeEndObject();
                break;
            case START_ARRAY:
                this.writeStartArray();

                while (var1.nextToken() != JsonToken.END_ARRAY) {
                    this.copyCurrentStructure(var1);
                }

                this.writeEndArray();
                break;
            default:
                this.copyCurrentEvent(var1);
        }
    }

    protected abstract void _releaseBuffers();

    protected abstract void _verifyValueWrite(String string);

    protected void _reportError(String var1) {
        throw new JsonGenerationException(var1);
    }

    protected void _cantHappen() {
        throw new RuntimeException("Internal error: should never end up through this code path");
    }

    protected void _writeSimpleObject(Object var1) {
        if (var1 == null) {
            this.writeNull();
        } else if (var1 instanceof String) {
            this.writeString((String)var1);
        } else {
            if (var1 instanceof Number) {
                Number var2 = (Number)var1;
                if (var2 instanceof Integer) {
                    this.writeNumber(var2.intValue());
                    return;
                }

                if (var2 instanceof Long) {
                    this.writeNumber(var2.longValue());
                    return;
                }

                if (var2 instanceof Double) {
                    this.writeNumber(var2.doubleValue());
                    return;
                }

                if (var2 instanceof Float) {
                    this.writeNumber(var2.floatValue());
                    return;
                }

                if (var2 instanceof Short) {
                    this.writeNumber(var2.shortValue());
                    return;
                }

                if (var2 instanceof Byte) {
                    this.writeNumber(var2.byteValue());
                    return;
                }

                if (var2 instanceof BigInteger) {
                    this.writeNumber((BigInteger)var2);
                    return;
                }

                if (var2 instanceof BigDecimal) {
                    this.writeNumber((BigDecimal)var2);
                    return;
                }

                if (var2 instanceof AtomicInteger) {
                    this.writeNumber(((AtomicInteger)var2).get());
                    return;
                }

                if (var2 instanceof AtomicLong) {
                    this.writeNumber(((AtomicLong)var2).get());
                    return;
                }
            } else {
                if (var1 instanceof byte[]) {
                    this.writeBinary((byte[])var1);
                    return;
                }

                if (var1 instanceof Boolean) {
                    this.writeBoolean((Boolean)var1);
                    return;
                }

                if (var1 instanceof AtomicBoolean) {
                    this.writeBoolean(((AtomicBoolean)var1).get());
                    return;
                }
            }

            throw new IllegalStateException(
                "No ObjectCodec defined for the generator, can only serialize simple wrapper types (type passed " + var1.getClass().getName() + ")"
            );
        }
    }

    protected final void _throwInternal() {
        throw new RuntimeException("Internal error: this code path should never get executed");
    }

    protected void _reportUnsupportedOperation() {
        throw new UnsupportedOperationException("Operation not supported by generator of type " + this.getClass().getName());
    }
}


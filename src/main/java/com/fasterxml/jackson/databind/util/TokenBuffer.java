package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.SerializableString;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.json.JsonWriteContext;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TokenBuffer extends JsonGenerator {
    protected static final int DEFAULT_PARSER_FEATURES = JsonParser$Feature.collectDefaults();
    protected ObjectCodec _objectCodec;
    protected int _generatorFeatures;
    protected boolean _closed;
    protected TokenBuffer$Segment _first;
    protected TokenBuffer$Segment _last;
    protected int _appendOffset;
    protected JsonWriteContext _writeContext;

    public TokenBuffer(ObjectCodec var1) {
        this._objectCodec = var1;
        this._generatorFeatures = DEFAULT_PARSER_FEATURES;
        this._writeContext = JsonWriteContext.createRootContext();
        this._first = this._last = new TokenBuffer$Segment();
        this._appendOffset = 0;
    }

    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    public JsonParser asParser() {
        return this.asParser(this._objectCodec);
    }

    public JsonParser asParser(ObjectCodec var1) {
        return new TokenBuffer$Parser(this._first, var1);
    }

    public JsonParser asParser(JsonParser var1) {
        TokenBuffer$Parser var2 = new TokenBuffer$Parser(this._first, var1.getCodec());
        var2.setLocation(var1.getTokenLocation());
        return var2;
    }

    public TokenBuffer append(TokenBuffer var1) {
        JsonParser var2 = var1.asParser();

        while (var2.nextToken() != null) {
            this.copyCurrentEvent(var2);
        }

        return this;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public void serialize(JsonGenerator var1) {
        TokenBuffer$Segment var2 = this._first;
        int var3 = -1;

        while (true) {
            if (++var3 >= 16) {
                var3 = 0;
                var2 = var2.next();
                if (var2 == null) {
                    break;
                }
            }

            JsonToken var4 = var2.type(var3);
            if (var4 == null) {
                break;
            }

            switch (var4) {
                case START_OBJECT:
                    var1.writeStartObject();
                    break;
                case END_OBJECT:
                    var1.writeEndObject();
                    break;
                case START_ARRAY:
                    var1.writeStartArray();
                    break;
                case END_ARRAY:
                    var1.writeEndArray();
                    break;
                case FIELD_NAME:
                    Object var8 = var2.get(var3);
                    if (var8 instanceof SerializableString) {
                        var1.writeFieldName((SerializableString)var8);
                    } else {
                        var1.writeFieldName((String)var8);
                    }
                    break;
                case VALUE_STRING:
                    Object var7 = var2.get(var3);
                    if (var7 instanceof SerializableString) {
                        var1.writeString((SerializableString)var7);
                    } else {
                        var1.writeString((String)var7);
                    }
                    break;
                case VALUE_NUMBER_INT:
                    Number var6 = (Number)var2.get(var3);
                    if (var6 instanceof BigInteger) {
                        var1.writeNumber((BigInteger)var6);
                    } else if (var6 instanceof Long) {
                        var1.writeNumber(var6.longValue());
                    } else {
                        var1.writeNumber(var6.intValue());
                    }
                    break;
                case VALUE_NUMBER_FLOAT:
                    Object var5 = var2.get(var3);
                    if (var5 instanceof BigDecimal) {
                        var1.writeNumber((BigDecimal)var5);
                    } else if (var5 instanceof Float) {
                        var1.writeNumber((Float)var5);
                    } else if (var5 instanceof Double) {
                        var1.writeNumber((Double)var5);
                    } else if (var5 == null) {
                        var1.writeNull();
                    } else {
                        if (!(var5 instanceof String)) {
                            throw new JsonGenerationException(
                                "Unrecognized value type for VALUE_NUMBER_FLOAT: " + var5.getClass().getName() + ", can not serialize"
                            );
                        }

                        var1.writeNumber((String)var5);
                    }
                    break;
                case VALUE_TRUE:
                    var1.writeBoolean(true);
                    break;
                case VALUE_FALSE:
                    var1.writeBoolean(false);
                    break;
                case VALUE_NULL:
                    var1.writeNull();
                    break;
                case VALUE_EMBEDDED_OBJECT:
                    var1.writeObject(var2.get(var3));
                    break;
                default:
                    throw new RuntimeException("Internal error: should never end up through this code path");
            }
        }
    }

    @Override
    public String toString() {
        byte var1 = 100;
        StringBuilder var2 = new StringBuilder();
        var2.append("[TokenBuffer: ");
        JsonParser var3 = this.asParser();
        int var4 = 0;

        while (true) {
            try {
                JsonToken var5 = var3.nextToken();
                if (var5 == null) {
                    break;
                }

                if (var4 < 100) {
                    if (var4 > 0) {
                        var2.append(", ");
                    }

                    var2.append(var5.toString());
                    if (var5 == JsonToken.FIELD_NAME) {
                        var2.append('(');
                        var2.append(var3.getCurrentName());
                        var2.append(')');
                    }
                }
            } catch (IOException var7) {
                throw new IllegalStateException(var7);
            }

            var4++;
        }

        if (var4 >= 100) {
            var2.append(" ... (truncated ").append(var4 - 100).append(" entries)");
        }

        var2.append(']');
        return var2.toString();
    }

    @Override
    public JsonGenerator enable(JsonGenerator$Feature var1) {
        this._generatorFeatures = this._generatorFeatures | var1.getMask();
        return this;
    }

    @Override
    public JsonGenerator disable(JsonGenerator$Feature var1) {
        this._generatorFeatures = this._generatorFeatures & ~var1.getMask();
        return this;
    }

    @Override
    public boolean isEnabled(JsonGenerator$Feature var1) {
        return (this._generatorFeatures & var1.getMask()) != 0;
    }

    @Override
    public JsonGenerator useDefaultPrettyPrinter() {
        return this;
    }

    @Override
    public JsonGenerator setCodec(ObjectCodec var1) {
        this._objectCodec = var1;
        return this;
    }

    @Override
    public ObjectCodec getCodec() {
        return this._objectCodec;
    }

    public final JsonWriteContext getOutputContext() {
        return this._writeContext;
    }

    @Override
    public void flush() {
    }

    @Override
    public void close() {
        this._closed = true;
    }

    @Override
    public boolean isClosed() {
        return this._closed;
    }

    @Override
    public final void writeStartArray() {
        this._append(JsonToken.START_ARRAY);
        this._writeContext = this._writeContext.createChildArrayContext();
    }

    @Override
    public final void writeEndArray() {
        this._append(JsonToken.END_ARRAY);
        JsonWriteContext var1 = this._writeContext.getParent();
        if (var1 != null) {
            this._writeContext = var1;
        }
    }

    @Override
    public final void writeStartObject() {
        this._append(JsonToken.START_OBJECT);
        this._writeContext = this._writeContext.createChildObjectContext();
    }

    @Override
    public final void writeEndObject() {
        this._append(JsonToken.END_OBJECT);
        JsonWriteContext var1 = this._writeContext.getParent();
        if (var1 != null) {
            this._writeContext = var1;
        }
    }

    @Override
    public final void writeFieldName(String var1) {
        this._append(JsonToken.FIELD_NAME, var1);
        this._writeContext.writeFieldName(var1);
    }

    @Override
    public void writeFieldName(SerializableString var1) {
        this._append(JsonToken.FIELD_NAME, var1);
        this._writeContext.writeFieldName(var1.getValue());
    }

    @Override
    public void writeString(String var1) {
        if (var1 == null) {
            this.writeNull();
        } else {
            this._append(JsonToken.VALUE_STRING, var1);
        }
    }

    @Override
    public void writeString(char[] var1, int var2, int var3) {
        this.writeString(new String(var1, var2, var3));
    }

    @Override
    public void writeString(SerializableString var1) {
        if (var1 == null) {
            this.writeNull();
        } else {
            this._append(JsonToken.VALUE_STRING, var1);
        }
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
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRaw(String var1, int var2, int var3) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRaw(char[] var1, int var2, int var3) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRaw(char var1) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRawValue(String var1) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRawValue(String var1, int var2, int var3) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeRawValue(char[] var1, int var2, int var3) {
        this._reportUnsupportedOperation();
    }

    @Override
    public void writeNumber(int var1) {
        this._append(JsonToken.VALUE_NUMBER_INT, var1);
    }

    @Override
    public void writeNumber(long var1) {
        this._append(JsonToken.VALUE_NUMBER_INT, var1);
    }

    @Override
    public void writeNumber(double var1) {
        this._append(JsonToken.VALUE_NUMBER_FLOAT, var1);
    }

    @Override
    public void writeNumber(float var1) {
        this._append(JsonToken.VALUE_NUMBER_FLOAT, var1);
    }

    @Override
    public void writeNumber(BigDecimal var1) {
        if (var1 == null) {
            this.writeNull();
        } else {
            this._append(JsonToken.VALUE_NUMBER_FLOAT, var1);
        }
    }

    @Override
    public void writeNumber(BigInteger var1) {
        if (var1 == null) {
            this.writeNull();
        } else {
            this._append(JsonToken.VALUE_NUMBER_INT, var1);
        }
    }

    @Override
    public void writeNumber(String var1) {
        this._append(JsonToken.VALUE_NUMBER_FLOAT, var1);
    }

    @Override
    public void writeBoolean(boolean var1) {
        this._append(var1 ? JsonToken.VALUE_TRUE : JsonToken.VALUE_FALSE);
    }

    @Override
    public void writeNull() {
        this._append(JsonToken.VALUE_NULL);
    }

    @Override
    public void writeObject(Object var1) {
        this._append(JsonToken.VALUE_EMBEDDED_OBJECT, var1);
    }

    @Override
    public void writeTree(TreeNode var1) {
        this._append(JsonToken.VALUE_EMBEDDED_OBJECT, var1);
    }

    @Override
    public void writeBinary(Base64Variant var1, byte[] var2, int var3, int var4) {
        byte[] var5 = new byte[var4];
        System.arraycopy(var2, var3, var5, 0, var4);
        this.writeObject(var5);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void copyCurrentEvent(JsonParser var1) {
        switch (var1.getCurrentToken()) {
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
                throw new RuntimeException("Internal error: should never end up through this code path");
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public void copyCurrentStructure(JsonParser var1) {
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

    protected final void _append(JsonToken var1) {
        TokenBuffer$Segment var2 = this._last.append(this._appendOffset, var1);
        if (var2 == null) {
            this._appendOffset++;
        } else {
            this._last = var2;
            this._appendOffset = 1;
        }
    }

    protected final void _append(JsonToken var1, Object var2) {
        TokenBuffer$Segment var3 = this._last.append(this._appendOffset, var1, var2);
        if (var3 == null) {
            this._appendOffset++;
        } else {
            this._last = var3;
            this._appendOffset = 1;
        }
    }

    protected final void _appendRaw(int var1, Object var2) {
        TokenBuffer$Segment var3 = this._last.appendRaw(this._appendOffset, var1, var2);
        if (var3 == null) {
            this._appendOffset++;
        } else {
            this._last = var3;
            this._appendOffset = 1;
        }
    }

    protected void _reportUnsupportedOperation() {
        throw new UnsupportedOperationException("Called operation not supported for TokenBuffer");
    }
}


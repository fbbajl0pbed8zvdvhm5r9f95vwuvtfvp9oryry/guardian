package com.fasterxml.jackson.databind.node;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.base.ParserMinimalBase;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TreeTraversingParser extends ParserMinimalBase {
    protected ObjectCodec _objectCodec;
    protected NodeCursor _nodeCursor;
    protected JsonToken _nextToken;
    protected boolean _startContainer;
    protected boolean _closed;

    public TreeTraversingParser(JsonNode var1) {
        this(var1, null);
    }

    public TreeTraversingParser(JsonNode var1, ObjectCodec var2) {
        super(0);
        this._objectCodec = var2;
        if (var1.isArray()) {
            this._nextToken = JsonToken.START_ARRAY;
            this._nodeCursor = new NodeCursor$Array(var1, null);
        } else if (var1.isObject()) {
            this._nextToken = JsonToken.START_OBJECT;
            this._nodeCursor = new NodeCursor$Object(var1, null);
        } else {
            this._nodeCursor = new NodeCursor$RootValue(var1, null);
        }
    }

    @Override
    public void setCodec(ObjectCodec var1) {
        this._objectCodec = var1;
    }

    @Override
    public ObjectCodec getCodec() {
        return this._objectCodec;
    }

    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    @Override
    public void close() {
        if (!this._closed) {
            this._closed = true;
            this._nodeCursor = null;
            this._currToken = null;
        }
    }

    @Override
    public JsonToken nextToken() {
        if (this._nextToken != null) {
            this._currToken = this._nextToken;
            this._nextToken = null;
            return this._currToken;
        }

        if (this._startContainer) {
            this._startContainer = false;
            if (!this._nodeCursor.currentHasChildren()) {
                this._currToken = this._currToken == JsonToken.START_OBJECT ? JsonToken.END_OBJECT : JsonToken.END_ARRAY;
                return this._currToken;
            }

            this._nodeCursor = this._nodeCursor.iterateChildren();
            this._currToken = this._nodeCursor.nextToken();
            if (this._currToken == JsonToken.START_OBJECT || this._currToken == JsonToken.START_ARRAY) {
                this._startContainer = true;
            }

            return this._currToken;
        } else {
            if (this._nodeCursor == null) {
                this._closed = true;
                return null;
            }

            this._currToken = this._nodeCursor.nextToken();
            if (this._currToken == null) {
                this._currToken = this._nodeCursor.endToken();
                this._nodeCursor = this._nodeCursor.getParent();
                return this._currToken;
            }

            if (this._currToken == JsonToken.START_OBJECT || this._currToken == JsonToken.START_ARRAY) {
                this._startContainer = true;
            }

            return this._currToken;
        }
    }

    @Override
    public JsonParser skipChildren() {
        if (this._currToken == JsonToken.START_OBJECT) {
            this._startContainer = false;
            this._currToken = JsonToken.END_OBJECT;
        } else if (this._currToken == JsonToken.START_ARRAY) {
            this._startContainer = false;
            this._currToken = JsonToken.END_ARRAY;
        }

        return this;
    }

    @Override
    public boolean isClosed() {
        return this._closed;
    }

    @Override
    public String getCurrentName() {
        return this._nodeCursor == null ? null : this._nodeCursor.getCurrentName();
    }

    @Override
    public void overrideCurrentName(String var1) {
        if (this._nodeCursor != null) {
            this._nodeCursor.overrideCurrentName(var1);
        }
    }

    @Override
    public JsonStreamContext getParsingContext() {
        return this._nodeCursor;
    }

    @Override
    public JsonLocation getTokenLocation() {
        return JsonLocation.NA;
    }

    @Override
    public JsonLocation getCurrentLocation() {
        return JsonLocation.NA;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public String getText() {
        if (this._closed) {
            return null;
        }

        switch (this._currToken) {
            case FIELD_NAME:
                return this._nodeCursor.getCurrentName();
            case VALUE_STRING:
                return this.currentNode().textValue();
            case VALUE_NUMBER_INT:
            case VALUE_NUMBER_FLOAT:
                return String.valueOf(this.currentNode().numberValue());
            case VALUE_EMBEDDED_OBJECT:
                JsonNode var1 = this.currentNode();
                if (var1 != null && var1.isBinary()) {
                    return var1.asText();
                }
            default:
                return this._currToken == null ? null : this._currToken.asString();
        }
    }

    @Override
    public char[] getTextCharacters() {
        return this.getText().toCharArray();
    }

    @Override
    public int getTextLength() {
        return this.getText().length();
    }

    @Override
    public int getTextOffset() {
        return 0;
    }

    @Override
    public boolean hasTextCharacters() {
        return false;
    }

    @Override
    public JsonParser$NumberType getNumberType() {
        JsonNode var1 = this.currentNumericNode();
        return var1 == null ? null : var1.numberType();
    }

    @Override
    public BigInteger getBigIntegerValue() {
        return this.currentNumericNode().bigIntegerValue();
    }

    @Override
    public BigDecimal getDecimalValue() {
        return this.currentNumericNode().decimalValue();
    }

    @Override
    public double getDoubleValue() {
        return this.currentNumericNode().doubleValue();
    }

    @Override
    public float getFloatValue() {
        return (float)this.currentNumericNode().doubleValue();
    }

    @Override
    public long getLongValue() {
        return this.currentNumericNode().longValue();
    }

    @Override
    public int getIntValue() {
        return this.currentNumericNode().intValue();
    }

    @Override
    public Number getNumberValue() {
        return this.currentNumericNode().numberValue();
    }

    @Override
    public Object getEmbeddedObject() {
        if (!this._closed) {
            JsonNode var1 = this.currentNode();
            if (var1 != null) {
                if (var1.isPojo()) {
                    return ((POJONode)var1).getPojo();
                }

                if (var1.isBinary()) {
                    return ((BinaryNode)var1).binaryValue();
                }
            }
        }

        return null;
    }

    @Override
    public byte[] getBinaryValue(Base64Variant var1) {
        JsonNode var2 = this.currentNode();
        if (var2 != null) {
            byte[] var3 = var2.binaryValue();
            if (var3 != null) {
                return var3;
            }

            if (var2.isPojo()) {
                Object var4 = ((POJONode)var2).getPojo();
                if (var4 instanceof byte[]) {
                    return (byte[])var4;
                }
            }
        }

        return null;
    }

    protected JsonNode currentNode() {
        return !this._closed && this._nodeCursor != null ? this._nodeCursor.currentNode() : null;
    }

    protected JsonNode currentNumericNode() {
        JsonNode var1 = this.currentNode();
        if (var1 != null && var1.isNumber()) {
            return var1;
        }

        JsonToken var2 = var1 == null ? null : var1.asToken();
        throw this._constructError("Current token (" + var2 + ") not numeric, can not use numeric value accessors");
    }

    @Override
    protected void _handleEOF() {
        this._throwInternal();
    }
}


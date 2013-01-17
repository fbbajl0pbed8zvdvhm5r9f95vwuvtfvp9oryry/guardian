package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.base.ParserMinimalBase;
import com.fasterxml.jackson.core.json.JsonReadContext;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TokenBuffer$Parser extends ParserMinimalBase {
    protected ObjectCodec _codec;
    protected TokenBuffer$Segment _segment;
    protected int _segmentPtr;
    protected JsonReadContext _parsingContext;
    protected boolean _closed;
    protected transient ByteArrayBuilder _byteBuilder;
    protected JsonLocation _location = null;

    public TokenBuffer$Parser(TokenBuffer$Segment var1, ObjectCodec var2) {
        super(0);
        this._segment = var1;
        this._segmentPtr = -1;
        this._codec = var2;
        this._parsingContext = JsonReadContext.createRootContext(-1, -1);
    }

    public void setLocation(JsonLocation var1) {
        this._location = var1;
    }

    @Override
    public ObjectCodec getCodec() {
        return this._codec;
    }

    @Override
    public void setCodec(ObjectCodec var1) {
        this._codec = var1;
    }

    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    public JsonToken peekNextToken() {
        if (this._closed) {
            return null;
        }

        TokenBuffer$Segment var1 = this._segment;
        int var2 = this._segmentPtr + 1;
        if (var2 >= 16) {
            var2 = 0;
            var1 = var1 == null ? null : var1.next();
        }

        return var1 == null ? null : var1.type(var2);
    }

    @Override
    public void close() {
        if (!this._closed) {
            this._closed = true;
        }
    }

    @Override
    public JsonToken nextToken() {
        if (!this._closed && this._segment != null) {
            if (++this._segmentPtr >= 16) {
                this._segmentPtr = 0;
                this._segment = this._segment.next();
                if (this._segment == null) {
                    return null;
                }
            }

            this._currToken = this._segment.type(this._segmentPtr);
            if (this._currToken == JsonToken.FIELD_NAME) {
                Object var1 = this._currentObject();
                String var2 = var1 instanceof String ? (String)var1 : var1.toString();
                this._parsingContext.setCurrentName(var2);
            } else if (this._currToken == JsonToken.START_OBJECT) {
                this._parsingContext = this._parsingContext.createChildObjectContext(-1, -1);
            } else if (this._currToken == JsonToken.START_ARRAY) {
                this._parsingContext = this._parsingContext.createChildArrayContext(-1, -1);
            } else if (this._currToken == JsonToken.END_OBJECT || this._currToken == JsonToken.END_ARRAY) {
                this._parsingContext = this._parsingContext.getParent();
                if (this._parsingContext == null) {
                    this._parsingContext = JsonReadContext.createRootContext(-1, -1);
                }
            }

            return this._currToken;
        } else {
            return null;
        }
    }

    @Override
    public boolean isClosed() {
        return this._closed;
    }

    @Override
    public JsonStreamContext getParsingContext() {
        return this._parsingContext;
    }

    @Override
    public JsonLocation getTokenLocation() {
        return this.getCurrentLocation();
    }

    @Override
    public JsonLocation getCurrentLocation() {
        return this._location == null ? JsonLocation.NA : this._location;
    }

    @Override
    public String getCurrentName() {
        return this._parsingContext.getCurrentName();
    }

    @Override
    public void overrideCurrentName(String var1) {
        JsonReadContext var2 = this._parsingContext;
        if (this._currToken == JsonToken.START_OBJECT || this._currToken == JsonToken.START_ARRAY) {
            var2 = var2.getParent();
        }

        var2.setCurrentName(var1);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public String getText() {
        if (this._currToken == JsonToken.VALUE_STRING || this._currToken == JsonToken.FIELD_NAME) {
            Object var2 = this._currentObject();
            if (var2 instanceof String) {
                return (String)var2;
            } else {
                return var2 == null ? null : var2.toString();
            }
        } else {
            if (this._currToken == null) {
                return null;
            }

            switch (this._currToken) {
                case VALUE_NUMBER_INT:
                case VALUE_NUMBER_FLOAT:
                    Object var1 = this._currentObject();
                    return var1 == null ? null : var1.toString();
                default:
                    return this._currToken.asString();
            }
        }
    }

    @Override
    public char[] getTextCharacters() {
        String var1 = this.getText();
        return var1 == null ? null : var1.toCharArray();
    }

    @Override
    public int getTextLength() {
        String var1 = this.getText();
        return var1 == null ? 0 : var1.length();
    }

    @Override
    public int getTextOffset() {
        return 0;
    }

    @Override
    public boolean hasTextCharacters() {
        return false;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public BigInteger getBigIntegerValue() {
        Number var1 = this.getNumberValue();
        if (var1 instanceof BigInteger) {
            return (BigInteger)var1;
        }

        switch (this.getNumberType()) {
            case BIG_DECIMAL:
                return ((BigDecimal)var1).toBigInteger();
            default:
                return BigInteger.valueOf(var1.longValue());
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public BigDecimal getDecimalValue() {
        Number var1 = this.getNumberValue();
        if (var1 instanceof BigDecimal) {
            return (BigDecimal)var1;
        }

        switch (this.getNumberType()) {
            case INT:
            case LONG:
                return BigDecimal.valueOf(var1.longValue());
            case BIG_INTEGER:
                return new BigDecimal((BigInteger)var1);
            case BIG_DECIMAL:
            case FLOAT:
            default:
                return BigDecimal.valueOf(var1.doubleValue());
        }
    }

    @Override
    public double getDoubleValue() {
        return this.getNumberValue().doubleValue();
    }

    @Override
    public float getFloatValue() {
        return this.getNumberValue().floatValue();
    }

    @Override
    public int getIntValue() {
        return this._currToken == JsonToken.VALUE_NUMBER_INT ? ((Number)this._currentObject()).intValue() : this.getNumberValue().intValue();
    }

    @Override
    public long getLongValue() {
        return this.getNumberValue().longValue();
    }

    @Override
    public JsonParser$NumberType getNumberType() {
        Number var1 = this.getNumberValue();
        if (var1 instanceof Integer) {
            return JsonParser$NumberType.INT;
        } else if (var1 instanceof Long) {
            return JsonParser$NumberType.LONG;
        } else if (var1 instanceof Double) {
            return JsonParser$NumberType.DOUBLE;
        } else if (var1 instanceof BigDecimal) {
            return JsonParser$NumberType.BIG_DECIMAL;
        } else if (var1 instanceof Float) {
            return JsonParser$NumberType.FLOAT;
        } else {
            return var1 instanceof BigInteger ? JsonParser$NumberType.BIG_INTEGER : null;
        }
    }

    @Override
    public final Number getNumberValue() {
        this._checkIsNumber();
        return (Number)this._currentObject();
    }

    @Override
    public Object getEmbeddedObject() {
        return this._currToken == JsonToken.VALUE_EMBEDDED_OBJECT ? this._currentObject() : null;
    }

    @Override
    public byte[] getBinaryValue(Base64Variant var1) {
        if (this._currToken == JsonToken.VALUE_EMBEDDED_OBJECT) {
            Object var2 = this._currentObject();
            if (var2 instanceof byte[]) {
                return (byte[])var2;
            }
        }

        if (this._currToken != JsonToken.VALUE_STRING) {
            throw this._constructError(
                "Current token (" + this._currToken + ") not VALUE_STRING (or VALUE_EMBEDDED_OBJECT with byte[]), can not access as binary"
            );
        }

        String var4 = this.getText();
        if (var4 == null) {
            return null;
        }

        ByteArrayBuilder var3 = this._byteBuilder;
        if (var3 == null) {
            this._byteBuilder = var3 = new ByteArrayBuilder(100);
        } else {
            this._byteBuilder.reset();
        }

        this._decodeBase64(var4, var3, var1);
        return var3.toByteArray();
    }

    protected final Object _currentObject() {
        return this._segment.get(this._segmentPtr);
    }

    protected final void _checkIsNumber() {
        if (this._currToken == null || !this._currToken.isNumeric()) {
            throw this._constructError("Current token (" + this._currToken + ") not numeric, can not use numeric value accessors");
        }
    }

    @Override
    protected void _handleEOF() {
        this._throwInternal();
    }
}


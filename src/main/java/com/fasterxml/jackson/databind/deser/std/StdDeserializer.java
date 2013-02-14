package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$NumberType;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.io.NumberInput;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class StdDeserializer<T> extends JsonDeserializer<T> {
    protected final Class<?> _valueClass;

    public StdDeserializer(Class<?> var1) {
        this._valueClass = var1;
    }

    public StdDeserializer(JavaType var1) {
        this._valueClass = var1 == null ? null : var1.getRawClass();
    }

    public Class<?> getValueClass() {
        return this._valueClass;
    }

    public JavaType getValueType() {
        return null;
    }

    protected boolean isDefaultDeserializer(JsonDeserializer<?> var1) {
        return var1 != null && var1.getClass().getAnnotation(JacksonStdImpl.class) != null;
    }

    protected boolean isDefaultKeyDeserializer(KeyDeserializer var1) {
        return var1 != null && var1.getClass().getAnnotation(JacksonStdImpl.class) != null;
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromAny(var1, var2);
    }

    protected final boolean _parseBooleanPrimitive(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_TRUE) {
            return true;
        }

        if (var3 == JsonToken.VALUE_FALSE) {
            return false;
        }

        if (var3 == JsonToken.VALUE_NULL) {
            return false;
        }

        if (var3 == JsonToken.VALUE_NUMBER_INT) {
            return var1.getNumberType() == JsonParser$NumberType.INT ? var1.getIntValue() != 0 : this._parseBooleanFromNumber(var1, var2);
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if ("true".equals(var4)) {
                return true;
            } else if (!"false".equals(var4) && var4.length() != 0) {
                throw var2.weirdStringException(this._valueClass, "only \"true\" or \"false\" recognized");
            } else {
                return Boolean.FALSE;
            }
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final Boolean _parseBoolean(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_TRUE) {
            return Boolean.TRUE;
        }

        if (var3 == JsonToken.VALUE_FALSE) {
            return Boolean.FALSE;
        }

        if (var3 == JsonToken.VALUE_NUMBER_INT) {
            if (var1.getNumberType() == JsonParser$NumberType.INT) {
                return var1.getIntValue() == 0 ? Boolean.FALSE : Boolean.TRUE;
            } else {
                return this._parseBooleanFromNumber(var1, var2);
            }
        } else {
            if (var3 == JsonToken.VALUE_NULL) {
                return (Boolean)this.getNullValue();
            }

            if (var3 == JsonToken.VALUE_STRING) {
                String var4 = var1.getText().trim();
                if ("true".equals(var4)) {
                    return Boolean.TRUE;
                } else if ("false".equals(var4)) {
                    return Boolean.FALSE;
                } else if (var4.length() == 0) {
                    return (Boolean)this.getEmptyValue();
                } else {
                    throw var2.weirdStringException(this._valueClass, "only \"true\" or \"false\" recognized");
                }
            } else {
                throw var2.mappingException(this._valueClass, var3);
            }
        }
    }

    protected final boolean _parseBooleanFromNumber(JsonParser var1, DeserializationContext var2) {
        if (var1.getNumberType() == JsonParser$NumberType.LONG) {
            return var1.getLongValue() == 0L ? Boolean.FALSE : Boolean.TRUE;
        }

        String var3 = var1.getText();
        return !"0.0".equals(var3) && !"0".equals(var3) ? Boolean.TRUE : Boolean.FALSE;
    }

    protected Byte _parseByte(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getByteValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();

            int var5;
            try {
                int var6 = var4.length();
                if (var6 == 0) {
                    return (Byte)this.getEmptyValue();
                }

                var5 = NumberInput.parseInt(var4);
            } catch (IllegalArgumentException var7) {
                throw var2.weirdStringException(this._valueClass, "not a valid Byte value");
            }

            if (var5 >= -128 && var5 <= 255) {
                return (byte)var5;
            } else {
                throw var2.weirdStringException(this._valueClass, "overflow, value can not be represented as 8-bit value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return (Byte)this.getNullValue();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected Short _parseShort(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getShortValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();

            int var5;
            try {
                int var6 = var4.length();
                if (var6 == 0) {
                    return (Short)this.getEmptyValue();
                }

                var5 = NumberInput.parseInt(var4);
            } catch (IllegalArgumentException var7) {
                throw var2.weirdStringException(this._valueClass, "not a valid Short value");
            }

            if (var5 >= -32768 && var5 <= 32767) {
                return (short)var5;
            } else {
                throw var2.weirdStringException(this._valueClass, "overflow, value can not be represented as 16-bit value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return (Short)this.getNullValue();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final short _parseShortPrimitive(JsonParser var1, DeserializationContext var2) {
        int var3 = this._parseIntPrimitive(var1, var2);
        if (var3 >= -32768 && var3 <= 32767) {
            return (short)var3;
        } else {
            throw var2.weirdStringException(this._valueClass, "overflow, value can not be represented as 16-bit value");
        }
    }

    protected final int _parseIntPrimitive(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getIntValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();

            try {
                int var5 = var4.length();
                if (var5 > 9) {
                    long var6 = Long.parseLong(var4);
                    if (var6 >= -2147483648L && var6 <= 2147483647L) {
                        return (int)var6;
                    } else {
                        throw var2.weirdStringException(
                            this._valueClass,
                            "Overflow: numeric value (" + var4 + ") out of range of int (" + Integer.MIN_VALUE + " - " + Integer.MAX_VALUE + ")"
                        );
                    }
                } else {
                    return var5 == 0 ? 0 : NumberInput.parseInt(var4);
                }
            } catch (IllegalArgumentException var8) {
                throw var2.weirdStringException(this._valueClass, "not a valid int value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return 0;
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final Integer _parseInteger(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getIntValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();

            try {
                int var5 = var4.length();
                if (var5 > 9) {
                    long var6 = Long.parseLong(var4);
                    if (var6 >= -2147483648L && var6 <= 2147483647L) {
                        return (int)var6;
                    } else {
                        throw var2.weirdStringException(
                            this._valueClass,
                            "Overflow: numeric value (" + var4 + ") out of range of Integer (" + Integer.MIN_VALUE + " - " + Integer.MAX_VALUE + ")"
                        );
                    }
                } else {
                    return var5 == 0 ? (Integer)this.getEmptyValue() : NumberInput.parseInt(var4);
                }
            } catch (IllegalArgumentException var8) {
                throw var2.weirdStringException(this._valueClass, "not a valid Integer value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return (Integer)this.getNullValue();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final Long _parseLong(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getLongValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return (Long)this.getEmptyValue();
            }

            try {
                return NumberInput.parseLong(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid Long value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return (Long)this.getNullValue();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final long _parseLongPrimitive(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getLongValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return 0L;
            }

            try {
                return NumberInput.parseLong(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid long value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return 0L;
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final Float _parseFloat(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getFloatValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return (Float)this.getEmptyValue();
            }

            switch (var4.charAt(0)) {
                case '-':
                    if ("-Infinity".equals(var4) || "-INF".equals(var4)) {
                        return Float.NEGATIVE_INFINITY;
                    }
                    break;
                case 'I':
                    if ("Infinity".equals(var4) || "INF".equals(var4)) {
                        return Float.POSITIVE_INFINITY;
                    }
                    break;
                case 'N':
                    if ("NaN".equals(var4)) {
                        return Float.NaN;
                    }
            }

            try {
                return Float.parseFloat(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid Float value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return (Float)this.getNullValue();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final float _parseFloatPrimitive(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getFloatValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return 0.0F;
            }

            switch (var4.charAt(0)) {
                case '-':
                    if ("-Infinity".equals(var4) || "-INF".equals(var4)) {
                        return Float.NEGATIVE_INFINITY;
                    }
                    break;
                case 'I':
                    if ("Infinity".equals(var4) || "INF".equals(var4)) {
                        return Float.POSITIVE_INFINITY;
                    }
                    break;
                case 'N':
                    if ("NaN".equals(var4)) {
                        return Float.NaN;
                    }
            }

            try {
                return Float.parseFloat(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid float value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return 0.0F;
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final Double _parseDouble(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getDoubleValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return (Double)this.getEmptyValue();
            }

            switch (var4.charAt(0)) {
                case '-':
                    if ("-Infinity".equals(var4) || "-INF".equals(var4)) {
                        return Double.NEGATIVE_INFINITY;
                    }
                    break;
                case 'I':
                    if ("Infinity".equals(var4) || "INF".equals(var4)) {
                        return Double.POSITIVE_INFINITY;
                    }
                    break;
                case 'N':
                    if ("NaN".equals(var4)) {
                        return Double.NaN;
                    }
            }

            try {
                return parseDouble(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid Double value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return (Double)this.getNullValue();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected final double _parseDoublePrimitive(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getDoubleValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return 0.0;
            }

            switch (var4.charAt(0)) {
                case '-':
                    if ("-Infinity".equals(var4) || "-INF".equals(var4)) {
                        return Double.NEGATIVE_INFINITY;
                    }
                    break;
                case 'I':
                    if ("Infinity".equals(var4) || "INF".equals(var4)) {
                        return Double.POSITIVE_INFINITY;
                    }
                    break;
                case 'N':
                    if ("NaN".equals(var4)) {
                        return Double.NaN;
                    }
            }

            try {
                return parseDouble(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid double value");
            }
        } else if (var3 == JsonToken.VALUE_NULL) {
            return 0.0;
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected Date _parseDate(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT) {
            return new Date(var1.getLongValue());
        }

        if (var3 == JsonToken.VALUE_NULL) {
            return (Date)this.getNullValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            try {
                String var4 = var1.getText().trim();
                return var4.length() == 0 ? (Date)this.getEmptyValue() : var2.parseDate(var4);
            } catch (IllegalArgumentException var5) {
                throw var2.weirdStringException(this._valueClass, "not a valid representation (error: " + var5.getMessage() + ")");
            }
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    protected static final double parseDouble(String var0) {
        return "2.2250738585072012e-308".equals(var0) ? Double.MIN_VALUE : Double.parseDouble(var0);
    }

    protected JsonDeserializer<Object> findDeserializer(DeserializationContext var1, JavaType var2, BeanProperty var3) {
        return var1.findContextualValueDeserializer(var2, var3);
    }

    public void handleUnknownProperty(JsonParser var1, DeserializationContext var2, Object var3, String var4) {
        if (var3 == null) {
            var3 = this.getValueClass();
        }

        if (!var2.handleUnknownProperty(var1, this, var3, var4)) {
            var2.reportUnknownProperty(var3, var4, this);
            var1.skipChildren();
        }
    }
}


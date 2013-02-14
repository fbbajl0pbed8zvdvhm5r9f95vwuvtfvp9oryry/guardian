package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.ObjectBuffer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class UntypedObjectDeserializer extends StdDeserializer<Object> {
    private static final Object[] NO_OBJECTS = new Object[0];

    public UntypedObjectDeserializer() {
        super(Object.class);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public Object deserialize(JsonParser var1, DeserializationContext var2) {
        switch (var1.getCurrentToken()) {
            case START_OBJECT:
                return this.mapObject(var1, var2);
            case END_OBJECT:
            case END_ARRAY:
            default:
                throw var2.mappingException(Object.class);
            case START_ARRAY:
                return this.mapArray(var1, var2);
            case FIELD_NAME:
                return this.mapObject(var1, var2);
            case VALUE_EMBEDDED_OBJECT:
                return var1.getEmbeddedObject();
            case VALUE_STRING:
                return var1.getText();
            case VALUE_NUMBER_INT:
                if (var2.isEnabled(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)) {
                    return var1.getBigIntegerValue();
                }

                return var1.getNumberValue();
            case VALUE_NUMBER_FLOAT:
                if (var2.isEnabled(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)) {
                    return var1.getDecimalValue();
                }

                return var1.getDoubleValue();
            case VALUE_TRUE:
                return Boolean.TRUE;
            case VALUE_FALSE:
                return Boolean.FALSE;
            case VALUE_NULL:
                return null;
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        JsonToken var4 = var1.getCurrentToken();
        switch (var4) {
            case START_OBJECT:
            case START_ARRAY:
            case FIELD_NAME:
                return var3.deserializeTypedFromAny(var1, var2);
            case END_OBJECT:
            case END_ARRAY:
            default:
                throw var2.mappingException(Object.class);
            case VALUE_EMBEDDED_OBJECT:
                return var1.getEmbeddedObject();
            case VALUE_STRING:
                return var1.getText();
            case VALUE_NUMBER_INT:
                if (var2.isEnabled(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)) {
                    return var1.getBigIntegerValue();
                }

                return var1.getIntValue();
            case VALUE_NUMBER_FLOAT:
                if (var2.isEnabled(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)) {
                    return var1.getDecimalValue();
                }

                return var1.getDoubleValue();
            case VALUE_TRUE:
                return Boolean.TRUE;
            case VALUE_FALSE:
                return Boolean.FALSE;
            case VALUE_NULL:
                return null;
        }
    }

    protected Object mapArray(JsonParser var1, DeserializationContext var2) {
        if (var2.isEnabled(DeserializationFeature.USE_JAVA_ARRAY_FOR_JSON_ARRAY)) {
            return this.mapArrayToArray(var1, var2);
        }

        if (var1.nextToken() == JsonToken.END_ARRAY) {
            return new ArrayList(4);
        }

        ObjectBuffer var3 = var2.leaseObjectBuffer();
        Object[] var4 = var3.resetAndStart();
        int var5 = 0;
        int var6 = 0;

        do {
            Object var7 = this.deserialize(var1, var2);
            var6++;
            if (var5 >= var4.length) {
                var4 = var3.appendCompletedChunk(var4);
                var5 = 0;
            }

            var4[var5++] = var7;
        } while (var1.nextToken() != JsonToken.END_ARRAY);

        ArrayList var8 = new ArrayList(var6 + (var6 >> 3) + 1);
        var3.completeAndClearBuffer(var4, var5, var8);
        return var8;
    }

    protected Object mapObject(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.START_OBJECT) {
            var3 = var1.nextToken();
        }

        if (var3 != JsonToken.FIELD_NAME) {
            return new LinkedHashMap(4);
        }

        String var4 = var1.getText();
        var1.nextToken();
        Object var5 = this.deserialize(var1, var2);
        if (var1.nextToken() != JsonToken.FIELD_NAME) {
            LinkedHashMap var10 = new LinkedHashMap(4);
            var10.put(var4, var5);
            return var10;
        }

        String var6 = var1.getText();
        var1.nextToken();
        Object var7 = this.deserialize(var1, var2);
        if (var1.nextToken() != JsonToken.FIELD_NAME) {
            LinkedHashMap var11 = new LinkedHashMap(4);
            var11.put(var4, var5);
            var11.put(var6, var7);
            return var11;
        }

        LinkedHashMap var8 = new LinkedHashMap();
        var8.put(var4, var5);
        var8.put(var6, var7);

        do {
            String var9 = var1.getText();
            var1.nextToken();
            var8.put(var9, this.deserialize(var1, var2));
        } while (var1.nextToken() != JsonToken.END_OBJECT);

        return var8;
    }

    protected Object[] mapArrayToArray(JsonParser var1, DeserializationContext var2) {
        if (var1.nextToken() == JsonToken.END_ARRAY) {
            return NO_OBJECTS;
        }

        ObjectBuffer var3 = var2.leaseObjectBuffer();
        Object[] var4 = var3.resetAndStart();
        int var5 = 0;

        do {
            Object var6 = this.deserialize(var1, var2);
            if (var5 >= var4.length) {
                var4 = var3.appendCompletedChunk(var4);
                var5 = 0;
            }

            var4[var5++] = var6;
        } while (var1.nextToken() != JsonToken.END_ARRAY);

        return var3.completeAndClearBuffer(var4, var5);
    }
}


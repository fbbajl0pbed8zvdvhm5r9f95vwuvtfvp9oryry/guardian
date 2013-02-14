package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PrimitiveArrayDeserializers {
    HashMap<JavaType, JsonDeserializer<Object>> _allDeserializers = new HashMap<>();
    static final PrimitiveArrayDeserializers instance = new PrimitiveArrayDeserializers();

    protected PrimitiveArrayDeserializers() {
        this.add(boolean.class, new PrimitiveArrayDeserializers$BooleanDeser());
        this.add(byte.class, new PrimitiveArrayDeserializers$ByteDeser());
        this.add(short.class, new PrimitiveArrayDeserializers$ShortDeser());
        this.add(int.class, new PrimitiveArrayDeserializers$IntDeser());
        this.add(long.class, new PrimitiveArrayDeserializers$LongDeser());
        this.add(float.class, new PrimitiveArrayDeserializers$FloatDeser());
        this.add(double.class, new PrimitiveArrayDeserializers$DoubleDeser());
        this.add(String.class, new PrimitiveArrayDeserializers$StringDeser());
        this.add(char.class, new PrimitiveArrayDeserializers$CharDeser());
    }

    public static HashMap<JavaType, JsonDeserializer<Object>> getAll() {
        return instance._allDeserializers;
    }

    private void add(Class<?> var1, JsonDeserializer<?> var2) {
        this._allDeserializers.put(TypeFactory.defaultInstance().constructType(var1), var2);
    }

    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromArray(var1, var2);
    }
}


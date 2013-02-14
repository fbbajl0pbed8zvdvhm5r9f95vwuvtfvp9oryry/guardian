package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.databind.JsonSerializer;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class NumberSerializers {
    protected NumberSerializers() {
    }

    public static void addAll(Map<String, JsonSerializer<?>> var0) {
        NumberSerializers$IntegerSerializer var1 = new NumberSerializers$IntegerSerializer();
        var0.put(Integer.class.getName(), var1);
        var0.put(int.class.getName(), var1);
        var0.put(Long.class.getName(), NumberSerializers$LongSerializer.instance);
        var0.put(long.class.getName(), NumberSerializers$LongSerializer.instance);
        var0.put(Byte.class.getName(), NumberSerializers$IntLikeSerializer.instance);
        var0.put(byte.class.getName(), NumberSerializers$IntLikeSerializer.instance);
        var0.put(Short.class.getName(), NumberSerializers$IntLikeSerializer.instance);
        var0.put(short.class.getName(), NumberSerializers$IntLikeSerializer.instance);
        var0.put(Float.class.getName(), NumberSerializers$FloatSerializer.instance);
        var0.put(float.class.getName(), NumberSerializers$FloatSerializer.instance);
        var0.put(Double.class.getName(), NumberSerializers$DoubleSerializer.instance);
        var0.put(double.class.getName(), NumberSerializers$DoubleSerializer.instance);
    }
}


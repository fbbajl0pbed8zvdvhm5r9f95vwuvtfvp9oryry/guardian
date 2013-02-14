package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$StringKD extends StdKeyDeserializer {
    private static final StdKeyDeserializer$StringKD sString = new StdKeyDeserializer$StringKD(String.class);
    private static final StdKeyDeserializer$StringKD sObject = new StdKeyDeserializer$StringKD(Object.class);

    private StdKeyDeserializer$StringKD(Class<?> var1) {
        super(var1);
    }

    public static StdKeyDeserializer$StringKD forType(Class<?> var0) {
        if (var0 == String.class) {
            return sString;
        } else {
            return var0 == Object.class ? sObject : new StdKeyDeserializer$StringKD(var0);
        }
    }

    public String _parse(String var1, DeserializationContext var2) {
        return var1;
    }
}


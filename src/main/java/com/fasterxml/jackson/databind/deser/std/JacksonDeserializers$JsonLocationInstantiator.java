package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonLocation;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.deser.CreatorProperty;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JacksonDeserializers$JsonLocationInstantiator extends ValueInstantiator {
    @Override
    public String getValueTypeDesc() {
        return JsonLocation.class.getName();
    }

    @Override
    public boolean canCreateFromObjectWith() {
        return true;
    }

    public CreatorProperty[] getFromObjectArguments(DeserializationConfig var1) {
        JavaType var2 = var1.constructType(int.class);
        JavaType var3 = var1.constructType(long.class);
        return new CreatorProperty[]{
            new CreatorProperty("sourceRef", var1.constructType(Object.class), null, null, null, 0, null),
            new CreatorProperty("byteOffset", var3, null, null, null, 1, null),
            new CreatorProperty("charOffset", var3, null, null, null, 2, null),
            new CreatorProperty("lineNr", var2, null, null, null, 3, null),
            new CreatorProperty("columnNr", var2, null, null, null, 4, null)
        };
    }

    @Override
    public Object createFromObjectWith(DeserializationContext var1, Object[] var2) {
        return new JsonLocation(var2[0], _long(var2[1]), _long(var2[2]), _int(var2[3]), _int(var2[4]));
    }

    private static final long _long(Object var0) {
        return var0 == null ? 0L : ((Number)var0).longValue();
    }

    private static final int _int(Object var0) {
        return var0 == null ? 0 : ((Number)var0).intValue();
    }
}


package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.lang.reflect.Constructor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$StringCtorKeyDeserializer extends StdKeyDeserializer {
    protected final Constructor<?> _ctor;

    public StdKeyDeserializer$StringCtorKeyDeserializer(Constructor<?> var1) {
        super(var1.getDeclaringClass());
        this._ctor = var1;
    }

    @Override
    public Object _parse(String var1, DeserializationContext var2) {
        return this._ctor.newInstance(var1);
    }
}


package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$StringFactoryKeyDeserializer extends StdKeyDeserializer {
    final Method _factoryMethod;

    public StdKeyDeserializer$StringFactoryKeyDeserializer(Method var1) {
        super(var1.getDeclaringClass());
        this._factoryMethod = var1;
    }

    @Override
    public Object _parse(String var1, DeserializationContext var2) {
        return this._factoryMethod.invoke(null, var1);
    }
}


package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class DefaultSerializerProvider$Impl extends DefaultSerializerProvider {
    public DefaultSerializerProvider$Impl() {
    }

    protected DefaultSerializerProvider$Impl(SerializerProvider var1, SerializationConfig var2, SerializerFactory var3) {
        super(var1, var2, var3);
    }

    public DefaultSerializerProvider$Impl createInstance(SerializationConfig var1, SerializerFactory var2) {
        return new DefaultSerializerProvider$Impl(this, var1, var2);
    }
}


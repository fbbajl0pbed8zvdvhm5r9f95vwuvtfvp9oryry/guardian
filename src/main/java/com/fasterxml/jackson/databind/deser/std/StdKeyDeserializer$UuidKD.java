package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$UuidKD extends StdKeyDeserializer {
    protected StdKeyDeserializer$UuidKD() {
        super(UUID.class);
    }

    @Override
    public Object _parse(String var1, DeserializationContext var2) {
        return UUID.fromString(var1);
    }
}


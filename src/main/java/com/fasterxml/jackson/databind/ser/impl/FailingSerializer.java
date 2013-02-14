package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerationException;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FailingSerializer extends StdSerializer<Object> {
    final String _msg;

    public FailingSerializer(String var1) {
        super(Object.class);
        this._msg = var1;
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        throw new JsonGenerationException(this._msg);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return null;
    }
}


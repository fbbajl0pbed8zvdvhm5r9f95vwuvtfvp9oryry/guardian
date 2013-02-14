package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UnknownSerializer extends StdSerializer<Object> {
    public UnknownSerializer() {
        super(Object.class);
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        if (var3.isEnabled(SerializationFeature.FAIL_ON_EMPTY_BEANS)) {
            this.failForEmpty(var1);
        }

        var2.writeStartObject();
        var2.writeEndObject();
    }

    @Override
    public final void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        if (var3.isEnabled(SerializationFeature.FAIL_ON_EMPTY_BEANS)) {
            this.failForEmpty(var1);
        }

        var4.writeTypePrefixForObject(var1, var2);
        var4.writeTypeSuffixForObject(var1, var2);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return null;
    }

    protected void failForEmpty(Object var1) {
        throw new JsonMappingException(
            "No serializer found for class "
                + var1.getClass().getName()
                + " and no properties discovered to create BeanSerializer (to avoid exception, disable SerializationConfig.SerializationFeature.FAIL_ON_EMPTY_BEANS) )"
        );
    }
}


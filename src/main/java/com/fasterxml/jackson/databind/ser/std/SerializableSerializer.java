package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializable;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsonschema.JsonSerializableSchema;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.concurrent.atomic.AtomicReference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class SerializableSerializer extends StdSerializer<JsonSerializable> {
    public static final SerializableSerializer instance = new SerializableSerializer();
    private static final AtomicReference<ObjectMapper> _mapperReference = new AtomicReference<>();

    protected SerializableSerializer() {
        super(JsonSerializable.class);
    }

    public void serialize(JsonSerializable var1, JsonGenerator var2, SerializerProvider var3) {
        var1.serialize(var2, var3);
    }

    public final void serializeWithType(JsonSerializable var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var1.serializeWithType(var2, var3, var4);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createObjectNode();
        String var4 = "any";
        String var5 = null;
        String var6 = null;
        if (var2 != null) {
            Class var7 = TypeFactory.rawClass(var2);
            if (var7.isAnnotationPresent(JsonSerializableSchema.class)) {
                JsonSerializableSchema var8 = var7.getAnnotation(JsonSerializableSchema.class);
                var4 = var8.schemaType();
                if (!"##irrelevant".equals(var8.schemaObjectPropertiesDefinition())) {
                    var5 = var8.schemaObjectPropertiesDefinition();
                }

                if (!"##irrelevant".equals(var8.schemaItemDefinition())) {
                    var6 = var8.schemaItemDefinition();
                }
            }
        }

        var3.put("type", var4);
        if (var5 != null) {
            try {
                var3.put("properties", _getObjectMapper().readTree(var5));
            } catch (IOException var10) {
                throw new JsonMappingException("Failed to parse @JsonSerializableSchema.schemaObjectPropertiesDefinition value");
            }
        }

        if (var6 != null) {
            try {
                var3.put("items", _getObjectMapper().readTree(var6));
            } catch (IOException var9) {
                throw new JsonMappingException("Failed to parse @JsonSerializableSchema.schemaItemDefinition value");
            }
        }

        return var3;
    }

    private static final synchronized ObjectMapper _getObjectMapper() {
        ObjectMapper var0 = _mapperReference.get();
        if (var0 == null) {
            var0 = new ObjectMapper();
            _mapperReference.set(var0);
        }

        return var0;
    }
}


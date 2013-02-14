package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StaticListSerializerBase;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class IndexedStringListSerializer extends StaticListSerializerBase<List<String>> implements ContextualSerializer {
    public static final IndexedStringListSerializer instance = new IndexedStringListSerializer();
    protected final JsonSerializer<String> _serializer;

    protected IndexedStringListSerializer() {
        this(null);
    }

    public IndexedStringListSerializer(JsonSerializer<?> var1) {
        super(List.class);
        this._serializer = var1;
    }

    @Override
    protected JsonNode contentSchema() {
        return this.createSchemaNode("string", true);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        JsonSerializer var3 = this._serializer;
        if (var3 == null) {
            var3 = var1.findValueSerializer(String.class, var2);
        } else if (var3 instanceof ContextualSerializer) {
            var3 = ((ContextualSerializer)var3).createContextual(var1, var2);
        }

        if (this.isDefaultSerializer(var3)) {
            var3 = null;
        }

        return var3 == this._serializer ? this : new IndexedStringListSerializer(var3);
    }

    public void serialize(List<String> var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeStartArray();
        if (this._serializer == null) {
            this.serializeContents(var1, var2, var3);
        } else {
            this.serializeUsingCustom(var1, var2, var3);
        }

        var2.writeEndArray();
    }

    public void serializeWithType(List<String> var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForArray(var1, var2);
        if (this._serializer == null) {
            this.serializeContents(var1, var2, var3);
        } else {
            this.serializeUsingCustom(var1, var2, var3);
        }

        var4.writeTypeSuffixForArray(var1, var2);
    }

    private final void serializeContents(List<String> var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = 0;

        try {
            for (int var5 = var1.size(); var4 < var5; var4++) {
                String var6 = (String)var1.get(var4);
                if (var6 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    var2.writeString(var6);
                }
            }
        } catch (Exception var7) {
            this.wrapAndThrow(var3, var7, var1, var4);
        }
    }

    private final void serializeUsingCustom(List<String> var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = 0;

        try {
            int var5 = var1.size();
            JsonSerializer var6 = this._serializer;

            for (var4 = 0; var4 < var5; var4++) {
                String var7 = (String)var1.get(var4);
                if (var7 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    var6.serialize(var7, var2, var3);
                }
            }
        } catch (Exception var8) {
            this.wrapAndThrow(var3, var8, var1, var4);
        }
    }
}


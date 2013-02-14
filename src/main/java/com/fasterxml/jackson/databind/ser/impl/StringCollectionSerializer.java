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
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class StringCollectionSerializer extends StaticListSerializerBase<Collection<String>> implements ContextualSerializer {
    public static final StringCollectionSerializer instance = new StringCollectionSerializer();
    protected final JsonSerializer<String> _serializer;

    protected StringCollectionSerializer() {
        this(null);
    }

    protected StringCollectionSerializer(JsonSerializer<?> var1) {
        super(Collection.class);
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

        return var3 == this._serializer ? this : new StringCollectionSerializer(var3);
    }

    public void serialize(Collection<String> var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeStartArray();
        if (this._serializer == null) {
            this.serializeContents(var1, var2, var3);
        } else {
            this.serializeUsingCustom(var1, var2, var3);
        }

        var2.writeEndArray();
    }

    public void serializeWithType(Collection<String> var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForArray(var1, var2);
        if (this._serializer == null) {
            this.serializeContents(var1, var2, var3);
        } else {
            this.serializeUsingCustom(var1, var2, var3);
        }

        var4.writeTypeSuffixForArray(var1, var2);
    }

    private final void serializeContents(Collection<String> var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._serializer != null) {
            this.serializeUsingCustom(var1, var2, var3);
        } else {
            int var4 = 0;

            for (String var6 : var1) {
                try {
                    if (var6 == null) {
                        var3.defaultSerializeNull(var2);
                    } else {
                        var2.writeString(var6);
                    }

                    var4++;
                } catch (Exception var8) {
                    this.wrapAndThrow(var3, var8, var1, var4);
                }
            }
        }
    }

    private void serializeUsingCustom(Collection<String> var1, JsonGenerator var2, SerializerProvider var3) {
        JsonSerializer var4 = this._serializer;
        byte var5 = 0;

        for (String var7 : var1) {
            try {
                if (var7 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    var4.serialize(var7, var2, var3);
                }
            } catch (Exception var9) {
                this.wrapAndThrow(var3, var9, var1, var5);
            }
        }
    }
}


package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AsArrayTypeSerializer extends TypeSerializerBase {
    public AsArrayTypeSerializer(TypeIdResolver var1, BeanProperty var2) {
        super(var1, var2);
    }

    public AsArrayTypeSerializer forProperty(BeanProperty var1) {
        return this._property == var1 ? this : new AsArrayTypeSerializer(this._idResolver, var1);
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.WRAPPER_ARRAY;
    }

    @Override
    public void writeTypePrefixForObject(Object var1, JsonGenerator var2) {
        var2.writeStartArray();
        var2.writeString(this.idFromValue(var1));
        var2.writeStartObject();
    }

    @Override
    public void writeTypePrefixForObject(Object var1, JsonGenerator var2, Class<?> var3) {
        var2.writeStartArray();
        var2.writeString(this.idFromValueAndType(var1, var3));
        var2.writeStartObject();
    }

    @Override
    public void writeTypePrefixForArray(Object var1, JsonGenerator var2) {
        var2.writeStartArray();
        var2.writeString(this.idFromValue(var1));
        var2.writeStartArray();
    }

    @Override
    public void writeTypePrefixForArray(Object var1, JsonGenerator var2, Class<?> var3) {
        var2.writeStartArray();
        var2.writeString(this.idFromValueAndType(var1, var3));
        var2.writeStartArray();
    }

    @Override
    public void writeTypePrefixForScalar(Object var1, JsonGenerator var2) {
        var2.writeStartArray();
        var2.writeString(this.idFromValue(var1));
    }

    @Override
    public void writeTypePrefixForScalar(Object var1, JsonGenerator var2, Class<?> var3) {
        var2.writeStartArray();
        var2.writeString(this.idFromValueAndType(var1, var3));
    }

    @Override
    public void writeTypeSuffixForObject(Object var1, JsonGenerator var2) {
        var2.writeEndObject();
        var2.writeEndArray();
    }

    @Override
    public void writeTypeSuffixForArray(Object var1, JsonGenerator var2) {
        var2.writeEndArray();
        var2.writeEndArray();
    }

    @Override
    public void writeTypeSuffixForScalar(Object var1, JsonGenerator var2) {
        var2.writeEndArray();
    }

    @Override
    public void writeCustomTypePrefixForObject(Object var1, JsonGenerator var2, String var3) {
        var2.writeStartArray();
        var2.writeString(var3);
        var2.writeStartObject();
    }

    @Override
    public void writeCustomTypePrefixForArray(Object var1, JsonGenerator var2, String var3) {
        var2.writeStartArray();
        var2.writeString(var3);
        var2.writeStartArray();
    }

    @Override
    public void writeCustomTypePrefixForScalar(Object var1, JsonGenerator var2, String var3) {
        var2.writeStartArray();
        var2.writeString(var3);
    }

    @Override
    public void writeCustomTypeSuffixForObject(Object var1, JsonGenerator var2, String var3) {
        this.writeTypeSuffixForObject(var1, var2);
    }

    @Override
    public void writeCustomTypeSuffixForArray(Object var1, JsonGenerator var2, String var3) {
        this.writeTypeSuffixForArray(var1, var2);
    }

    @Override
    public void writeCustomTypeSuffixForScalar(Object var1, JsonGenerator var2, String var3) {
        this.writeTypeSuffixForScalar(var1, var2);
    }
}


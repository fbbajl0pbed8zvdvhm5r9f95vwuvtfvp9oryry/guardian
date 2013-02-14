package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AsExternalTypeSerializer extends TypeSerializerBase {
    protected final String _typePropertyName;

    public AsExternalTypeSerializer(TypeIdResolver var1, BeanProperty var2, String var3) {
        super(var1, var2);
        this._typePropertyName = var3;
    }

    public AsExternalTypeSerializer forProperty(BeanProperty var1) {
        return this._property == var1 ? this : new AsExternalTypeSerializer(this._idResolver, var1, this._typePropertyName);
    }

    @Override
    public String getPropertyName() {
        return this._typePropertyName;
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.EXTERNAL_PROPERTY;
    }

    @Override
    public void writeTypePrefixForObject(Object var1, JsonGenerator var2) {
        this._writePrefix(var1, var2);
    }

    @Override
    public void writeTypePrefixForObject(Object var1, JsonGenerator var2, Class<?> var3) {
        this._writePrefix(var1, var2, var3);
    }

    @Override
    public void writeTypePrefixForArray(Object var1, JsonGenerator var2) {
        this._writePrefix(var1, var2);
    }

    @Override
    public void writeTypePrefixForArray(Object var1, JsonGenerator var2, Class<?> var3) {
        this._writePrefix(var1, var2, var3);
    }

    @Override
    public void writeTypePrefixForScalar(Object var1, JsonGenerator var2) {
        this._writePrefix(var1, var2);
    }

    @Override
    public void writeTypePrefixForScalar(Object var1, JsonGenerator var2, Class<?> var3) {
        this._writePrefix(var1, var2, var3);
    }

    @Override
    public void writeTypeSuffixForObject(Object var1, JsonGenerator var2) {
        this._writeSuffix(var1, var2, this.idFromValue(var1));
    }

    @Override
    public void writeTypeSuffixForArray(Object var1, JsonGenerator var2) {
        this._writeSuffix(var1, var2, this.idFromValue(var1));
    }

    @Override
    public void writeTypeSuffixForScalar(Object var1, JsonGenerator var2) {
        this._writeSuffix(var1, var2, this.idFromValue(var1));
    }

    @Override
    public void writeCustomTypePrefixForScalar(Object var1, JsonGenerator var2, String var3) {
        this._writePrefix(var1, var2);
    }

    @Override
    public void writeCustomTypePrefixForObject(Object var1, JsonGenerator var2, String var3) {
        this._writePrefix(var1, var2);
    }

    @Override
    public void writeCustomTypePrefixForArray(Object var1, JsonGenerator var2, String var3) {
        this._writePrefix(var1, var2);
    }

    @Override
    public void writeCustomTypeSuffixForScalar(Object var1, JsonGenerator var2, String var3) {
        this._writeSuffix(var1, var2, var3);
    }

    @Override
    public void writeCustomTypeSuffixForObject(Object var1, JsonGenerator var2, String var3) {
        this._writeSuffix(var1, var2, var3);
    }

    @Override
    public void writeCustomTypeSuffixForArray(Object var1, JsonGenerator var2, String var3) {
        this._writeSuffix(var1, var2, var3);
    }

    protected final void _writePrefix(Object var1, JsonGenerator var2) {
        var2.writeStartObject();
    }

    protected final void _writePrefix(Object var1, JsonGenerator var2, Class<?> var3) {
        var2.writeStartObject();
    }

    protected final void _writeSuffix(Object var1, JsonGenerator var2, String var3) {
        var2.writeEndObject();
        var2.writeStringField(this._typePropertyName, var3);
    }
}


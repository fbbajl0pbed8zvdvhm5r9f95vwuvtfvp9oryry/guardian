package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AsPropertyTypeSerializer extends AsArrayTypeSerializer {
    protected final String _typePropertyName;

    public AsPropertyTypeSerializer(TypeIdResolver var1, BeanProperty var2, String var3) {
        super(var1, var2);
        this._typePropertyName = var3;
    }

    public AsPropertyTypeSerializer forProperty(BeanProperty var1) {
        return this._property == var1 ? this : new AsPropertyTypeSerializer(this._idResolver, var1, this._typePropertyName);
    }

    @Override
    public String getPropertyName() {
        return this._typePropertyName;
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.PROPERTY;
    }

    @Override
    public void writeTypePrefixForObject(Object var1, JsonGenerator var2) {
        var2.writeStartObject();
        var2.writeStringField(this._typePropertyName, this.idFromValue(var1));
    }

    @Override
    public void writeTypePrefixForObject(Object var1, JsonGenerator var2, Class<?> var3) {
        var2.writeStartObject();
        var2.writeStringField(this._typePropertyName, this.idFromValueAndType(var1, var3));
    }

    @Override
    public void writeTypeSuffixForObject(Object var1, JsonGenerator var2) {
        var2.writeEndObject();
    }

    @Override
    public void writeCustomTypePrefixForObject(Object var1, JsonGenerator var2, String var3) {
        var2.writeStartObject();
        var2.writeStringField(this._typePropertyName, var3);
    }

    @Override
    public void writeCustomTypeSuffixForObject(Object var1, JsonGenerator var2, String var3) {
        var2.writeEndObject();
    }
}


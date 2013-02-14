package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AsExternalTypeDeserializer extends AsArrayTypeDeserializer {
    public AsExternalTypeDeserializer(JavaType var1, TypeIdResolver var2, String var3, boolean var4, Class<?> var5) {
        super(var1, var2, var3, var4, var5);
    }

    public AsExternalTypeDeserializer(AsExternalTypeDeserializer var1, BeanProperty var2) {
        super(var1, var2);
    }

    @Override
    public TypeDeserializer forProperty(BeanProperty var1) {
        return var1 == this._property ? this : new AsExternalTypeDeserializer(this, var1);
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.EXTERNAL_PROPERTY;
    }
}


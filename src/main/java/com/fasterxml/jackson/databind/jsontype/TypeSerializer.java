package com.fasterxml.jackson.databind.jsontype;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class TypeSerializer {
    public abstract TypeSerializer forProperty(BeanProperty beanProperty);

    public abstract JsonTypeInfo$As getTypeInclusion();

    public abstract String getPropertyName();

    public abstract TypeIdResolver getTypeIdResolver();

    public abstract void writeTypePrefixForScalar(Object object, JsonGenerator jsonGenerator);

    public abstract void writeTypePrefixForObject(Object object, JsonGenerator jsonGenerator);

    public abstract void writeTypePrefixForArray(Object object, JsonGenerator jsonGenerator);

    public abstract void writeTypeSuffixForScalar(Object object, JsonGenerator jsonGenerator);

    public abstract void writeTypeSuffixForObject(Object object, JsonGenerator jsonGenerator);

    public abstract void writeTypeSuffixForArray(Object object, JsonGenerator jsonGenerator);

    public void writeTypePrefixForScalar(Object var1, JsonGenerator var2, Class<?> var3) {
        this.writeTypePrefixForScalar(var1, var2);
    }

    public void writeTypePrefixForObject(Object var1, JsonGenerator var2, Class<?> var3) {
        this.writeTypePrefixForObject(var1, var2);
    }

    public void writeTypePrefixForArray(Object var1, JsonGenerator var2, Class<?> var3) {
        this.writeTypePrefixForArray(var1, var2);
    }

    public abstract void writeCustomTypePrefixForScalar(Object object, JsonGenerator jsonGenerator, String string);

    public abstract void writeCustomTypePrefixForObject(Object object, JsonGenerator jsonGenerator, String string);

    public abstract void writeCustomTypePrefixForArray(Object object, JsonGenerator jsonGenerator, String string);

    public abstract void writeCustomTypeSuffixForScalar(Object object, JsonGenerator jsonGenerator, String string);

    public abstract void writeCustomTypeSuffixForObject(Object object, JsonGenerator jsonGenerator, String string);

    public abstract void writeCustomTypeSuffixForArray(Object object, JsonGenerator jsonGenerator, String string);
}


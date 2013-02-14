package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.introspect.AnnotatedField;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class FieldProperty extends SettableBeanProperty {
    protected final AnnotatedField _annotated;
    protected final Field _field;

    public FieldProperty(BeanPropertyDefinition var1, JavaType var2, TypeDeserializer var3, Annotations var4, AnnotatedField var5) {
        super(var1, var2, var3, var4);
        this._annotated = var5;
        this._field = var5.getAnnotated();
    }

    protected FieldProperty(FieldProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._field = var1._field;
    }

    protected FieldProperty(FieldProperty var1, String var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._field = var1._field;
    }

    public FieldProperty withName(String var1) {
        return new FieldProperty(this, var1);
    }

    public FieldProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new FieldProperty(this, var1);
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._annotated.getAnnotation(var1);
    }

    @Override
    public AnnotatedMember getMember() {
        return this._annotated;
    }

    @Override
    public void deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3) {
        this.set(var3, this.deserialize(var1, var2));
    }

    @Override
    public Object deserializeSetAndReturn(JsonParser var1, DeserializationContext var2, Object var3) {
        return this.setAndReturn(var3, this.deserialize(var1, var2));
    }

    @Override
    public final void set(Object var1, Object var2) {
        try {
            this._field.set(var1, var2);
        } catch (Exception var4) {
            this._throwAsIOE(var4, var2);
        }
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        try {
            this._field.set(var1, var2);
        } catch (Exception var4) {
            this._throwAsIOE(var4, var2);
        }

        return var1;
    }
}


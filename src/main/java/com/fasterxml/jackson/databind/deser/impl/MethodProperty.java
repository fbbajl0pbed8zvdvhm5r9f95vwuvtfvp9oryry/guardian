package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.introspect.BeanPropertyDefinition;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MethodProperty extends SettableBeanProperty {
    protected final AnnotatedMethod _annotated;
    protected final Method _setter;

    public MethodProperty(BeanPropertyDefinition var1, JavaType var2, TypeDeserializer var3, Annotations var4, AnnotatedMethod var5) {
        super(var1, var2, var3, var4);
        this._annotated = var5;
        this._setter = var5.getAnnotated();
    }

    protected MethodProperty(MethodProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._setter = var1._setter;
    }

    protected MethodProperty(MethodProperty var1, String var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._setter = var1._setter;
    }

    public MethodProperty withName(String var1) {
        return new MethodProperty(this, var1);
    }

    public MethodProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new MethodProperty(this, var1);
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
            this._setter.invoke(var1, var2);
        } catch (Exception var4) {
            this._throwAsIOE(var4, var2);
        }
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        try {
            Object var3 = this._setter.invoke(var1, var2);
            return var3 == null ? var1 : var3;
        } catch (Exception var4) {
            this._throwAsIOE(var4, var2);
            return null;
        }
    }
}


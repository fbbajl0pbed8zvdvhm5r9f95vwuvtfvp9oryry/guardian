package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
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
public final class SetterlessProperty extends SettableBeanProperty {
    protected final AnnotatedMethod _annotated;
    protected final Method _getter;

    public SetterlessProperty(BeanPropertyDefinition var1, JavaType var2, TypeDeserializer var3, Annotations var4, AnnotatedMethod var5) {
        super(var1, var2, var3, var4);
        this._annotated = var5;
        this._getter = var5.getAnnotated();
    }

    protected SetterlessProperty(SetterlessProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._getter = var1._getter;
    }

    protected SetterlessProperty(SetterlessProperty var1, String var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._getter = var1._getter;
    }

    public SetterlessProperty withName(String var1) {
        return new SetterlessProperty(this, var1);
    }

    public SetterlessProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new SetterlessProperty(this, var1);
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
    public final void deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3) {
        JsonToken var4 = var1.getCurrentToken();
        if (var4 != JsonToken.VALUE_NULL) {
            Object var5;
            try {
                var5 = this._getter.invoke(var3);
            } catch (Exception var7) {
                this._throwAsIOE(var7);
                return;
            }

            if (var5 == null) {
                throw new JsonMappingException("Problem deserializing 'setterless' property '" + this.getName() + "': get method returned null");
            }

            this._valueDeserializer.deserialize(var1, var2, var5);
        }
    }

    @Override
    public Object deserializeSetAndReturn(JsonParser var1, DeserializationContext var2, Object var3) {
        this.deserializeAndSet(var1, var2, var3);
        return var3;
    }

    @Override
    public final void set(Object var1, Object var2) {
        throw new UnsupportedOperationException("Should never call 'set' on setterless property");
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        this.set(var1, var2);
        return null;
    }
}


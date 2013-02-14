package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class InnerClassProperty extends SettableBeanProperty {
    protected final SettableBeanProperty _delegate;
    protected final Constructor<?> _creator;

    public InnerClassProperty(SettableBeanProperty var1, Constructor<?> var2) {
        super(var1);
        this._delegate = var1;
        this._creator = var2;
    }

    protected InnerClassProperty(InnerClassProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._delegate = var1._delegate.withValueDeserializer(var2);
        this._creator = var1._creator;
    }

    protected InnerClassProperty(InnerClassProperty var1, String var2) {
        super(var1, var2);
        this._delegate = var1._delegate.withName(var2);
        this._creator = var1._creator;
    }

    public InnerClassProperty withName(String var1) {
        return new InnerClassProperty(this, var1);
    }

    public InnerClassProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new InnerClassProperty(this, var1);
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._delegate.getAnnotation(var1);
    }

    @Override
    public AnnotatedMember getMember() {
        return this._delegate.getMember();
    }

    @Override
    public void deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3) {
        JsonToken var4 = var1.getCurrentToken();
        Object var5;
        if (var4 == JsonToken.VALUE_NULL) {
            var5 = this._nullProvider == null ? null : this._nullProvider.nullValue(var2);
        } else if (this._valueTypeDeserializer != null) {
            var5 = this._valueDeserializer.deserializeWithType(var1, var2, this._valueTypeDeserializer);
        } else {
            try {
                var5 = this._creator.newInstance(var3);
            } catch (Exception var7) {
                ClassUtil.unwrapAndThrowAsIAE(
                    var7, "Failed to instantiate class " + this._creator.getDeclaringClass().getName() + ", problem: " + var7.getMessage()
                );
                var5 = null;
            }

            this._valueDeserializer.deserialize(var1, var2, var5);
        }

        this.set(var3, var5);
    }

    @Override
    public Object deserializeSetAndReturn(JsonParser var1, DeserializationContext var2, Object var3) {
        return this.setAndReturn(var3, this.deserialize(var1, var2));
    }

    @Override
    public final void set(Object var1, Object var2) {
        this._delegate.set(var1, var2);
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        return this._delegate.setAndReturn(var1, var2);
    }
}


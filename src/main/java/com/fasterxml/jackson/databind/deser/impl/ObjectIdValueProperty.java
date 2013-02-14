package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectIdValueProperty extends SettableBeanProperty {
    protected final ObjectIdReader _objectIdReader;

    public ObjectIdValueProperty(ObjectIdReader var1) {
        super(var1.propertyName, var1.idType, null, null);
        this._objectIdReader = var1;
        this._valueDeserializer = var1.deserializer;
    }

    protected ObjectIdValueProperty(ObjectIdValueProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._objectIdReader = var1._objectIdReader;
    }

    protected ObjectIdValueProperty(ObjectIdValueProperty var1, String var2) {
        super(var1, var2);
        this._objectIdReader = var1._objectIdReader;
    }

    public ObjectIdValueProperty withName(String var1) {
        return new ObjectIdValueProperty(this, var1);
    }

    public ObjectIdValueProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new ObjectIdValueProperty(this, var1);
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return null;
    }

    @Override
    public AnnotatedMember getMember() {
        return null;
    }

    @Override
    public void deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3) {
        this.deserializeSetAndReturn(var1, var2, var3);
    }

    @Override
    public Object deserializeSetAndReturn(JsonParser var1, DeserializationContext var2, Object var3) {
        Object var4 = this._valueDeserializer.deserialize(var1, var2);
        ReadableObjectId var5 = var2.findObjectId(var4, this._objectIdReader.generator);
        var5.bindItem(var3);
        SettableBeanProperty var6 = this._objectIdReader.idProperty;
        return var6 != null ? var6.setAndReturn(var3, var4) : var3;
    }

    @Override
    public void set(Object var1, Object var2) {
        this.setAndReturn(var1, var2);
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        SettableBeanProperty var3 = this._objectIdReader.idProperty;
        if (var3 == null) {
            throw new UnsupportedOperationException("Should not call set() on ObjectIdProperty that has no SettableBeanProperty");
        } else {
            return var3.setAndReturn(var1, var2);
        }
    }
}


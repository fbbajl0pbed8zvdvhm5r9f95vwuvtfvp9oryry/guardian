package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.annotation.Annotation;
import java.util.Collection;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ManagedReferenceProperty extends SettableBeanProperty {
    protected final String _referenceName;
    protected final boolean _isContainer;
    protected final SettableBeanProperty _managedProperty;
    protected final SettableBeanProperty _backProperty;

    public ManagedReferenceProperty(SettableBeanProperty var1, String var2, SettableBeanProperty var3, Annotations var4, boolean var5) {
        super(var1.getName(), var1.getType(), var1.getValueTypeDeserializer(), var4);
        this._referenceName = var2;
        this._managedProperty = var1;
        this._backProperty = var3;
        this._isContainer = var5;
    }

    protected ManagedReferenceProperty(ManagedReferenceProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._referenceName = var1._referenceName;
        this._isContainer = var1._isContainer;
        this._managedProperty = var1._managedProperty;
        this._backProperty = var1._backProperty;
    }

    protected ManagedReferenceProperty(ManagedReferenceProperty var1, String var2) {
        super(var1, var2);
        this._referenceName = var1._referenceName;
        this._isContainer = var1._isContainer;
        this._managedProperty = var1._managedProperty;
        this._backProperty = var1._backProperty;
    }

    public ManagedReferenceProperty withName(String var1) {
        return new ManagedReferenceProperty(this, var1);
    }

    public ManagedReferenceProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new ManagedReferenceProperty(this, var1);
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._managedProperty.getAnnotation(var1);
    }

    @Override
    public AnnotatedMember getMember() {
        return this._managedProperty.getMember();
    }

    @Override
    public void deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3) {
        this.set(var3, this._managedProperty.deserialize(var1, var2));
    }

    @Override
    public Object deserializeSetAndReturn(JsonParser var1, DeserializationContext var2, Object var3) {
        return this.setAndReturn(var3, this.deserialize(var1, var2));
    }

    @Override
    public final void set(Object var1, Object var2) {
        this.setAndReturn(var1, var2);
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        Object var3 = this._managedProperty.setAndReturn(var1, var2);
        if (var2 != null) {
            if (this._isContainer) {
                if (var2 instanceof Object[]) {
                    for (Object var7 : (Object[])var2) {
                        if (var7 != null) {
                            this._backProperty.set(var7, var1);
                        }
                    }
                } else if (var2 instanceof Collection) {
                    for (Object var10 : (Collection)var2) {
                        if (var10 != null) {
                            this._backProperty.set(var10, var1);
                        }
                    }
                } else {
                    if (!(var2 instanceof Map)) {
                        throw new IllegalStateException(
                            "Unsupported container type (" + var2.getClass().getName() + ") when resolving reference '" + this._referenceName + "'"
                        );
                    }

                    for (Object var11 : ((Map)var2).values()) {
                        if (var11 != null) {
                            this._backProperty.set(var11, var1);
                        }
                    }
                }
            } else {
                this._backProperty.set(var2, var1);
            }
        }

        return var3;
    }
}


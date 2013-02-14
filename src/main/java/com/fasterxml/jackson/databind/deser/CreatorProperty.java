package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedParameter;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.Annotations;
import java.lang.annotation.Annotation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CreatorProperty extends SettableBeanProperty {
    protected final AnnotatedParameter _annotated;
    protected final Object _injectableValueId;

    public CreatorProperty(String var1, JavaType var2, TypeDeserializer var3, Annotations var4, AnnotatedParameter var5, int var6, Object var7) {
        super(var1, var2, var3, var4);
        this._annotated = var5;
        this._propertyIndex = var6;
        this._injectableValueId = var7;
    }

    protected CreatorProperty(CreatorProperty var1, String var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._injectableValueId = var1._injectableValueId;
    }

    protected CreatorProperty(CreatorProperty var1, JsonDeserializer<?> var2) {
        super(var1, var2);
        this._annotated = var1._annotated;
        this._injectableValueId = var1._injectableValueId;
    }

    public CreatorProperty withName(String var1) {
        return new CreatorProperty(this, var1);
    }

    public CreatorProperty withValueDeserializer(JsonDeserializer<?> var1) {
        return new CreatorProperty(this, var1);
    }

    public Object findInjectableValue(DeserializationContext var1, Object var2) {
        if (this._injectableValueId == null) {
            throw new IllegalStateException("Property '" + this.getName() + "' (type " + this.getClass().getName() + ") has no injectable value id configured");
        } else {
            return var1.findInjectableValue(this._injectableValueId, this, var2);
        }
    }

    public void inject(DeserializationContext var1, Object var2) {
        this.set(var2, this.findInjectableValue(var1, var2));
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        return this._annotated == null ? null : this._annotated.getAnnotation(var1);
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
    public void set(Object var1, Object var2) {
        throw new IllegalStateException("Method should never be called on a " + this.getClass().getName());
    }

    @Override
    public Object setAndReturn(Object var1, Object var2) {
        return var1;
    }

    @Override
    public Object getInjectableValueId() {
        return this._injectableValueId;
    }

    @Override
    public String toString() {
        return "[creator property, name '" + this.getName() + "'; inject id '" + this._injectableValueId + "']";
    }
}


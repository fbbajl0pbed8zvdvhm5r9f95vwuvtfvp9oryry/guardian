package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class TypeDeserializerBase extends TypeDeserializer {
    protected final TypeIdResolver _idResolver;
    protected final JavaType _baseType;
    protected final BeanProperty _property;
    protected final JavaType _defaultImpl;
    protected final String _typePropertyName;
    protected final boolean _typeIdVisible;
    protected final HashMap<String, JsonDeserializer<Object>> _deserializers;
    protected JsonDeserializer<Object> _defaultImplDeserializer;

    protected TypeDeserializerBase(JavaType var1, TypeIdResolver var2, String var3, boolean var4, Class<?> var5) {
        this._baseType = var1;
        this._idResolver = var2;
        this._typePropertyName = var3;
        this._typeIdVisible = var4;
        this._deserializers = new HashMap<>();
        if (var5 == null) {
            this._defaultImpl = null;
        } else {
            this._defaultImpl = var1.forcedNarrowBy(var5);
        }

        this._property = null;
    }

    protected TypeDeserializerBase(TypeDeserializerBase var1, BeanProperty var2) {
        this._baseType = var1._baseType;
        this._idResolver = var1._idResolver;
        this._typePropertyName = var1._typePropertyName;
        this._typeIdVisible = var1._typeIdVisible;
        this._deserializers = var1._deserializers;
        this._defaultImpl = var1._defaultImpl;
        this._defaultImplDeserializer = var1._defaultImplDeserializer;
        this._property = var2;
    }

    @Override
    public abstract TypeDeserializer forProperty(BeanProperty beanProperty);

    @Override
    public abstract JsonTypeInfo$As getTypeInclusion();

    public String baseTypeName() {
        return this._baseType.getRawClass().getName();
    }

    @Override
    public final String getPropertyName() {
        return this._typePropertyName;
    }

    @Override
    public TypeIdResolver getTypeIdResolver() {
        return this._idResolver;
    }

    @Override
    public Class<?> getDefaultImpl() {
        return this._defaultImpl == null ? null : this._defaultImpl.getRawClass();
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append('[').append(this.getClass().getName());
        var1.append("; base-type:").append(this._baseType);
        var1.append("; id-resolver: ").append(this._idResolver);
        var1.append(']');
        return var1.toString();
    }

    protected final JsonDeserializer<Object> _findDeserializer(DeserializationContext var1, String var2) {
        synchronized (this._deserializers) {
            JsonDeserializer var3 = this._deserializers.get(var2);
            if (var3 == null) {
                JavaType var5 = this._idResolver.typeFromId(var2);
                if (var5 == null) {
                    if (this._defaultImpl == null) {
                        throw var1.unknownTypeException(this._baseType, var2);
                    }

                    var3 = this._findDefaultImplDeserializer(var1);
                } else {
                    if (this._baseType != null && this._baseType.getClass() == var5.getClass()) {
                        var5 = this._baseType.narrowBy(var5.getRawClass());
                    }

                    var3 = var1.findContextualValueDeserializer(var5, this._property);
                }

                this._deserializers.put(var2, var3);
            }

            return var3;
        }
    }

    protected final JsonDeserializer<Object> _findDefaultImplDeserializer(DeserializationContext var1) {
        if (this._defaultImpl == null) {
            return null;
        }

        synchronized (this._defaultImpl) {
            if (this._defaultImplDeserializer == null) {
                this._defaultImplDeserializer = var1.findContextualValueDeserializer(this._defaultImpl, this._property);
            }

            return this._defaultImplDeserializer;
        }
    }
}


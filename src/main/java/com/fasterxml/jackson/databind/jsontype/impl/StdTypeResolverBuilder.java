package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdTypeResolverBuilder implements TypeResolverBuilder<StdTypeResolverBuilder> {
    protected JsonTypeInfo$Id _idType;
    protected JsonTypeInfo$As _includeAs;
    protected String _typeProperty;
    protected boolean _typeIdVisible = false;
    protected Class<?> _defaultImpl;
    protected TypeIdResolver _customIdResolver;

    public static StdTypeResolverBuilder noTypeInfoBuilder() {
        return new StdTypeResolverBuilder().init(JsonTypeInfo$Id.NONE, null);
    }

    public StdTypeResolverBuilder init(JsonTypeInfo$Id var1, TypeIdResolver var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("idType can not be null");
        }

        this._idType = var1;
        this._customIdResolver = var2;
        this._typeProperty = var1.getDefaultPropertyName();
        return this;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public TypeSerializer buildTypeSerializer(SerializationConfig var1, JavaType var2, Collection<NamedType> var3) {
        if (this._idType == JsonTypeInfo$Id.NONE) {
            return null;
        }

        TypeIdResolver var4 = this.idResolver(var1, var2, var3, true, false);
        switch (this._includeAs) {
            case WRAPPER_ARRAY:
                return new AsArrayTypeSerializer(var4, null);
            case PROPERTY:
                return new AsPropertyTypeSerializer(var4, null, this._typeProperty);
            case WRAPPER_OBJECT:
                return new AsWrapperTypeSerializer(var4, null);
            case EXTERNAL_PROPERTY:
                return new AsExternalTypeSerializer(var4, null, this._typeProperty);
            default:
                throw new IllegalStateException("Do not know how to construct standard type serializer for inclusion type: " + this._includeAs);
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public TypeDeserializer buildTypeDeserializer(DeserializationConfig var1, JavaType var2, Collection<NamedType> var3) {
        if (this._idType == JsonTypeInfo$Id.NONE) {
            return null;
        }

        TypeIdResolver var4 = this.idResolver(var1, var2, var3, false, true);
        switch (this._includeAs) {
            case WRAPPER_ARRAY:
                return new AsArrayTypeDeserializer(var2, var4, this._typeProperty, this._typeIdVisible, this._defaultImpl);
            case PROPERTY:
                return new AsPropertyTypeDeserializer(var2, var4, this._typeProperty, this._typeIdVisible, this._defaultImpl);
            case WRAPPER_OBJECT:
                return new AsWrapperTypeDeserializer(var2, var4, this._typeProperty, this._typeIdVisible, this._defaultImpl);
            case EXTERNAL_PROPERTY:
                return new AsExternalTypeDeserializer(var2, var4, this._typeProperty, this._typeIdVisible, this._defaultImpl);
            default:
                throw new IllegalStateException("Do not know how to construct standard type serializer for inclusion type: " + this._includeAs);
        }
    }

    public StdTypeResolverBuilder inclusion(JsonTypeInfo$As var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("includeAs can not be null");
        }

        this._includeAs = var1;
        return this;
    }

    public StdTypeResolverBuilder typeProperty(String var1) {
        if (var1 == null || var1.length() == 0) {
            var1 = this._idType.getDefaultPropertyName();
        }

        this._typeProperty = var1;
        return this;
    }

    public StdTypeResolverBuilder defaultImpl(Class<?> var1) {
        this._defaultImpl = var1;
        return this;
    }

    public StdTypeResolverBuilder typeIdVisibility(boolean var1) {
        this._typeIdVisible = var1;
        return this;
    }

    public String getTypeProperty() {
        return this._typeProperty;
    }

    @Override
    public Class<?> getDefaultImpl() {
        return this._defaultImpl;
    }

    public boolean isTypeIdVisible() {
        return this._typeIdVisible;
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected TypeIdResolver idResolver(MapperConfig<?> var1, JavaType var2, Collection<NamedType> var3, boolean var4, boolean var5) {
        if (this._customIdResolver != null) {
            return this._customIdResolver;
        }

        if (this._idType == null) {
            throw new IllegalStateException("Can not build, 'init()' not yet called");
        }

        switch (this._idType) {
            case CLASS:
                return new ClassNameIdResolver(var2, var1.getTypeFactory());
            case MINIMAL_CLASS:
                return new MinimalClassNameIdResolver(var2, var1.getTypeFactory());
            case NAME:
                return TypeNameIdResolver.construct(var1, var2, var3, var4, var5);
            case NONE:
                return null;
            case CUSTOM:
            default:
                throw new IllegalStateException("Do not know how to construct standard type id resolver for idType: " + this._idType);
        }
    }
}


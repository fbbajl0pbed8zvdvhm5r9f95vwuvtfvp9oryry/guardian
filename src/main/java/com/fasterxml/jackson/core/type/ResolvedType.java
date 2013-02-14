package com.fasterxml.jackson.core.type;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ResolvedType {
    public abstract Class<?> getRawClass();

    public abstract boolean hasRawClass(Class<?> class_);

    public abstract boolean isAbstract();

    public abstract boolean isConcrete();

    public abstract boolean isThrowable();

    public abstract boolean isArrayType();

    public abstract boolean isEnumType();

    public abstract boolean isInterface();

    public abstract boolean isPrimitive();

    public abstract boolean isFinal();

    public abstract boolean isContainerType();

    public abstract boolean isCollectionLikeType();

    public abstract boolean isMapLikeType();

    public abstract boolean hasGenericTypes();

    public abstract ResolvedType getKeyType();

    public abstract ResolvedType getContentType();

    public abstract int containedTypeCount();

    public abstract ResolvedType containedType(int i);

    public abstract String containedTypeName(int i);

    public abstract String toCanonical();
}


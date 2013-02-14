package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import java.lang.reflect.Array;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayType extends TypeBase {
    protected final JavaType _componentType;
    protected final Object _emptyArray;

    private ArrayType(JavaType var1, Object var2, Object var3, Object var4) {
        super(var2.getClass(), var1.hashCode(), var3, var4);
        this._componentType = var1;
        this._emptyArray = var2;
    }

    public static ArrayType construct(JavaType var0, Object var1, Object var2) {
        Object var3 = Array.newInstance(var0.getRawClass(), 0);
        return new ArrayType(var0, var3, null, null);
    }

    public ArrayType withTypeHandler(Object var1) {
        return var1 == this._typeHandler ? this : new ArrayType(this._componentType, this._emptyArray, this._valueHandler, var1);
    }

    public ArrayType withContentTypeHandler(Object var1) {
        return var1 == this._componentType.getTypeHandler()
            ? this
            : new ArrayType(this._componentType.withTypeHandler(var1), this._emptyArray, this._valueHandler, this._typeHandler);
    }

    public ArrayType withValueHandler(Object var1) {
        return var1 == this._valueHandler ? this : new ArrayType(this._componentType, this._emptyArray, var1, this._typeHandler);
    }

    public ArrayType withContentValueHandler(Object var1) {
        return var1 == this._componentType.getValueHandler()
            ? this
            : new ArrayType(this._componentType.withValueHandler(var1), this._emptyArray, this._valueHandler, this._typeHandler);
    }

    @Override
    protected String buildCanonicalName() {
        return this._class.getName();
    }

    @Override
    protected JavaType _narrow(Class<?> var1) {
        if (!var1.isArray()) {
            throw new IllegalArgumentException("Incompatible narrowing operation: trying to narrow " + this.toString() + " to class " + var1.getName());
        }

        Class var2 = var1.getComponentType();
        JavaType var3 = TypeFactory.defaultInstance().constructType(var2);
        return construct(var3, this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType narrowContentsBy(Class<?> var1) {
        return var1 == this._componentType.getRawClass() ? this : construct(this._componentType.narrowBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType widenContentsBy(Class<?> var1) {
        return var1 == this._componentType.getRawClass() ? this : construct(this._componentType.widenBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public boolean isArrayType() {
        return true;
    }

    @Override
    public boolean isAbstract() {
        return false;
    }

    @Override
    public boolean isConcrete() {
        return true;
    }

    @Override
    public boolean hasGenericTypes() {
        return this._componentType.hasGenericTypes();
    }

    @Override
    public String containedTypeName(int var1) {
        return var1 == 0 ? "E" : null;
    }

    @Override
    public boolean isContainerType() {
        return true;
    }

    @Override
    public JavaType getContentType() {
        return this._componentType;
    }

    @Override
    public int containedTypeCount() {
        return 1;
    }

    @Override
    public JavaType containedType(int var1) {
        return var1 == 0 ? this._componentType : null;
    }

    @Override
    public StringBuilder getGenericSignature(StringBuilder var1) {
        var1.append('[');
        return this._componentType.getGenericSignature(var1);
    }

    @Override
    public StringBuilder getErasedSignature(StringBuilder var1) {
        var1.append('[');
        return this._componentType.getErasedSignature(var1);
    }

    @Override
    public String toString() {
        return "[array type, component type: " + this._componentType + "]";
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        ArrayType var2 = (ArrayType)var1;
        return this._componentType.equals(var2._componentType);
    }
}


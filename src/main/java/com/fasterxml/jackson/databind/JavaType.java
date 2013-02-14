package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.type.ResolvedType;
import java.lang.reflect.Modifier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JavaType extends ResolvedType {
    protected final Class<?> _class;
    protected final int _hashCode;
    protected final Object _valueHandler;
    protected final Object _typeHandler;

    public JavaType(Class<?> var1, int var2, Object var3, Object var4) {
        this._class = var1;
        this._hashCode = var1.getName().hashCode() + var2;
        this._valueHandler = var3;
        this._typeHandler = var4;
    }

    public abstract JavaType withTypeHandler(Object object);

    public abstract JavaType withContentTypeHandler(Object object);

    public abstract JavaType withValueHandler(Object object);

    public abstract JavaType withContentValueHandler(Object object);

    public JavaType narrowBy(Class<?> var1) {
        if (var1 == this._class) {
            return this;
        }

        this._assertSubclass(var1, this._class);
        JavaType var2 = this._narrow(var1);
        if (this._valueHandler != var2.getValueHandler()) {
            var2 = var2.withValueHandler(this._valueHandler);
        }

        if (this._typeHandler != var2.getTypeHandler()) {
            var2 = var2.withTypeHandler(this._typeHandler);
        }

        return var2;
    }

    public JavaType forcedNarrowBy(Class<?> var1) {
        if (var1 == this._class) {
            return this;
        }

        JavaType var2 = this._narrow(var1);
        if (this._valueHandler != var2.getValueHandler()) {
            var2 = var2.withValueHandler(this._valueHandler);
        }

        if (this._typeHandler != var2.getTypeHandler()) {
            var2 = var2.withTypeHandler(this._typeHandler);
        }

        return var2;
    }

    public JavaType widenBy(Class<?> var1) {
        if (var1 == this._class) {
            return this;
        }

        this._assertSubclass(this._class, var1);
        return this._widen(var1);
    }

    protected abstract JavaType _narrow(Class<?> class_);

    protected JavaType _widen(Class<?> var1) {
        return this._narrow(var1);
    }

    public abstract JavaType narrowContentsBy(Class<?> class_);

    public abstract JavaType widenContentsBy(Class<?> class_);

    @Override
    public final Class<?> getRawClass() {
        return this._class;
    }

    @Override
    public final boolean hasRawClass(Class<?> var1) {
        return this._class == var1;
    }

    @Override
    public boolean isAbstract() {
        return Modifier.isAbstract(this._class.getModifiers());
    }

    @Override
    public boolean isConcrete() {
        int var1 = this._class.getModifiers();
        return (var1 & 1536) == 0 ? true : this._class.isPrimitive();
    }

    @Override
    public boolean isThrowable() {
        return Throwable.class.isAssignableFrom(this._class);
    }

    @Override
    public boolean isArrayType() {
        return false;
    }

    @Override
    public final boolean isEnumType() {
        return this._class.isEnum();
    }

    @Override
    public final boolean isInterface() {
        return this._class.isInterface();
    }

    @Override
    public final boolean isPrimitive() {
        return this._class.isPrimitive();
    }

    @Override
    public final boolean isFinal() {
        return Modifier.isFinal(this._class.getModifiers());
    }

    @Override
    public abstract boolean isContainerType();

    @Override
    public boolean isCollectionLikeType() {
        return false;
    }

    @Override
    public boolean isMapLikeType() {
        return false;
    }

    @Override
    public boolean hasGenericTypes() {
        return this.containedTypeCount() > 0;
    }

    public JavaType getKeyType() {
        return null;
    }

    public JavaType getContentType() {
        return null;
    }

    @Override
    public int containedTypeCount() {
        return 0;
    }

    public JavaType containedType(int var1) {
        return null;
    }

    @Override
    public String containedTypeName(int var1) {
        return null;
    }

    public <T> T getValueHandler() {
        return (T)this._valueHandler;
    }

    public <T> T getTypeHandler() {
        return (T)this._typeHandler;
    }

    public String getGenericSignature() {
        StringBuilder var1 = new StringBuilder(40);
        this.getGenericSignature(var1);
        return var1.toString();
    }

    public abstract StringBuilder getGenericSignature(StringBuilder stringBuilder);

    public String getErasedSignature() {
        StringBuilder var1 = new StringBuilder(40);
        this.getErasedSignature(var1);
        return var1.toString();
    }

    public abstract StringBuilder getErasedSignature(StringBuilder stringBuilder);

    protected void _assertSubclass(Class<?> var1, Class<?> var2) {
        if (!this._class.isAssignableFrom(var1)) {
            throw new IllegalArgumentException("Class " + var1.getName() + " is not assignable to " + this._class.getName());
        }
    }

    @Override
    public abstract String toString();

    @Override
    public abstract boolean equals(Object object);

    @Override
    public final int hashCode() {
        return this._hashCode;
    }
}


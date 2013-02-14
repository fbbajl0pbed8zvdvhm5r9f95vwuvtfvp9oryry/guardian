package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CollectionLikeType extends TypeBase {
    protected final JavaType _elementType;

    protected CollectionLikeType(Class<?> var1, JavaType var2, Object var3, Object var4) {
        super(var1, var2.hashCode(), var3, var4);
        this._elementType = var2;
    }

    @Override
    protected JavaType _narrow(Class<?> var1) {
        return new CollectionLikeType(var1, this._elementType, this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType narrowContentsBy(Class<?> var1) {
        return var1 == this._elementType.getRawClass()
            ? this
            : new CollectionLikeType(this._class, this._elementType.narrowBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType widenContentsBy(Class<?> var1) {
        return var1 == this._elementType.getRawClass()
            ? this
            : new CollectionLikeType(this._class, this._elementType.widenBy(var1), this._valueHandler, this._typeHandler);
    }

    public static CollectionLikeType construct(Class<?> var0, JavaType var1) {
        return new CollectionLikeType(var0, var1, null, null);
    }

    public CollectionLikeType withTypeHandler(Object var1) {
        return new CollectionLikeType(this._class, this._elementType, this._valueHandler, var1);
    }

    public CollectionLikeType withContentTypeHandler(Object var1) {
        return new CollectionLikeType(this._class, this._elementType.withTypeHandler(var1), this._valueHandler, this._typeHandler);
    }

    public CollectionLikeType withValueHandler(Object var1) {
        return new CollectionLikeType(this._class, this._elementType, var1, this._typeHandler);
    }

    public CollectionLikeType withContentValueHandler(Object var1) {
        return new CollectionLikeType(this._class, this._elementType.withValueHandler(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public boolean isContainerType() {
        return true;
    }

    @Override
    public boolean isCollectionLikeType() {
        return true;
    }

    @Override
    public JavaType getContentType() {
        return this._elementType;
    }

    @Override
    public int containedTypeCount() {
        return 1;
    }

    @Override
    public JavaType containedType(int var1) {
        return var1 == 0 ? this._elementType : null;
    }

    @Override
    public String containedTypeName(int var1) {
        return var1 == 0 ? "E" : null;
    }

    @Override
    public StringBuilder getErasedSignature(StringBuilder var1) {
        return _classSignature(this._class, var1, true);
    }

    @Override
    public StringBuilder getGenericSignature(StringBuilder var1) {
        _classSignature(this._class, var1, false);
        var1.append('<');
        this._elementType.getGenericSignature(var1);
        var1.append(">;");
        return var1;
    }

    @Override
    protected String buildCanonicalName() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this._class.getName());
        if (this._elementType != null) {
            var1.append('<');
            var1.append(this._elementType.toCanonical());
            var1.append('>');
        }

        return var1.toString();
    }

    public boolean isTrueCollectionType() {
        return Collection.class.isAssignableFrom(this._class);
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

        CollectionLikeType var2 = (CollectionLikeType)var1;
        return this._class == var2._class && this._elementType.equals(var2._elementType);
    }

    @Override
    public String toString() {
        return "[collection-like type; class " + this._class.getName() + ", contains " + this._elementType + "]";
    }
}


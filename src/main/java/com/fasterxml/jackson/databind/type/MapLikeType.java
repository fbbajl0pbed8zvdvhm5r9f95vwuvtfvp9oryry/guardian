package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class MapLikeType extends TypeBase {
    protected final JavaType _keyType;
    protected final JavaType _valueType;

    protected MapLikeType(Class<?> var1, JavaType var2, JavaType var3, Object var4, Object var5) {
        super(var1, var2.hashCode() ^ var3.hashCode(), var4, var5);
        this._keyType = var2;
        this._valueType = var3;
    }

    public static MapLikeType construct(Class<?> var0, JavaType var1, JavaType var2) {
        return new MapLikeType(var0, var1, var2, null, null);
    }

    @Override
    protected JavaType _narrow(Class<?> var1) {
        return new MapLikeType(var1, this._keyType, this._valueType, this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType narrowContentsBy(Class<?> var1) {
        return var1 == this._valueType.getRawClass()
            ? this
            : new MapLikeType(this._class, this._keyType, this._valueType.narrowBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType widenContentsBy(Class<?> var1) {
        return var1 == this._valueType.getRawClass()
            ? this
            : new MapLikeType(this._class, this._keyType, this._valueType.widenBy(var1), this._valueHandler, this._typeHandler);
    }

    public JavaType narrowKey(Class<?> var1) {
        return var1 == this._keyType.getRawClass()
            ? this
            : new MapLikeType(this._class, this._keyType.narrowBy(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    public JavaType widenKey(Class<?> var1) {
        return var1 == this._keyType.getRawClass()
            ? this
            : new MapLikeType(this._class, this._keyType.widenBy(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    public MapLikeType withTypeHandler(Object var1) {
        return new MapLikeType(this._class, this._keyType, this._valueType, this._valueHandler, var1);
    }

    public MapLikeType withContentTypeHandler(Object var1) {
        return new MapLikeType(this._class, this._keyType, this._valueType.withTypeHandler(var1), this._valueHandler, this._typeHandler);
    }

    public MapLikeType withValueHandler(Object var1) {
        return new MapLikeType(this._class, this._keyType, this._valueType, var1, this._typeHandler);
    }

    public MapLikeType withContentValueHandler(Object var1) {
        return new MapLikeType(this._class, this._keyType, this._valueType.withValueHandler(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    protected String buildCanonicalName() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this._class.getName());
        if (this._keyType != null) {
            var1.append('<');
            var1.append(this._keyType.toCanonical());
            var1.append(',');
            var1.append(this._valueType.toCanonical());
            var1.append('>');
        }

        return var1.toString();
    }

    @Override
    public boolean isContainerType() {
        return true;
    }

    @Override
    public boolean isMapLikeType() {
        return true;
    }

    @Override
    public JavaType getKeyType() {
        return this._keyType;
    }

    @Override
    public JavaType getContentType() {
        return this._valueType;
    }

    @Override
    public int containedTypeCount() {
        return 2;
    }

    @Override
    public JavaType containedType(int var1) {
        if (var1 == 0) {
            return this._keyType;
        } else {
            return var1 == 1 ? this._valueType : null;
        }
    }

    @Override
    public String containedTypeName(int var1) {
        if (var1 == 0) {
            return "K";
        } else {
            return var1 == 1 ? "V" : null;
        }
    }

    @Override
    public StringBuilder getErasedSignature(StringBuilder var1) {
        return _classSignature(this._class, var1, true);
    }

    @Override
    public StringBuilder getGenericSignature(StringBuilder var1) {
        _classSignature(this._class, var1, false);
        var1.append('<');
        this._keyType.getGenericSignature(var1);
        this._valueType.getGenericSignature(var1);
        var1.append(">;");
        return var1;
    }

    public MapLikeType withKeyTypeHandler(Object var1) {
        return new MapLikeType(this._class, this._keyType.withTypeHandler(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    public MapLikeType withKeyValueHandler(Object var1) {
        return new MapLikeType(this._class, this._keyType.withValueHandler(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    public boolean isTrueMapType() {
        return Map.class.isAssignableFrom(this._class);
    }

    @Override
    public String toString() {
        return "[map-like type; class " + this._class.getName() + ", " + this._keyType + " -> " + this._valueType + "]";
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

        MapLikeType var2 = (MapLikeType)var1;
        return this._class == var2._class && this._keyType.equals(var2._keyType) && this._valueType.equals(var2._valueType);
    }
}


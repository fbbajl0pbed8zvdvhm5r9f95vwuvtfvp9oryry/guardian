package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MapType extends MapLikeType {
    private MapType(Class<?> var1, JavaType var2, JavaType var3, Object var4, Object var5) {
        super(var1, var2, var3, var4, var5);
    }

    public static MapType construct(Class<?> var0, JavaType var1, JavaType var2) {
        return new MapType(var0, var1, var2, null, null);
    }

    @Override
    protected JavaType _narrow(Class<?> var1) {
        return new MapType(var1, this._keyType, this._valueType, this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType narrowContentsBy(Class<?> var1) {
        return var1 == this._valueType.getRawClass()
            ? this
            : new MapType(this._class, this._keyType, this._valueType.narrowBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType widenContentsBy(Class<?> var1) {
        return var1 == this._valueType.getRawClass()
            ? this
            : new MapType(this._class, this._keyType, this._valueType.widenBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType narrowKey(Class<?> var1) {
        return var1 == this._keyType.getRawClass()
            ? this
            : new MapType(this._class, this._keyType.narrowBy(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType widenKey(Class<?> var1) {
        return var1 == this._keyType.getRawClass()
            ? this
            : new MapType(this._class, this._keyType.widenBy(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    public MapType withTypeHandler(Object var1) {
        return new MapType(this._class, this._keyType, this._valueType, this._valueHandler, var1);
    }

    public MapType withContentTypeHandler(Object var1) {
        return new MapType(this._class, this._keyType, this._valueType.withTypeHandler(var1), this._valueHandler, this._typeHandler);
    }

    public MapType withValueHandler(Object var1) {
        return new MapType(this._class, this._keyType, this._valueType, var1, this._typeHandler);
    }

    public MapType withContentValueHandler(Object var1) {
        return new MapType(this._class, this._keyType, this._valueType.withValueHandler(var1), this._valueHandler, this._typeHandler);
    }

    public MapType withKeyTypeHandler(Object var1) {
        return new MapType(this._class, this._keyType.withTypeHandler(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    public MapType withKeyValueHandler(Object var1) {
        return new MapType(this._class, this._keyType.withValueHandler(var1), this._valueType, this._valueHandler, this._typeHandler);
    }

    @Override
    public String toString() {
        return "[map type; class " + this._class.getName() + ", " + this._keyType + " -> " + this._valueType + "]";
    }
}


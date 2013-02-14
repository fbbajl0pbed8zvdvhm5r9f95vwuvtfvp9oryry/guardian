package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CollectionType extends CollectionLikeType {
    private CollectionType(Class<?> var1, JavaType var2, Object var3, Object var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    protected JavaType _narrow(Class<?> var1) {
        return new CollectionType(var1, this._elementType, null, null);
    }

    @Override
    public JavaType narrowContentsBy(Class<?> var1) {
        return var1 == this._elementType.getRawClass()
            ? this
            : new CollectionType(this._class, this._elementType.narrowBy(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType widenContentsBy(Class<?> var1) {
        return var1 == this._elementType.getRawClass()
            ? this
            : new CollectionType(this._class, this._elementType.widenBy(var1), this._valueHandler, this._typeHandler);
    }

    public static CollectionType construct(Class<?> var0, JavaType var1) {
        return new CollectionType(var0, var1, null, null);
    }

    public CollectionType withTypeHandler(Object var1) {
        return new CollectionType(this._class, this._elementType, this._valueHandler, var1);
    }

    public CollectionType withContentTypeHandler(Object var1) {
        return new CollectionType(this._class, this._elementType.withTypeHandler(var1), this._valueHandler, this._typeHandler);
    }

    public CollectionType withValueHandler(Object var1) {
        return new CollectionType(this._class, this._elementType, var1, this._typeHandler);
    }

    public CollectionType withContentValueHandler(Object var1) {
        return new CollectionType(this._class, this._elementType.withValueHandler(var1), this._valueHandler, this._typeHandler);
    }

    @Override
    public String toString() {
        return "[collection type; class " + this._class.getName() + ", contains " + this._elementType + "]";
    }
}


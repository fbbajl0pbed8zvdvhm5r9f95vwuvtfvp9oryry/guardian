package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.databind.JavaType;
import java.util.Collection;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SimpleType extends TypeBase {
    protected final JavaType[] _typeParameters;
    protected final String[] _typeNames;

    protected SimpleType(Class<?> var1) {
        this(var1, null, null, null, null);
    }

    protected SimpleType(Class<?> var1, String[] var2, JavaType[] var3, Object var4, Object var5) {
        super(var1, 0, var4, var5);
        if (var2 != null && var2.length != 0) {
            this._typeNames = var2;
            this._typeParameters = var3;
        } else {
            this._typeNames = null;
            this._typeParameters = null;
        }
    }

    public static SimpleType constructUnsafe(Class<?> var0) {
        return new SimpleType(var0, null, null, null, null);
    }

    @Override
    protected JavaType _narrow(Class<?> var1) {
        return new SimpleType(var1, this._typeNames, this._typeParameters, this._valueHandler, this._typeHandler);
    }

    @Override
    public JavaType narrowContentsBy(Class<?> var1) {
        throw new IllegalArgumentException("Internal error: SimpleType.narrowContentsBy() should never be called");
    }

    @Override
    public JavaType widenContentsBy(Class<?> var1) {
        throw new IllegalArgumentException("Internal error: SimpleType.widenContentsBy() should never be called");
    }

    public static SimpleType construct(Class<?> var0) {
        if (Map.class.isAssignableFrom(var0)) {
            throw new IllegalArgumentException("Can not construct SimpleType for a Map (class: " + var0.getName() + ")");
        } else if (Collection.class.isAssignableFrom(var0)) {
            throw new IllegalArgumentException("Can not construct SimpleType for a Collection (class: " + var0.getName() + ")");
        } else if (var0.isArray()) {
            throw new IllegalArgumentException("Can not construct SimpleType for an array (class: " + var0.getName() + ")");
        } else {
            return new SimpleType(var0);
        }
    }

    public SimpleType withTypeHandler(Object var1) {
        return new SimpleType(this._class, this._typeNames, this._typeParameters, this._valueHandler, var1);
    }

    @Override
    public JavaType withContentTypeHandler(Object var1) {
        throw new IllegalArgumentException("Simple types have no content types; can not call withContenTypeHandler()");
    }

    public SimpleType withValueHandler(Object var1) {
        return var1 == this._valueHandler ? this : new SimpleType(this._class, this._typeNames, this._typeParameters, var1, this._typeHandler);
    }

    public SimpleType withContentValueHandler(Object var1) {
        throw new IllegalArgumentException("Simple types have no content types; can not call withContenValueHandler()");
    }

    @Override
    protected String buildCanonicalName() {
        StringBuilder var1 = new StringBuilder();
        var1.append(this._class.getName());
        if (this._typeParameters != null && this._typeParameters.length > 0) {
            var1.append('<');
            boolean var2 = true;

            for (JavaType var6 : this._typeParameters) {
                if (var2) {
                    var2 = false;
                } else {
                    var1.append(',');
                }

                var1.append(var6.toCanonical());
            }

            var1.append('>');
        }

        return var1.toString();
    }

    @Override
    public boolean isContainerType() {
        return false;
    }

    @Override
    public int containedTypeCount() {
        return this._typeParameters == null ? 0 : this._typeParameters.length;
    }

    @Override
    public JavaType containedType(int var1) {
        return var1 >= 0 && this._typeParameters != null && var1 < this._typeParameters.length ? this._typeParameters[var1] : null;
    }

    @Override
    public String containedTypeName(int var1) {
        return var1 >= 0 && this._typeNames != null && var1 < this._typeNames.length ? this._typeNames[var1] : null;
    }

    @Override
    public StringBuilder getErasedSignature(StringBuilder var1) {
        return _classSignature(this._class, var1, true);
    }

    @Override
    public StringBuilder getGenericSignature(StringBuilder var1) {
        _classSignature(this._class, var1, false);
        if (this._typeParameters != null) {
            var1.append('<');

            for (JavaType var5 : this._typeParameters) {
                var1 = var5.getGenericSignature(var1);
            }

            var1.append('>');
        }

        var1.append(';');
        return var1;
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder(40);
        var1.append("[simple type, class ").append(this.buildCanonicalName()).append(']');
        return var1.toString();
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

        SimpleType var2 = (SimpleType)var1;
        if (var2._class != this._class) {
            return false;
        }

        JavaType[] var3 = this._typeParameters;
        JavaType[] var4 = var2._typeParameters;
        if (var3 != null) {
            if (var4 == null) {
                return false;
            }

            if (var3.length != var4.length) {
                return false;
            }

            int var5 = 0;

            for (int var6 = var3.length; var5 < var6; var5++) {
                if (!var3[var5].equals(var4[var5])) {
                    return false;
                }
            }

            return true;
        } else {
            return var4 == null || var4.length == 0;
        }
    }
}


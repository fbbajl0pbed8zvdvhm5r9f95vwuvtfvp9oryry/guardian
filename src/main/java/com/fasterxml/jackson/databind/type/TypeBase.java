package com.fasterxml.jackson.databind.type;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializable;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class TypeBase extends JavaType implements JsonSerializable {
    volatile String _canonicalName;

    protected TypeBase(Class<?> var1, int var2, Object var3, Object var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public String toCanonical() {
        String var1 = this._canonicalName;
        if (var1 == null) {
            var1 = this.buildCanonicalName();
        }

        return var1;
    }

    protected abstract String buildCanonicalName();

    @Override
    public abstract StringBuilder getGenericSignature(StringBuilder stringBuilder);

    @Override
    public abstract StringBuilder getErasedSignature(StringBuilder stringBuilder);

    @Override
    public <T> T getValueHandler() {
        return (T)this._valueHandler;
    }

    @Override
    public <T> T getTypeHandler() {
        return (T)this._typeHandler;
    }

    @Override
    public void serializeWithType(JsonGenerator var1, SerializerProvider var2, TypeSerializer var3) {
        var3.writeTypePrefixForScalar(this, var1);
        this.serialize(var1, var2);
        var3.writeTypeSuffixForScalar(this, var1);
    }

    @Override
    public void serialize(JsonGenerator var1, SerializerProvider var2) {
        var1.writeString(this.toCanonical());
    }

    protected static StringBuilder _classSignature(Class<?> var0, StringBuilder var1, boolean var2) {
        if (var0.isPrimitive()) {
            if (var0 == boolean.class) {
                var1.append('Z');
            } else if (var0 == byte.class) {
                var1.append('B');
            } else if (var0 == short.class) {
                var1.append('S');
            } else if (var0 == char.class) {
                var1.append('C');
            } else if (var0 == int.class) {
                var1.append('I');
            } else if (var0 == long.class) {
                var1.append('J');
            } else if (var0 == float.class) {
                var1.append('F');
            } else if (var0 == double.class) {
                var1.append('D');
            } else {
                if (var0 != void.class) {
                    throw new IllegalStateException("Unrecognized primitive type: " + var0.getName());
                }

                var1.append('V');
            }
        } else {
            var1.append('L');
            String var3 = var0.getName();
            int var4 = 0;

            for (int var5 = var3.length(); var4 < var5; var4++) {
                char var6 = var3.charAt(var4);
                if (var6 == '.') {
                    var6 = '/';
                }

                var1.append(var6);
            }

            if (var2) {
                var1.append(';');
            }
        }

        return var1;
    }
}


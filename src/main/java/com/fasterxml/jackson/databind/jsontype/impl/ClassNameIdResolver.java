package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.util.EnumMap;
import java.util.EnumSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ClassNameIdResolver extends TypeIdResolverBase {
    public ClassNameIdResolver(JavaType var1, TypeFactory var2) {
        super(var1, var2);
    }

    @Override
    public JsonTypeInfo$Id getMechanism() {
        return JsonTypeInfo$Id.CLASS;
    }

    public void registerSubtype(Class<?> var1, String var2) {
    }

    @Override
    public String idFromValue(Object var1) {
        return this._idFrom(var1, var1.getClass());
    }

    @Override
    public String idFromValueAndType(Object var1, Class<?> var2) {
        return this._idFrom(var1, var2);
    }

    @Override
    public JavaType typeFromId(String var1) {
        if (var1.indexOf(60) > 0) {
            return this._typeFactory.constructFromCanonical(var1);
        }

        try {
            Class var2 = ClassUtil.findClass(var1);
            return this._typeFactory.constructSpecializedType(this._baseType, var2);
        } catch (ClassNotFoundException var3) {
            throw new IllegalArgumentException("Invalid type id '" + var1 + "' (for id type 'Id.class'): no such class found");
        } catch (Exception var4) {
            throw new IllegalArgumentException("Invalid type id '" + var1 + "' (for id type 'Id.class'): " + var4.getMessage(), var4);
        }
    }

    protected final String _idFrom(Object var1, Class<?> var2) {
        if (Enum.class.isAssignableFrom(var2) && !var2.isEnum()) {
            var2 = var2.getSuperclass();
        }

        String var3 = var2.getName();
        if (var3.startsWith("java.util")) {
            if (var1 instanceof EnumSet) {
                Class var4 = ClassUtil.findEnumType((EnumSet<?>)var1);
                var3 = TypeFactory.defaultInstance().constructCollectionType(EnumSet.class, var4).toCanonical();
            } else if (var1 instanceof EnumMap) {
                Class var7 = ClassUtil.findEnumType((EnumMap<?, ?>)var1);
                Class<Object> var5 = Object.class;
                var3 = TypeFactory.defaultInstance().constructMapType(EnumMap.class, var7, var5).toCanonical();
            } else {
                String var8 = var3.substring(9);
                if ((var8.startsWith(".Arrays$") || var8.startsWith(".Collections$")) && var3.indexOf("List") >= 0) {
                    var3 = "java.util.ArrayList";
                }
            }
        } else if (var3.indexOf(36) >= 0) {
            Class var9 = ClassUtil.getOuterClass(var2);
            if (var9 != null) {
                Class var10 = this._baseType.getRawClass();
                if (ClassUtil.getOuterClass(var10) == null) {
                    var2 = this._baseType.getRawClass();
                    var3 = var2.getName();
                }
            }
        }

        return var3;
    }
}


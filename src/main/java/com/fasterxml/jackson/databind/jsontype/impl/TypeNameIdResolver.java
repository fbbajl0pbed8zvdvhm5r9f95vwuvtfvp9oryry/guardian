package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import java.util.Collection;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class TypeNameIdResolver extends TypeIdResolverBase {
    protected final MapperConfig<?> _config;
    protected final HashMap<String, String> _typeToId;
    protected final HashMap<String, JavaType> _idToType;

    protected TypeNameIdResolver(MapperConfig<?> var1, JavaType var2, HashMap<String, String> var3, HashMap<String, JavaType> var4) {
        super(var2, var1.getTypeFactory());
        this._config = var1;
        this._typeToId = var3;
        this._idToType = var4;
    }

    public static TypeNameIdResolver construct(MapperConfig<?> var0, JavaType var1, Collection<NamedType> var2, boolean var3, boolean var4) {
        if (var3 == var4) {
            throw new IllegalArgumentException();
        }

        HashMap var5 = null;
        HashMap var6 = null;
        if (var3) {
            var5 = new HashMap();
        }

        if (var4) {
            var6 = new HashMap();
        }

        if (var2 != null) {
            for (NamedType var8 : var2) {
                Class var9 = var8.getType();
                String var10 = var8.hasName() ? var8.getName() : _defaultTypeId(var9);
                if (var3) {
                    var5.put(var9.getName(), var10);
                }

                if (var4) {
                    JavaType var11 = (JavaType)var6.get(var10);
                    if (var11 == null || !var9.isAssignableFrom(var11.getRawClass())) {
                        var6.put(var10, var0.constructType(var9));
                    }
                }
            }
        }

        return new TypeNameIdResolver(var0, var1, var5, var6);
    }

    @Override
    public JsonTypeInfo$Id getMechanism() {
        return JsonTypeInfo$Id.NAME;
    }

    @Override
    public String idFromValue(Object var1) {
        Class var2 = var1.getClass();
        String var3 = var2.getName();
        synchronized (this._typeToId) {
            String var4 = this._typeToId.get(var3);
            if (var4 == null) {
                if (this._config.isAnnotationProcessingEnabled()) {
                    BeanDescription var6 = this._config.introspectClassAnnotations(var2);
                    var4 = this._config.getAnnotationIntrospector().findTypeName(var6.getClassInfo());
                }

                if (var4 == null) {
                    var4 = _defaultTypeId(var2);
                }

                this._typeToId.put(var3, var4);
            }

            return var4;
        }
    }

    @Override
    public String idFromValueAndType(Object var1, Class<?> var2) {
        return this.idFromValue(var1);
    }

    @Override
    public JavaType typeFromId(String var1) {
        return this._idToType.get(var1);
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append('[').append(this.getClass().getName());
        var1.append("; id-to-type=").append(this._idToType);
        var1.append(']');
        return var1.toString();
    }

    protected static String _defaultTypeId(Class<?> var0) {
        String var1 = var0.getName();
        int var2 = var1.lastIndexOf(46);
        return var2 < 0 ? var1 : var1.substring(var2 + 1);
    }
}


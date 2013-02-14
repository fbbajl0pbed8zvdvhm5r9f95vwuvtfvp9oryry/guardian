package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.type.ClassKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class RootNameLookup {
    protected LRUMap<ClassKey, SerializedString> _rootNames;

    public SerializedString findRootName(JavaType var1, MapperConfig<?> var2) {
        return this.findRootName(var1.getRawClass(), var2);
    }

    public synchronized SerializedString findRootName(Class<?> var1, MapperConfig<?> var2) {
        ClassKey var3 = new ClassKey(var1);
        if (this._rootNames == null) {
            this._rootNames = new LRUMap<>(20, 200);
        } else {
            SerializedString var4 = this._rootNames.get(var3);
            if (var4 != null) {
                return var4;
            }
        }

        BeanDescription var9 = var2.introspectClassAnnotations(var1);
        AnnotationIntrospector var5 = var2.getAnnotationIntrospector();
        AnnotatedClass var6 = var9.getClassInfo();
        String var7 = var5.findRootName(var6);
        if (var7 == null) {
            var7 = var1.getSimpleName();
        }

        SerializedString var8 = new SerializedString(var7);
        this._rootNames.put(var3, var8);
        return var8;
    }
}


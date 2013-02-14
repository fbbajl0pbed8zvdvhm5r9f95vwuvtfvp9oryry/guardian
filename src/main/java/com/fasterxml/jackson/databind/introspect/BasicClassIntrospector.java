package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder$Value;
import com.fasterxml.jackson.databind.cfg.MapperConfig;
import com.fasterxml.jackson.databind.type.SimpleType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BasicClassIntrospector extends ClassIntrospector {
    protected static final BasicBeanDescription STRING_DESC;
    protected static final BasicBeanDescription BOOLEAN_DESC;
    protected static final BasicBeanDescription INT_DESC;
    protected static final BasicBeanDescription LONG_DESC;
    public static final BasicClassIntrospector instance = new BasicClassIntrospector();

    public BasicBeanDescription forSerialization(SerializationConfig var1, JavaType var2, ClassIntrospector$MixInResolver var3) {
        BasicBeanDescription var4 = this._findCachedDesc(var2);
        if (var4 == null) {
            var4 = BasicBeanDescription.forSerialization(this.collectProperties(var1, var2, var3, true, "set"));
        }

        return var4;
    }

    public BasicBeanDescription forDeserialization(DeserializationConfig var1, JavaType var2, ClassIntrospector$MixInResolver var3) {
        BasicBeanDescription var4 = this._findCachedDesc(var2);
        if (var4 == null) {
            var4 = BasicBeanDescription.forDeserialization(this.collectProperties(var1, var2, var3, false, "set"));
        }

        return var4;
    }

    public BasicBeanDescription forDeserializationWithBuilder(DeserializationConfig var1, JavaType var2, ClassIntrospector$MixInResolver var3) {
        return BasicBeanDescription.forDeserialization(this.collectPropertiesWithBuilder(var1, var2, var3, false));
    }

    public BasicBeanDescription forCreation(DeserializationConfig var1, JavaType var2, ClassIntrospector$MixInResolver var3) {
        BasicBeanDescription var4 = this._findCachedDesc(var2);
        if (var4 == null) {
            var4 = BasicBeanDescription.forDeserialization(this.collectProperties(var1, var2, var3, false, "set"));
        }

        return var4;
    }

    public BasicBeanDescription forClassAnnotations(MapperConfig<?> var1, JavaType var2, ClassIntrospector$MixInResolver var3) {
        boolean var4 = var1.isAnnotationProcessingEnabled();
        AnnotatedClass var5 = AnnotatedClass.construct(var2.getRawClass(), var4 ? var1.getAnnotationIntrospector() : null, var3);
        return BasicBeanDescription.forOtherUse(var1, var2, var5);
    }

    public BasicBeanDescription forDirectClassAnnotations(MapperConfig<?> var1, JavaType var2, ClassIntrospector$MixInResolver var3) {
        boolean var4 = var1.isAnnotationProcessingEnabled();
        AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
        AnnotatedClass var6 = AnnotatedClass.constructWithoutSuperTypes(var2.getRawClass(), var4 ? var5 : null, var3);
        return BasicBeanDescription.forOtherUse(var1, var2, var6);
    }

    protected POJOPropertiesCollector collectProperties(MapperConfig<?> var1, JavaType var2, ClassIntrospector$MixInResolver var3, boolean var4, String var5) {
        boolean var6 = var1.isAnnotationProcessingEnabled();
        AnnotatedClass var7 = AnnotatedClass.construct(var2.getRawClass(), var6 ? var1.getAnnotationIntrospector() : null, var3);
        return this.constructPropertyCollector(var1, var7, var2, var4, var5).collect();
    }

    protected POJOPropertiesCollector collectPropertiesWithBuilder(MapperConfig<?> var1, JavaType var2, ClassIntrospector$MixInResolver var3, boolean var4) {
        boolean var5 = var1.isAnnotationProcessingEnabled();
        AnnotationIntrospector var6 = var5 ? var1.getAnnotationIntrospector() : null;
        AnnotatedClass var7 = AnnotatedClass.construct(var2.getRawClass(), var6, var3);
        JsonPOJOBuilder$Value var8 = var6 == null ? null : var6.findPOJOBuilderConfig(var7);
        String var9 = var8 == null ? "with" : var8.withPrefix;
        return this.constructPropertyCollector(var1, var7, var2, var4, var9).collect();
    }

    protected POJOPropertiesCollector constructPropertyCollector(MapperConfig<?> var1, AnnotatedClass var2, JavaType var3, boolean var4, String var5) {
        return new POJOPropertiesCollector(var1, var4, var3, var2, var5);
    }

    protected BasicBeanDescription _findCachedDesc(JavaType var1) {
        Class var2 = var1.getRawClass();
        if (var2 == String.class) {
            return STRING_DESC;
        } else if (var2 == boolean.class) {
            return BOOLEAN_DESC;
        } else if (var2 == int.class) {
            return INT_DESC;
        } else {
            return var2 == long.class ? LONG_DESC : null;
        }
    }

    static {
        AnnotatedClass var0 = AnnotatedClass.constructWithoutSuperTypes(String.class, null, null);
        STRING_DESC = BasicBeanDescription.forOtherUse(null, SimpleType.constructUnsafe(String.class), var0);
        var0 = AnnotatedClass.constructWithoutSuperTypes(boolean.class, null, null);
        BOOLEAN_DESC = BasicBeanDescription.forOtherUse(null, SimpleType.constructUnsafe(boolean.class), var0);
        var0 = AnnotatedClass.constructWithoutSuperTypes(int.class, null, null);
        INT_DESC = BasicBeanDescription.forOtherUse(null, SimpleType.constructUnsafe(int.class), var0);
        var0 = AnnotatedClass.constructWithoutSuperTypes(long.class, null, null);
        LONG_DESC = BasicBeanDescription.forOtherUse(null, SimpleType.constructUnsafe(long.class), var0);
    }
}


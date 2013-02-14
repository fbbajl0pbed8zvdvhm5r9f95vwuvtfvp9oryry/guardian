package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.EnumResolver;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdKeyDeserializers {
    protected final HashMap<JavaType, KeyDeserializer> _keyDeserializers = new HashMap<>();

    protected StdKeyDeserializers() {
        this.add(new StdKeyDeserializer$BoolKD());
        this.add(new StdKeyDeserializer$ByteKD());
        this.add(new StdKeyDeserializer$CharKD());
        this.add(new StdKeyDeserializer$ShortKD());
        this.add(new StdKeyDeserializer$IntKD());
        this.add(new StdKeyDeserializer$LongKD());
        this.add(new StdKeyDeserializer$FloatKD());
        this.add(new StdKeyDeserializer$DoubleKD());
        this.add(new StdKeyDeserializer$DateKD());
        this.add(new StdKeyDeserializer$CalendarKD());
        this.add(new StdKeyDeserializer$UuidKD());
        this.add(new StdKeyDeserializer$LocaleKD());
    }

    private void add(StdKeyDeserializer var1) {
        Class var2 = var1.getKeyClass();
        this._keyDeserializers.put(TypeFactory.defaultInstance().constructType(var2), var1);
    }

    public static HashMap<JavaType, KeyDeserializer> constructAll() {
        return (new StdKeyDeserializers())._keyDeserializers;
    }

    public static KeyDeserializer constructStringKeyDeserializer(DeserializationConfig var0, JavaType var1) {
        return StdKeyDeserializer$StringKD.forType(var1.getRawClass());
    }

    public static KeyDeserializer constructEnumKeyDeserializer(EnumResolver<?> var0) {
        return new StdKeyDeserializer$EnumKD(var0, null);
    }

    public static KeyDeserializer constructEnumKeyDeserializer(EnumResolver<?> var0, AnnotatedMethod var1) {
        return new StdKeyDeserializer$EnumKD(var0, var1);
    }

    public static KeyDeserializer constructDelegatingKeyDeserializer(DeserializationConfig var0, JavaType var1, JsonDeserializer<?> var2) {
        return new StdKeyDeserializer$DelegatingKD(var1.getRawClass(), var2);
    }

    public static KeyDeserializer findStringBasedKeyDeserializer(DeserializationConfig var0, JavaType var1) {
        BeanDescription var2 = var0.introspect(var1);
        Constructor var3 = var2.findSingleArgConstructor(String.class);
        if (var3 != null) {
            if (var0.canOverrideAccessModifiers()) {
                ClassUtil.checkAndFixAccess(var3);
            }

            return new StdKeyDeserializer$StringCtorKeyDeserializer(var3);
        } else {
            Method var4 = var2.findFactoryMethod(String.class);
            if (var4 != null) {
                if (var0.canOverrideAccessModifiers()) {
                    ClassUtil.checkAndFixAccess(var4);
                }

                return new StdKeyDeserializer$StringFactoryKeyDeserializer(var4);
            } else {
                return null;
            }
        }
    }
}


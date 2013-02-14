package com.fasterxml.jackson.databind.module;

import com.fasterxml.jackson.databind.AbstractTypeResolver;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.type.ClassKey;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleAbstractTypeResolver extends AbstractTypeResolver {
    protected final HashMap<ClassKey, Class<?>> _mappings = new HashMap<>();

    public <T> SimpleAbstractTypeResolver addMapping(Class<T> var1, Class<? extends T> var2) {
        if (var1 == var2) {
            throw new IllegalArgumentException("Can not add mapping from class to itself");
        }

        if (!var1.isAssignableFrom(var2)) {
            throw new IllegalArgumentException(
                "Can not add mapping from class " + var1.getName() + " to " + var2.getName() + ", as latter is not a subtype of former"
            );
        }

        if (!Modifier.isAbstract(var1.getModifiers())) {
            throw new IllegalArgumentException("Can not add mapping from class " + var1.getName() + " since it is not abstract");
        }

        this._mappings.put(new ClassKey(var1), var2);
        return this;
    }

    @Override
    public JavaType findTypeMapping(DeserializationConfig var1, JavaType var2) {
        Class var3 = var2.getRawClass();
        Class var4 = this._mappings.get(new ClassKey(var3));
        return var4 == null ? null : var2.narrowBy(var4);
    }

    @Override
    public JavaType resolveAbstractType(DeserializationConfig var1, JavaType var2) {
        return null;
    }
}


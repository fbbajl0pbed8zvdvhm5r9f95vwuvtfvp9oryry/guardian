package javax.ws.rs.core;

import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class GenericEntity<T> {
    final Class<?> rawType;
    final Type type;
    final T entity;

    protected GenericEntity(T var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("The entity must not be null");
        }

        this.entity = (T)var1;
        this.type = getSuperclassTypeParameter(this.getClass());
        this.rawType = var1.getClass();
    }

    public GenericEntity(T var1, Type var2) {
        if (var1 != null && var2 != null) {
            this.entity = (T)var1;
            this.rawType = var1.getClass();
            this.checkTypeCompatibility(this.rawType, var2);
            this.type = var2;
        } else {
            throw new IllegalArgumentException("Arguments must not be null");
        }
    }

    private void checkTypeCompatibility(Class<?> var1, Type var2) {
        if (var2 instanceof Class) {
            Class var3 = (Class)var2;
            if (var3.isAssignableFrom(var1)) {
                return;
            }
        } else {
            if (var2 instanceof ParameterizedType) {
                ParameterizedType var6 = (ParameterizedType)var2;
                Type var7 = var6.getRawType();
                this.checkTypeCompatibility(var1, var7);
                return;
            }

            if (var1.isArray() && var2 instanceof GenericArrayType) {
                GenericArrayType var5 = (GenericArrayType)var2;
                Type var4 = var5.getGenericComponentType();
                this.checkTypeCompatibility(var1.getComponentType(), var4);
                return;
            }
        }

        throw new IllegalArgumentException("The type is incompatible with the class of the entity");
    }

    private static Type getSuperclassTypeParameter(Class<?> var0) {
        Type var1 = var0.getGenericSuperclass();
        if (!(var1 instanceof ParameterizedType)) {
            throw new RuntimeException("Missing type parameter.");
        }

        ParameterizedType var2 = (ParameterizedType)var1;
        return var2.getActualTypeArguments()[0];
    }

    public final Class<?> getRawType() {
        return this.rawType;
    }

    public final Type getType() {
        return this.type;
    }

    public final T getEntity() {
        return this.entity;
    }
}


package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Member;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ClassUtil {
    public static List<Class<?>> findSuperTypes(Class<?> var0, Class<?> var1) {
        return findSuperTypes(var0, var1, new ArrayList<>(8));
    }

    public static List<Class<?>> findSuperTypes(Class<?> var0, Class<?> var1, List<Class<?>> var2) {
        _addSuperTypes(var0, var1, var2, false);
        return var2;
    }

    private static void _addSuperTypes(Class<?> var0, Class<?> var1, Collection<Class<?>> var2, boolean var3) {
        if (var0 != var1 && var0 != null && var0 != Object.class) {
            if (var3) {
                if (var2.contains(var0)) {
                    return;
                }

                var2.add(var0);
            }

            for (Class var7 : var0.getInterfaces()) {
                _addSuperTypes(var7, var1, var2, true);
            }

            _addSuperTypes(var0.getSuperclass(), var1, var2, true);
        }
    }

    public static String canBeABeanType(Class<?> var0) {
        if (var0.isAnnotation()) {
            return "annotation";
        } else if (var0.isArray()) {
            return "array";
        } else if (var0.isEnum()) {
            return "enum";
        } else {
            return var0.isPrimitive() ? "primitive" : null;
        }
    }

    public static String isLocalType(Class<?> var0, boolean var1) {
        try {
            if (var0.getEnclosingMethod() != null) {
                return "local/anonymous";
            }

            if (!var1 && var0.getEnclosingClass() != null && !Modifier.isStatic(var0.getModifiers())) {
                return "non-static member class";
            }
        } catch (SecurityException var3) {
        } catch (NullPointerException var4) {
        }

        return null;
    }

    public static Class<?> getOuterClass(Class<?> var0) {
        try {
            if (var0.getEnclosingMethod() != null) {
                return null;
            }

            if (!Modifier.isStatic(var0.getModifiers())) {
                return var0.getEnclosingClass();
            }
        } catch (SecurityException var2) {
        } catch (NullPointerException var3) {
        }

        return null;
    }

    public static boolean isProxyType(Class<?> var0) {
        if (Proxy.isProxyClass(var0)) {
            return true;
        }

        String var1 = var0.getName();
        return var1.startsWith("net.sf.cglib.proxy.") || var1.startsWith("org.hibernate.proxy.");
    }

    public static boolean isConcrete(Class<?> var0) {
        int var1 = var0.getModifiers();
        return (var1 & 1536) == 0;
    }

    public static boolean isConcrete(Member var0) {
        int var1 = var0.getModifiers();
        return (var1 & 1536) == 0;
    }

    public static boolean isCollectionMapOrArray(Class<?> var0) {
        if (var0.isArray()) {
            return true;
        } else {
            return Collection.class.isAssignableFrom(var0) ? true : Map.class.isAssignableFrom(var0);
        }
    }

    public static String getClassDescription(Object var0) {
        if (var0 == null) {
            return "unknown";
        }

        Class var1 = var0 instanceof Class ? (Class)var0 : var0.getClass();
        return var1.getName();
    }

    public static Class<?> findClass(String var0) {
        if (var0.indexOf(46) < 0) {
            if ("int".equals(var0)) {
                return int.class;
            }

            if ("long".equals(var0)) {
                return long.class;
            }

            if ("float".equals(var0)) {
                return float.class;
            }

            if ("double".equals(var0)) {
                return double.class;
            }

            if ("boolean".equals(var0)) {
                return boolean.class;
            }

            if ("byte".equals(var0)) {
                return byte.class;
            }

            if ("char".equals(var0)) {
                return char.class;
            }

            if ("short".equals(var0)) {
                return short.class;
            }

            if ("void".equals(var0)) {
                return void.class;
            }
        }

        Throwable var1 = null;
        ClassLoader var2 = Thread.currentThread().getContextClassLoader();
        if (var2 != null) {
            try {
                return Class.forName(var0, true, var2);
            } catch (Exception var5) {
                var1 = getRootCause(var5);
            }
        }

        try {
            return Class.forName(var0);
        } catch (Exception var4) {
            if (var1 == null) {
                var1 = getRootCause(var4);
            }

            if (var1 instanceof RuntimeException) {
                throw (RuntimeException)var1;
            } else {
                throw new ClassNotFoundException(var1.getMessage(), var1);
            }
        }
    }

    public static boolean hasGetterSignature(Method var0) {
        if (Modifier.isStatic(var0.getModifiers())) {
            return false;
        }

        Class[] var1 = var0.getParameterTypes();
        return var1 != null && var1.length != 0 ? false : void.class != var0.getReturnType();
    }

    public static Throwable getRootCause(Throwable var0) {
        while (var0.getCause() != null) {
            var0 = var0.getCause();
        }

        return var0;
    }

    public static void throwRootCause(Throwable var0) {
        var0 = getRootCause(var0);
        if (var0 instanceof Exception) {
            throw (Exception)var0;
        } else {
            throw (Error)var0;
        }
    }

    public static void throwAsIAE(Throwable var0) {
        throwAsIAE(var0, var0.getMessage());
    }

    public static void throwAsIAE(Throwable var0, String var1) {
        if (var0 instanceof RuntimeException) {
            throw (RuntimeException)var0;
        } else if (var0 instanceof Error) {
            throw (Error)var0;
        } else {
            throw new IllegalArgumentException(var1, var0);
        }
    }

    public static void unwrapAndThrowAsIAE(Throwable var0) {
        throwAsIAE(getRootCause(var0));
    }

    public static void unwrapAndThrowAsIAE(Throwable var0, String var1) {
        throwAsIAE(getRootCause(var0), var1);
    }

    public static <T> T createInstance(Class<T> var0, boolean var1) {
        Constructor var2 = findConstructor(var0, var1);
        if (var2 == null) {
            throw new IllegalArgumentException("Class " + var0.getName() + " has no default (no arg) constructor");
        }

        try {
            return (T)var2.newInstance();
        } catch (Exception var4) {
            unwrapAndThrowAsIAE(var4, "Failed to instantiate class " + var0.getName() + ", problem: " + var4.getMessage());
            return null;
        }
    }

    public static <T> Constructor<T> findConstructor(Class<T> var0, boolean var1) {
        try {
            Constructor var2 = var0.getDeclaredConstructor();
            if (var1) {
                checkAndFixAccess(var2);
            } else if (!Modifier.isPublic(var2.getModifiers())) {
                throw new IllegalArgumentException(
                    "Default constructor for "
                        + var0.getName()
                        + " is not accessible (non-public?): not allowed to try modify access via Reflection: can not instantiate type"
                );
            }

            return var2;
        } catch (NoSuchMethodException var3) {
        } catch (Exception var4) {
            unwrapAndThrowAsIAE(var4, "Failed to find default constructor of class " + var0.getName() + ", problem: " + var4.getMessage());
        }

        return null;
    }

    public static Object defaultValue(Class<?> var0) {
        if (var0 == int.class) {
            return 0;
        } else if (var0 == long.class) {
            return 0L;
        } else if (var0 == boolean.class) {
            return Boolean.FALSE;
        } else if (var0 == double.class) {
            return 0.0;
        } else if (var0 == float.class) {
            return 0.0F;
        } else if (var0 == byte.class) {
            return (byte)0;
        } else if (var0 == short.class) {
            return (short)0;
        } else if (var0 == char.class) {
            return '\u0000';
        } else {
            throw new IllegalArgumentException("Class " + var0.getName() + " is not a primitive type");
        }
    }

    public static Class<?> wrapperType(Class<?> var0) {
        if (var0 == int.class) {
            return Integer.class;
        } else if (var0 == long.class) {
            return Long.class;
        } else if (var0 == boolean.class) {
            return Boolean.class;
        } else if (var0 == double.class) {
            return Double.class;
        } else if (var0 == float.class) {
            return Float.class;
        } else if (var0 == byte.class) {
            return Byte.class;
        } else if (var0 == short.class) {
            return Short.class;
        } else if (var0 == char.class) {
            return Character.class;
        } else {
            throw new IllegalArgumentException("Class " + var0.getName() + " is not a primitive type");
        }
    }

    public static void checkAndFixAccess(Member var0) {
        AccessibleObject var1 = (AccessibleObject)var0;

        try {
            var1.setAccessible(true);
        } catch (SecurityException var4) {
            if (!var1.isAccessible()) {
                Class var3 = var0.getDeclaringClass();
                throw new IllegalArgumentException("Can not access " + var0 + " (from class " + var3.getName() + "; failed to set access: " + var4.getMessage());
            }
        }
    }

    public static Class<? extends Enum<?>> findEnumType(EnumSet<?> var0) {
        return !var0.isEmpty() ? findEnumType((Enum<?>)var0.iterator().next()) : ClassUtil$EnumTypeLocator.instance.enumTypeFor(var0);
    }

    public static Class<? extends Enum<?>> findEnumType(EnumMap<?, ?> var0) {
        return !var0.isEmpty() ? findEnumType((Enum<?>)var0.keySet().iterator().next()) : ClassUtil$EnumTypeLocator.instance.enumTypeFor(var0);
    }

    public static Class<? extends Enum<?>> findEnumType(Enum<?> var0) {
        Class var1 = var0.getClass();
        if (var1.getSuperclass() != Enum.class) {
            var1 = var1.getSuperclass();
        }

        return var1;
    }

    public static Class<? extends Enum<?>> findEnumType(Class<?> var0) {
        if (var0.getSuperclass() != Enum.class) {
            var0 = var0.getSuperclass();
        }

        return var0;
    }

    public static boolean isJacksonStdImpl(Object var0) {
        return var0 != null && isJacksonStdImpl(var0.getClass());
    }

    public static boolean isJacksonStdImpl(Class<?> var0) {
        return var0.getAnnotation(JacksonStdImpl.class) != null;
    }
}


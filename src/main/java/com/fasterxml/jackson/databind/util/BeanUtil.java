package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanUtil {
    public static String okNameForGetter(AnnotatedMethod var0) {
        String var1 = var0.getName();
        String var2 = okNameForIsGetter(var0, var1);
        if (var2 == null) {
            var2 = okNameForRegularGetter(var0, var1);
        }

        return var2;
    }

    public static String okNameForRegularGetter(AnnotatedMethod var0, String var1) {
        if (var1.startsWith("get")) {
            if ("getCallbacks".equals(var1)) {
                if (isCglibGetCallbacks(var0)) {
                    return null;
                }
            } else if ("getMetaClass".equals(var1) && isGroovyMetaClassGetter(var0)) {
                return null;
            }

            return manglePropertyName(var1.substring(3));
        } else {
            return null;
        }
    }

    public static String okNameForIsGetter(AnnotatedMethod var0, String var1) {
        if (var1.startsWith("is")) {
            Class var2 = var0.getRawType();
            return var2 != Boolean.class && var2 != boolean.class ? null : manglePropertyName(var1.substring(2));
        } else {
            return null;
        }
    }

    public static String okNameForSetter(AnnotatedMethod var0) {
        String var1 = okNameForMutator(var0, "set");
        if (var1 != null) {
            return "metaClass".equals(var1) && isGroovyMetaClassSetter(var0) ? null : var1;
        } else {
            return null;
        }
    }

    public static String okNameForMutator(AnnotatedMethod var0, String var1) {
        String var2 = var0.getName();
        return var2.startsWith(var1) ? manglePropertyName(var2.substring(var1.length())) : null;
    }

    protected static boolean isCglibGetCallbacks(AnnotatedMethod var0) {
        Class var1 = var0.getRawType();
        if (var1 != null && var1.isArray()) {
            Class var2 = var1.getComponentType();
            Package var3 = var2.getPackage();
            if (var3 != null) {
                String var4 = var3.getName();
                if (var4.startsWith("net.sf.cglib") || var4.startsWith("org.hibernate.repackage.cglib")) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    protected static boolean isGroovyMetaClassSetter(AnnotatedMethod var0) {
        Class var1 = var0.getRawParameterType(0);
        Package var2 = var1.getPackage();
        return var2 != null && var2.getName().startsWith("groovy.lang");
    }

    protected static boolean isGroovyMetaClassGetter(AnnotatedMethod var0) {
        Class var1 = var0.getRawType();
        if (var1 != null && !var1.isArray()) {
            Package var2 = var1.getPackage();
            return var2 != null && var2.getName().startsWith("groovy.lang");
        } else {
            return false;
        }
    }

    protected static String manglePropertyName(String var0) {
        int var1 = var0.length();
        if (var1 == 0) {
            return null;
        }

        StringBuilder var2 = null;

        for (int var3 = 0; var3 < var1; var3++) {
            char var4 = var0.charAt(var3);
            char var5 = Character.toLowerCase(var4);
            if (var4 == var5) {
                break;
            }

            if (var2 == null) {
                var2 = new StringBuilder(var0);
            }

            var2.setCharAt(var3, var5);
        }

        return var2 == null ? var0 : var2.toString();
    }
}


package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.deser.std.StdDeserializer;
import com.fasterxml.jackson.databind.util.Provider;
import java.util.Collection;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class OptionalHandlerFactory {
    private static final String PACKAGE_PREFIX_JAVAX_XML = "javax.xml.";
    private static final String SERIALIZERS_FOR_JAVAX_XML = "com.fasterxml.jackson.databind.ext.CoreXMLSerializers";
    private static final String DESERIALIZERS_FOR_JAVAX_XML = "com.fasterxml.jackson.databind.ext.CoreXMLDeserializers";
    private static final String CLASS_NAME_DOM_NODE = "org.w3c.dom.Node";
    private static final String CLASS_NAME_DOM_DOCUMENT = "org.w3c.dom.Node";
    private static final String SERIALIZER_FOR_DOM_NODE = "com.fasterxml.jackson.databind.ext.DOMSerializer";
    private static final String DESERIALIZER_FOR_DOM_DOCUMENT = "com.fasterxml.jackson.databind.ext.DOMDeserializer$DocumentDeserializer";
    private static final String DESERIALIZER_FOR_DOM_NODE = "com.fasterxml.jackson.databind.ext.DOMDeserializer$NodeDeserializer";
    public static final OptionalHandlerFactory instance = new OptionalHandlerFactory();

    protected OptionalHandlerFactory() {
    }

    public JsonSerializer<?> findSerializer(SerializationConfig var1, JavaType var2) {
        Class var3 = var2.getRawClass();
        String var4 = var3.getName();
        if (var4.startsWith("javax.xml.") || this.hasSupertypeStartingWith(var3, "javax.xml.")) {
            String var5 = "com.fasterxml.jackson.databind.ext.CoreXMLSerializers";
            Object var6 = this.instantiate(var5);
            if (var6 == null) {
                return null;
            }

            Provider var7 = (Provider)var6;
            Collection var8 = var7.provide();

            for (Entry var10 : var8) {
                if (var3 == var10.getKey()) {
                    return (JsonSerializer<?>)var10.getValue();
                }
            }

            for (Entry var12 : var8) {
                if (((Class)var12.getKey()).isAssignableFrom(var3)) {
                    return (JsonSerializer<?>)var12.getValue();
                }
            }

            return null;
        } else {
            return this.doesImplement(var3, "org.w3c.dom.Node") ? (JsonSerializer)this.instantiate("com.fasterxml.jackson.databind.ext.DOMSerializer") : null;
        }
    }

    public JsonDeserializer<?> findDeserializer(JavaType var1, DeserializationConfig var2) {
        Class var3 = var1.getRawClass();
        String var4 = var3.getName();
        if (var4.startsWith("javax.xml.") || this.hasSupertypeStartingWith(var3, "javax.xml.")) {
            String var5 = "com.fasterxml.jackson.databind.ext.CoreXMLDeserializers";
            Object var6 = this.instantiate(var5);
            if (var6 == null) {
                return null;
            }

            Provider var7 = (Provider)var6;
            Collection var8 = var7.provide();

            for (StdDeserializer var10 : var8) {
                if (var3 == var10.getValueClass()) {
                    return var10;
                }
            }

            for (StdDeserializer var12 : var8) {
                if (var12.getValueClass().isAssignableFrom(var3)) {
                    return var12;
                }
            }

            return null;
        } else if (this.doesImplement(var3, "org.w3c.dom.Node")) {
            return (JsonDeserializer<?>)this.instantiate("com.fasterxml.jackson.databind.ext.DOMDeserializer$DocumentDeserializer");
        } else {
            return this.doesImplement(var3, "org.w3c.dom.Node")
                ? (JsonDeserializer)this.instantiate("com.fasterxml.jackson.databind.ext.DOMDeserializer$NodeDeserializer")
                : null;
        }
    }

    private Object instantiate(String var1) {
        try {
            return Class.forName(var1).newInstance();
        } catch (LinkageError var3) {
        } catch (Exception var4) {
        }

        return null;
    }

    private boolean doesImplement(Class<?> var1, String var2) {
        for (Class var3 = var1; var3 != null; var3 = var3.getSuperclass()) {
            if (var3.getName().equals(var2)) {
                return true;
            }

            if (this.hasInterface(var3, var2)) {
                return true;
            }
        }

        return false;
    }

    private boolean hasInterface(Class<?> var1, String var2) {
        Class[] var3 = var1.getInterfaces();

        for (Class var7 : var3) {
            if (var7.getName().equals(var2)) {
                return true;
            }
        }

        for (Class var11 : var3) {
            if (this.hasInterface(var11, var2)) {
                return true;
            }
        }

        return false;
    }

    private boolean hasSupertypeStartingWith(Class<?> var1, String var2) {
        for (Class var3 = var1.getSuperclass(); var3 != null; var3 = var3.getSuperclass()) {
            if (var3.getName().startsWith(var2)) {
                return true;
            }
        }

        for (Class var4 = var1; var4 != null; var4 = var4.getSuperclass()) {
            if (this.hasInterfaceStartingWith(var4, var2)) {
                return true;
            }
        }

        return false;
    }

    private boolean hasInterfaceStartingWith(Class<?> var1, String var2) {
        Class[] var3 = var1.getInterfaces();

        for (Class var7 : var3) {
            if (var7.getName().startsWith(var2)) {
                return true;
            }
        }

        for (Class var11 : var3) {
            if (this.hasInterfaceStartingWith(var11, var2)) {
                return true;
            }
        }

        return false;
    }
}


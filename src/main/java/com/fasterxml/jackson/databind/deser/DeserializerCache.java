package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonDeserializer$None;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.type.ArrayType;
import com.fasterxml.jackson.databind.type.CollectionLikeType;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapLikeType;
import com.fasterxml.jackson.databind.type.MapType;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class DeserializerCache {
    protected final ConcurrentHashMap<JavaType, JsonDeserializer<Object>> _cachedDeserializers = new ConcurrentHashMap<>(64, 0.75F, 2);
    protected final HashMap<JavaType, JsonDeserializer<Object>> _incompleteDeserializers = new HashMap<>(8);

    public int cachedDeserializersCount() {
        return this._cachedDeserializers.size();
    }

    public void flushCachedDeserializers() {
        this._cachedDeserializers.clear();
    }

    public JsonDeserializer<Object> findValueDeserializer(DeserializationContext var1, DeserializerFactory var2, JavaType var3) {
        JsonDeserializer var4 = this._findCachedDeserializer(var3);
        if (var4 != null) {
            return var4;
        }

        var4 = this._createAndCacheValueDeserializer(var1, var2, var3);
        if (var4 == null) {
            var4 = this._handleUnknownValueDeserializer(var3);
        }

        return var4;
    }

    public KeyDeserializer findKeyDeserializer(DeserializationContext var1, DeserializerFactory var2, JavaType var3) {
        KeyDeserializer var4 = var2.createKeyDeserializer(var1, var3);
        if (var4 == null) {
            return this._handleUnknownKeyDeserializer(var3);
        }

        if (var4 instanceof ResolvableDeserializer) {
            ((ResolvableDeserializer)var4).resolve(var1);
        }

        return var4;
    }

    public boolean hasValueDeserializerFor(DeserializationContext var1, DeserializerFactory var2, JavaType var3) {
        JsonDeserializer var4 = this._findCachedDeserializer(var3);
        if (var4 == null) {
            try {
                var4 = this._createAndCacheValueDeserializer(var1, var2, var3);
            } catch (Exception var6) {
                return false;
            }
        }

        return var4 != null;
    }

    protected JsonDeserializer<Object> _findCachedDeserializer(JavaType var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Null JavaType passed");
        } else {
            return this._cachedDeserializers.get(var1);
        }
    }

    protected JsonDeserializer<Object> _createAndCacheValueDeserializer(DeserializationContext var1, DeserializerFactory var2, JavaType var3) {
        synchronized (this._incompleteDeserializers) {
            JsonDeserializer var5 = this._findCachedDeserializer(var3);
            if (var5 != null) {
                return var5;
            }

            int var6 = this._incompleteDeserializers.size();
            if (var6 > 0) {
                var5 = this._incompleteDeserializers.get(var3);
                if (var5 != null) {
                    return var5;
                }
            }

            JsonDeserializer var7;
            try {
                var7 = this._createAndCache2(var1, var2, var3);
            } finally {
                if (var6 == 0 && this._incompleteDeserializers.size() > 0) {
                    this._incompleteDeserializers.clear();
                }
            }

            return var7;
        }
    }

    protected JsonDeserializer<Object> _createAndCache2(DeserializationContext var1, DeserializerFactory var2, JavaType var3) {
        JsonDeserializer var4;
        try {
            var4 = this._createDeserializer(var1, var2, var3);
        } catch (IllegalArgumentException var7) {
            throw new JsonMappingException(var7.getMessage(), null, var7);
        }

        if (var4 == null) {
            return null;
        }

        boolean var5 = var4 instanceof ResolvableDeserializer;
        boolean var6 = var4.isCachable();
        if (var5) {
            this._incompleteDeserializers.put(var3, var4);
            ((ResolvableDeserializer)var4).resolve(var1);
            this._incompleteDeserializers.remove(var3);
        }

        if (var6) {
            this._cachedDeserializers.put(var3, var4);
        }

        return var4;
    }

    protected JsonDeserializer<Object> _createDeserializer(DeserializationContext var1, DeserializerFactory var2, JavaType var3) {
        DeserializationConfig var4 = var1.getConfig();
        if (var3.isAbstract() || var3.isMapLikeType() || var3.isCollectionLikeType()) {
            var3 = var2.mapAbstractType(var4, var3);
        }

        BeanDescription var5 = var4.introspect(var3);
        JsonDeserializer var6 = this.findDeserializerFromAnnotation(var1, var5.getClassInfo());
        if (var6 != null) {
            return var6;
        }

        JavaType var7 = this.modifyTypeByAnnotation(var1, var5.getClassInfo(), var3);
        if (var7 != var3) {
            var3 = var7;
            var5 = var4.introspect(var7);
        }

        Class var8 = var5.findPOJOBuilder();
        if (var8 != null) {
            return var2.createBuilderBasedDeserializer(var1, var3, var5, var8);
        }

        if (var3.isEnumType()) {
            return (JsonDeserializer<Object>)var2.createEnumDeserializer(var1, var3, var5);
        }

        if (var3.isContainerType()) {
            if (var3.isArrayType()) {
                return (JsonDeserializer<Object>)var2.createArrayDeserializer(var1, (ArrayType)var3, var5);
            }

            if (var3.isMapLikeType()) {
                MapLikeType var10 = (MapLikeType)var3;
                if (var10.isTrueMapType()) {
                    return (JsonDeserializer<Object>)var2.createMapDeserializer(var1, (MapType)var10, var5);
                }

                return (JsonDeserializer<Object>)var2.createMapLikeDeserializer(var1, var10, var5);
            }

            if (var3.isCollectionLikeType()) {
                CollectionLikeType var9 = (CollectionLikeType)var3;
                if (var9.isTrueCollectionType()) {
                    return (JsonDeserializer<Object>)var2.createCollectionDeserializer(var1, (CollectionType)var9, var5);
                }

                return (JsonDeserializer<Object>)var2.createCollectionLikeDeserializer(var1, var9, var5);
            }
        }

        return (JsonDeserializer<Object>)(JsonNode.class.isAssignableFrom(var3.getRawClass())
            ? var2.createTreeDeserializer(var4, var3, var5)
            : var2.createBeanDeserializer(var1, var3, var5));
    }

    protected JsonDeserializer<Object> findDeserializerFromAnnotation(DeserializationContext var1, Annotated var2) {
        Object var3 = var1.getAnnotationIntrospector().findDeserializer(var2);
        return var3 == null ? null : var1.deserializerInstance(var2, var3);
    }

    private JavaType modifyTypeByAnnotation(DeserializationContext var1, Annotated var2, JavaType var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        Class var5 = var4.findDeserializationType(var2, var3);
        if (var5 != null) {
            try {
                var3 = var3.narrowBy(var5);
            } catch (IllegalArgumentException var15) {
                throw new JsonMappingException(
                    "Failed to narrow type "
                        + var3
                        + " with concrete-type annotation (value "
                        + var5.getName()
                        + "), method '"
                        + var2.getName()
                        + "': "
                        + var15.getMessage(),
                    null,
                    var15
                );
            }
        }

        if (var3.isContainerType()) {
            Class var6 = var4.findDeserializationKeyType(var2, var3.getKeyType());
            if (var6 != null) {
                if (!(var3 instanceof MapLikeType)) {
                    throw new JsonMappingException("Illegal key-type annotation: type " + var3 + " is not a Map(-like) type");
                }

                try {
                    var3 = ((MapLikeType)var3).narrowKey(var6);
                } catch (IllegalArgumentException var14) {
                    throw new JsonMappingException(
                        "Failed to narrow key type " + var3 + " with key-type annotation (" + var6.getName() + "): " + var14.getMessage(), null, var14
                    );
                }
            }

            JavaType var7 = var3.getKeyType();
            if (var7 != null && var7.getValueHandler() == null) {
                Object var8 = var4.findKeyDeserializer(var2);
                if (var8 != null) {
                    KeyDeserializer var9 = var1.keyDeserializerInstance(var2, var8);
                    if (var9 != null) {
                        var3 = ((MapLikeType)var3).withKeyValueHandler(var9);
                        var7 = var3.getKeyType();
                    }
                }
            }

            Class var17 = var4.findDeserializationContentType(var2, var3.getContentType());
            if (var17 != null) {
                try {
                    var3 = var3.narrowContentsBy(var17);
                } catch (IllegalArgumentException var13) {
                    throw new JsonMappingException(
                        "Failed to narrow content type " + var3 + " with content-type annotation (" + var17.getName() + "): " + var13.getMessage(), null, var13
                    );
                }
            }

            JavaType var18 = var3.getContentType();
            if (var18.getValueHandler() == null) {
                JsonDeserializer var10 = (JsonDeserializer)var4.findContentDeserializer(var2);
                if (var10 != null) {
                    JsonDeserializer var11 = null;
                    if (var10 instanceof JsonDeserializer) {
                        var10 = var10;
                    } else {
                        Class var12 = this._verifyAsClass(var10, "findContentDeserializer", JsonDeserializer$None.class);
                        if (var12 != null) {
                            var11 = var1.deserializerInstance(var2, var12);
                        }
                    }

                    if (var11 != null) {
                        var3 = var3.withContentValueHandler(var11);
                    }
                }
            }
        }

        return var3;
    }

    private Class<?> _verifyAsClass(Object var1, String var2, Class<?> var3) {
        if (var1 == null) {
            return null;
        }

        if (!(var1 instanceof Class)) {
            throw new IllegalStateException(
                "AnnotationIntrospector."
                    + var2
                    + "() returned value of type "
                    + var1.getClass().getName()
                    + ": expected type JsonSerializer or Class<JsonSerializer> instead"
            );
        }

        Class var4 = (Class)var1;
        return var4 != var3 && var4 != NoClass.class ? var4 : null;
    }

    protected JsonDeserializer<Object> _handleUnknownValueDeserializer(JavaType var1) {
        Class var2 = var1.getRawClass();
        if (!ClassUtil.isConcrete(var2)) {
            throw new JsonMappingException("Can not find a Value deserializer for abstract type " + var1);
        } else {
            throw new JsonMappingException("Can not find a Value deserializer for type " + var1);
        }
    }

    protected KeyDeserializer _handleUnknownKeyDeserializer(JavaType var1) {
        throw new JsonMappingException("Can not find a (Map) Key deserializer for type " + var1);
    }
}


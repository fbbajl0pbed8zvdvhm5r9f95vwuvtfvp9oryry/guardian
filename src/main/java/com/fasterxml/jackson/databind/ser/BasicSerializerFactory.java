package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializable;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonSerialize$Typing;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.cfg.SerializerFactoryConfig;
import com.fasterxml.jackson.databind.ext.OptionalHandlerFactory;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.AnnotatedClass;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.impl.IndexedStringListSerializer;
import com.fasterxml.jackson.databind.ser.impl.StringArraySerializer;
import com.fasterxml.jackson.databind.ser.impl.StringCollectionSerializer;
import com.fasterxml.jackson.databind.ser.std.BooleanSerializer;
import com.fasterxml.jackson.databind.ser.std.CalendarSerializer;
import com.fasterxml.jackson.databind.ser.std.DateSerializer;
import com.fasterxml.jackson.databind.ser.std.EnumMapSerializer;
import com.fasterxml.jackson.databind.ser.std.EnumSerializer;
import com.fasterxml.jackson.databind.ser.std.InetAddressSerializer;
import com.fasterxml.jackson.databind.ser.std.JsonValueSerializer;
import com.fasterxml.jackson.databind.ser.std.MapSerializer;
import com.fasterxml.jackson.databind.ser.std.NullSerializer;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers;
import com.fasterxml.jackson.databind.ser.std.NumberSerializers$NumberSerializer;
import com.fasterxml.jackson.databind.ser.std.ObjectArraySerializer;
import com.fasterxml.jackson.databind.ser.std.SerializableSerializer;
import com.fasterxml.jackson.databind.ser.std.SqlDateSerializer;
import com.fasterxml.jackson.databind.ser.std.SqlTimeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdArraySerializers;
import com.fasterxml.jackson.databind.ser.std.StdContainerSerializers;
import com.fasterxml.jackson.databind.ser.std.StdJdkSerializers;
import com.fasterxml.jackson.databind.ser.std.StringSerializer;
import com.fasterxml.jackson.databind.ser.std.TimeZoneSerializer;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.fasterxml.jackson.databind.ser.std.TokenBufferSerializer;
import com.fasterxml.jackson.databind.type.ArrayType;
import com.fasterxml.jackson.databind.type.CollectionLikeType;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapLikeType;
import com.fasterxml.jackson.databind.type.MapType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.EnumValues;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.net.InetAddress;
import java.nio.charset.Charset;
import java.sql.Time;
import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.RandomAccess;
import java.util.TimeZone;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class BasicSerializerFactory extends SerializerFactory {
    protected static final HashMap<String, JsonSerializer<?>> _concrete = new HashMap<>();
    protected static final HashMap<String, Class<? extends JsonSerializer<?>>> _concreteLazy = new HashMap<>();
    protected final SerializerFactoryConfig _factoryConfig;
    protected OptionalHandlerFactory optionalHandlers = OptionalHandlerFactory.instance;

    protected BasicSerializerFactory(SerializerFactoryConfig var1) {
        this._factoryConfig = var1 == null ? new SerializerFactoryConfig() : var1;
    }

    public abstract SerializerFactory withConfig(SerializerFactoryConfig serializerFactoryConfig);

    @Override
    public final SerializerFactory withAdditionalSerializers(Serializers var1) {
        return this.withConfig(this._factoryConfig.withAdditionalSerializers(var1));
    }

    @Override
    public final SerializerFactory withAdditionalKeySerializers(Serializers var1) {
        return this.withConfig(this._factoryConfig.withAdditionalKeySerializers(var1));
    }

    @Override
    public final SerializerFactory withSerializerModifier(BeanSerializerModifier var1) {
        return this.withConfig(this._factoryConfig.withSerializerModifier(var1));
    }

    @Override
    public abstract JsonSerializer<Object> createSerializer(SerializerProvider serializerProvider, JavaType javaType, BeanProperty beanProperty);

    @Override
    public JsonSerializer<Object> createKeySerializer(SerializationConfig var1, JavaType var2) {
        if (!this._factoryConfig.hasKeySerializers()) {
            return null;
        }

        BeanDescription var3 = var1.introspectClassAnnotations(var2.getRawClass());
        JsonSerializer var4 = null;

        for (Serializers var6 : this._factoryConfig.keySerializers()) {
            var4 = var6.findSerializer(var1, var2, var3);
            if (var4 != null) {
                break;
            }
        }

        return var4;
    }

    @Override
    public TypeSerializer createTypeSerializer(SerializationConfig var1, JavaType var2) {
        BeanDescription var3 = var1.introspectClassAnnotations(var2.getRawClass());
        AnnotatedClass var4 = var3.getClassInfo();
        AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
        TypeResolverBuilder var6 = var5.findTypeResolver(var1, var4, var2);
        Collection var7 = null;
        if (var6 == null) {
            var6 = var1.getDefaultTyper(var2);
        } else {
            var7 = var1.getSubtypeResolver().collectAndResolveSubtypes(var4, var1, var5);
        }

        return var6 == null ? null : var6.buildTypeSerializer(var1, var2, var7);
    }

    public final JsonSerializer<?> getNullSerializer() {
        return NullSerializer.instance;
    }

    protected abstract Iterable<Serializers> customSerializers();

    protected final JsonSerializer<?> findSerializerByLookup(JavaType var1, SerializationConfig var2, BeanDescription var3, boolean var4) {
        Class var5 = var1.getRawClass();
        String var6 = var5.getName();
        JsonSerializer var7 = _concrete.get(var6);
        if (var7 != null) {
            return var7;
        }

        Class var8 = _concreteLazy.get(var6);
        if (var8 != null) {
            try {
                return (JsonSerializer<?>)var8.newInstance();
            } catch (Exception var10) {
                throw new IllegalStateException("Failed to instantiate standard serializer (of type " + var8.getName() + "): " + var10.getMessage(), var10);
            }
        } else {
            return null;
        }
    }

    protected final JsonSerializer<?> findSerializerByAnnotations(SerializerProvider var1, JavaType var2, BeanDescription var3) {
        Class var4 = var2.getRawClass();
        if (JsonSerializable.class.isAssignableFrom(var4)) {
            return SerializableSerializer.instance;
        }

        AnnotatedMethod var5 = var3.findJsonValueMethod();
        if (var5 != null) {
            Method var6 = var5.getAnnotated();
            if (var1.canOverrideAccessModifiers()) {
                ClassUtil.checkAndFixAccess(var6);
            }

            JsonSerializer var7 = this.findSerializerFromAnnotation(var1, var5);
            return new JsonValueSerializer(var6, var7);
        } else {
            return null;
        }
    }

    protected final JsonSerializer<?> findSerializerByPrimaryType(SerializerProvider var1, JavaType var2, BeanDescription var3, boolean var4) {
        Class var5 = var2.getRawClass();
        if (InetAddress.class.isAssignableFrom(var5)) {
            return InetAddressSerializer.instance;
        } else if (TimeZone.class.isAssignableFrom(var5)) {
            return TimeZoneSerializer.instance;
        } else if (Charset.class.isAssignableFrom(var5)) {
            return ToStringSerializer.instance;
        } else {
            JsonSerializer var6 = this.optionalHandlers.findSerializer(var1.getConfig(), var2);
            if (var6 != null) {
                return var6;
            } else if (Number.class.isAssignableFrom(var5)) {
                return NumberSerializers$NumberSerializer.instance;
            } else if (Enum.class.isAssignableFrom(var5)) {
                Class var7 = var5;
                return EnumSerializer.construct(var7, var1.getConfig(), var3);
            } else if (Calendar.class.isAssignableFrom(var5)) {
                return CalendarSerializer.instance;
            } else {
                return Date.class.isAssignableFrom(var5) ? DateSerializer.instance : null;
            }
        }
    }

    protected final JsonSerializer<?> findSerializerByAddonType(SerializationConfig var1, JavaType var2, BeanDescription var3, boolean var4) {
        Class var5 = var2.getRawClass();
        if (Iterator.class.isAssignableFrom(var5)) {
            return this.buildIteratorSerializer(var1, var2, var3, var4);
        } else if (Iterable.class.isAssignableFrom(var5)) {
            return this.buildIterableSerializer(var1, var2, var3, var4);
        } else {
            return CharSequence.class.isAssignableFrom(var5) ? ToStringSerializer.instance : null;
        }
    }

    protected JsonSerializer<Object> findSerializerFromAnnotation(SerializerProvider var1, Annotated var2) {
        Object var3 = var1.getAnnotationIntrospector().findSerializer(var2);
        return var3 == null ? null : var1.serializerInstance(var2, var3);
    }

    protected JsonSerializer<?> buildContainerSerializer(SerializerProvider var1, JavaType var2, BeanDescription var3, BeanProperty var4, boolean var5) {
        SerializationConfig var6 = var1.getConfig();
        JavaType var7 = var2.getContentType();
        TypeSerializer var8 = this.createTypeSerializer(var6, var7);
        if (var8 != null) {
            var5 = false;
        }

        JsonSerializer var9 = this._findContentSerializer(var1, var3.getClassInfo(), var4);
        if (var2.isMapLikeType()) {
            MapLikeType var15 = (MapLikeType)var2;
            JsonSerializer var16 = this._findKeySerializer(var1, var3.getClassInfo(), var4);
            if (var15.isTrueMapType()) {
                return this.buildMapSerializer(var6, (MapType)var15, var3, var5, var16, var8, var9);
            }

            for (Serializers var18 : this.customSerializers()) {
                JsonSerializer var14 = var18.findMapLikeSerializer(var6, (MapLikeType)var2, var3, var16, var8, var9);
                if (var14 != null) {
                    return var14;
                }
            }

            return null;
        } else if (var2.isCollectionLikeType()) {
            CollectionLikeType var10 = (CollectionLikeType)var2;
            if (var10.isTrueCollectionType()) {
                return this.buildCollectionSerializer(var6, (CollectionType)var10, var3, var4, var5, var8, var9);
            }

            for (Serializers var12 : this.customSerializers()) {
                JsonSerializer var13 = var12.findCollectionLikeSerializer(var6, (CollectionLikeType)var2, var3, var8, var9);
                if (var13 != null) {
                    return var13;
                }
            }

            return null;
        } else {
            return var2.isArrayType() ? this.buildArraySerializer(var6, (ArrayType)var2, var3, var5, var8, var9) : null;
        }
    }

    protected JsonSerializer<?> buildCollectionSerializer(
        SerializationConfig var1, CollectionType var2, BeanDescription var3, BeanProperty var4, boolean var5, TypeSerializer var6, JsonSerializer<Object> var7
    ) {
        for (Serializers var9 : this.customSerializers()) {
            JsonSerializer var10 = var9.findCollectionSerializer(var1, var2, var3, var6, var7);
            if (var10 != null) {
                return var10;
            }
        }

        Class var11 = var2.getRawClass();
        if (EnumSet.class.isAssignableFrom(var11)) {
            JavaType var13 = var2.getContentType();
            if (!var13.isEnumType()) {
                var13 = null;
            }

            return StdContainerSerializers.enumSetSerializer(var13);
        } else {
            Class var12 = var2.getContentType().getRawClass();
            if (this.isIndexedList(var11)) {
                return var12 != String.class || var7 != null && !ClassUtil.isJacksonStdImpl(var7)
                    ? StdContainerSerializers.indexedListSerializer(var2.getContentType(), var5, var6, var4, var7)
                    : IndexedStringListSerializer.instance;
            } else {
                return var12 != String.class || var7 != null && !ClassUtil.isJacksonStdImpl(var7)
                    ? StdContainerSerializers.collectionSerializer(var2.getContentType(), var5, var6, var4, var7)
                    : StringCollectionSerializer.instance;
            }
        }
    }

    protected boolean isIndexedList(Class<?> var1) {
        return RandomAccess.class.isAssignableFrom(var1);
    }

    protected JsonSerializer<?> buildMapSerializer(
        SerializationConfig var1,
        MapType var2,
        BeanDescription var3,
        boolean var4,
        JsonSerializer<Object> var5,
        TypeSerializer var6,
        JsonSerializer<Object> var7
    ) {
        for (Serializers var9 : this.customSerializers()) {
            JsonSerializer var10 = var9.findMapSerializer(var1, var2, var3, var5, var6, var7);
            if (var10 != null) {
                return var10;
            }
        }

        if (EnumMap.class.isAssignableFrom(var2.getRawClass())) {
            JavaType var11 = var2.getKeyType();
            EnumValues var12 = null;
            if (var11.isEnumType()) {
                Class var13 = var11.getRawClass();
                var12 = EnumValues.construct(var13, var1.getAnnotationIntrospector());
            }

            return new EnumMapSerializer(var2.getContentType(), var4, var12, var6, var7);
        } else {
            return MapSerializer.construct(var1.getAnnotationIntrospector().findPropertiesToIgnore(var3.getClassInfo()), var2, var4, var6, var5, var7);
        }
    }

    protected JsonSerializer<?> buildArraySerializer(
        SerializationConfig var1, ArrayType var2, BeanDescription var3, boolean var4, TypeSerializer var5, JsonSerializer<Object> var6
    ) {
        Class var7 = var2.getRawClass();
        if (var6 == null || ClassUtil.isJacksonStdImpl(var6)) {
            if (String[].class == var7) {
                return StringArraySerializer.instance;
            }

            JsonSerializer var8 = StdArraySerializers.findStandardImpl(var7);
            if (var8 != null) {
                return var8;
            }
        }

        return new ObjectArraySerializer(var2.getContentType(), var4, var5, var6);
    }

    protected JsonSerializer<?> buildIteratorSerializer(SerializationConfig var1, JavaType var2, BeanDescription var3, boolean var4) {
        JavaType var5 = var2.containedType(0);
        if (var5 == null) {
            var5 = TypeFactory.unknownType();
        }

        TypeSerializer var6 = this.createTypeSerializer(var1, var5);
        return StdContainerSerializers.iteratorSerializer(var5, this.usesStaticTyping(var1, var3, var6, null), var6);
    }

    protected JsonSerializer<?> buildIterableSerializer(SerializationConfig var1, JavaType var2, BeanDescription var3, boolean var4) {
        JavaType var5 = var2.containedType(0);
        if (var5 == null) {
            var5 = TypeFactory.unknownType();
        }

        TypeSerializer var6 = this.createTypeSerializer(var1, var5);
        return StdContainerSerializers.iterableSerializer(var5, this.usesStaticTyping(var1, var3, var6, null), var6);
    }

    protected <T extends JavaType> T modifyTypeByAnnotation(SerializationConfig var1, Annotated var2, T var3) {
        Class var4 = var1.getAnnotationIntrospector().findSerializationType(var2);
        if (var4 != null) {
            try {
                var3 = var3.widenBy(var4);
            } catch (IllegalArgumentException var6) {
                throw new IllegalArgumentException(
                    "Failed to widen type "
                        + var3
                        + " with concrete-type annotation (value "
                        + var4.getName()
                        + "), method '"
                        + var2.getName()
                        + "': "
                        + var6.getMessage()
                );
            }
        }

        return modifySecondaryTypesByAnnotation(var1, var2, (T)var3);
    }

    protected static <T extends JavaType> T modifySecondaryTypesByAnnotation(SerializationConfig var0, Annotated var1, T var2) {
        AnnotationIntrospector var3 = var0.getAnnotationIntrospector();
        if (var2.isContainerType()) {
            Class var4 = var3.findSerializationKeyType(var1, var2.getKeyType());
            if (var4 != null) {
                if (!(var2 instanceof MapType)) {
                    throw new IllegalArgumentException("Illegal key-type annotation: type " + var2 + " is not a Map type");
                }

                try {
                    var2 = ((MapType)var2).widenKey(var4);
                } catch (IllegalArgumentException var8) {
                    throw new IllegalArgumentException(
                        "Failed to narrow key type " + var2 + " with key-type annotation (" + var4.getName() + "): " + var8.getMessage()
                    );
                }
            }

            Class var5 = var3.findSerializationContentType(var1, var2.getContentType());
            if (var5 != null) {
                try {
                    var2 = var2.widenContentsBy(var5);
                } catch (IllegalArgumentException var7) {
                    throw new IllegalArgumentException(
                        "Failed to narrow content type " + var2 + " with content-type annotation (" + var5.getName() + "): " + var7.getMessage()
                    );
                }
            }
        }

        return (T)var2;
    }

    protected JsonSerializer<Object> _findKeySerializer(SerializerProvider var1, Annotated var2, BeanProperty var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        if (var3 != null) {
            AnnotatedMember var5 = var3.getMember();
            if (var5 != null) {
                Object var6 = var4.findKeySerializer(var5);
                if (var6 != null) {
                    return var1.serializerInstance(var5, var6);
                }
            }
        }

        Object var7 = var4.findKeySerializer(var2);
        return var7 != null ? var1.serializerInstance(var2, var7) : null;
    }

    protected JsonSerializer<Object> _findContentSerializer(SerializerProvider var1, Annotated var2, BeanProperty var3) {
        AnnotationIntrospector var4 = var1.getAnnotationIntrospector();
        if (var3 != null) {
            AnnotatedMember var5 = var3.getMember();
            if (var5 != null) {
                Object var6 = var4.findContentSerializer(var5);
                if (var6 != null) {
                    return var1.serializerInstance(var5, var6);
                }
            }
        }

        Object var7 = var4.findContentSerializer(var2);
        return var7 != null ? var1.serializerInstance(var2, var7) : null;
    }

    protected boolean usesStaticTyping(SerializationConfig var1, BeanDescription var2, TypeSerializer var3, BeanProperty var4) {
        if (var3 != null) {
            return false;
        }

        AnnotationIntrospector var5 = var1.getAnnotationIntrospector();
        JsonSerialize$Typing var6 = var5.findSerializationTyping(var2.getClassInfo());
        if (var6 != null) {
            if (var6 == JsonSerialize$Typing.STATIC) {
                return true;
            }
        } else if (var1.isEnabled(MapperFeature.USE_STATIC_TYPING)) {
            return true;
        }

        if (var4 != null) {
            JavaType var7 = var4.getType();
            if (var7.isContainerType()) {
                if (var5.findSerializationContentType(var4.getMember(), var4.getType()) != null) {
                    return true;
                }

                if (var7 instanceof MapType && var5.findSerializationKeyType(var4.getMember(), var4.getType()) != null) {
                    return true;
                }
            }
        }

        return false;
    }

    protected Class<?> _verifyAsClass(Object var1, String var2, Class<?> var3) {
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

    static {
        _concrete.put(String.class.getName(), new StringSerializer());
        ToStringSerializer var0 = ToStringSerializer.instance;
        _concrete.put(StringBuffer.class.getName(), var0);
        _concrete.put(StringBuilder.class.getName(), var0);
        _concrete.put(Character.class.getName(), var0);
        _concrete.put(char.class.getName(), var0);
        NumberSerializers.addAll(_concrete);
        _concrete.put(boolean.class.getName(), new BooleanSerializer(true));
        _concrete.put(Boolean.class.getName(), new BooleanSerializer(false));
        NumberSerializers$NumberSerializer var1 = new NumberSerializers$NumberSerializer();
        _concrete.put(BigInteger.class.getName(), var1);
        _concrete.put(BigDecimal.class.getName(), var1);
        _concrete.put(Calendar.class.getName(), CalendarSerializer.instance);
        DateSerializer var2 = DateSerializer.instance;
        _concrete.put(Date.class.getName(), var2);
        _concrete.put(Timestamp.class.getName(), var2);
        _concrete.put(java.sql.Date.class.getName(), new SqlDateSerializer());
        _concrete.put(Time.class.getName(), new SqlTimeSerializer());

        for (Entry var4 : new StdJdkSerializers().provide()) {
            Object var5 = var4.getValue();
            if (var5 instanceof JsonSerializer) {
                _concrete.put(((Class)var4.getKey()).getName(), (JsonSerializer<?>)var5);
            } else {
                if (!(var5 instanceof Class)) {
                    throw new IllegalStateException("Internal error: unrecognized value of type " + var4.getClass().getName());
                }

                Class var6 = (Class)var5;
                _concreteLazy.put(((Class)var4.getKey()).getName(), var6);
            }
        }

        _concreteLazy.put(TokenBuffer.class.getName(), TokenBufferSerializer.class);
    }
}


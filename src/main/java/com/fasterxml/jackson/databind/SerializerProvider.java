package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.databind.ser.ResolvableSerializer;
import com.fasterxml.jackson.databind.ser.SerializerCache;
import com.fasterxml.jackson.databind.ser.SerializerFactory;
import com.fasterxml.jackson.databind.ser.impl.FailingSerializer;
import com.fasterxml.jackson.databind.ser.impl.ReadOnlyClassToSerializerMap;
import com.fasterxml.jackson.databind.ser.impl.TypeWrappedSerializer;
import com.fasterxml.jackson.databind.ser.impl.UnknownSerializer;
import com.fasterxml.jackson.databind.ser.impl.WritableObjectId;
import com.fasterxml.jackson.databind.ser.std.NullSerializer;
import com.fasterxml.jackson.databind.ser.std.StdKeySerializers;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.RootNameLookup;
import java.lang.reflect.Type;
import java.text.DateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class SerializerProvider {
    protected static final JavaType TYPE_OBJECT = TypeFactory.defaultInstance().uncheckedSimpleType(Object.class);
    protected static final boolean CACHE_UNKNOWN_MAPPINGS = false;
    public static final JsonSerializer<Object> DEFAULT_NULL_KEY_SERIALIZER = new FailingSerializer(
        "Null key for a Map not allowed in JSON (use a converting NullKeySerializer?)"
    );
    public static final JsonSerializer<Object> DEFAULT_UNKNOWN_SERIALIZER = new UnknownSerializer();
    protected final SerializationConfig _config;
    protected final Class<?> _serializationView;
    protected final SerializerFactory _serializerFactory;
    protected final SerializerCache _serializerCache;
    protected final RootNameLookup _rootNames;
    protected JsonSerializer<Object> _unknownTypeSerializer = DEFAULT_UNKNOWN_SERIALIZER;
    protected JsonSerializer<Object> _keySerializer;
    protected JsonSerializer<Object> _nullValueSerializer = NullSerializer.instance;
    protected JsonSerializer<Object> _nullKeySerializer = DEFAULT_NULL_KEY_SERIALIZER;
    protected final ReadOnlyClassToSerializerMap _knownSerializers;
    protected DateFormat _dateFormat;

    public SerializerProvider() {
        this._config = null;
        this._serializerFactory = null;
        this._serializerCache = new SerializerCache();
        this._knownSerializers = null;
        this._rootNames = new RootNameLookup();
        this._serializationView = null;
    }

    public SerializerProvider(SerializerProvider var1, SerializationConfig var2, SerializerFactory var3) {
        if (var2 == null) {
            throw new NullPointerException();
        }

        this._serializerFactory = var3;
        this._config = var2;
        this._serializerCache = var1._serializerCache;
        this._unknownTypeSerializer = var1._unknownTypeSerializer;
        this._keySerializer = var1._keySerializer;
        this._nullValueSerializer = var1._nullValueSerializer;
        this._nullKeySerializer = var1._nullKeySerializer;
        this._rootNames = var1._rootNames;
        this._knownSerializers = this._serializerCache.getReadOnlyLookupMap();
        this._serializationView = var2.getActiveView();
    }

    public void setDefaultKeySerializer(JsonSerializer<Object> var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Can not pass null JsonSerializer");
        }

        this._keySerializer = var1;
    }

    public void setNullValueSerializer(JsonSerializer<Object> var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Can not pass null JsonSerializer");
        }

        this._nullValueSerializer = var1;
    }

    public void setNullKeySerializer(JsonSerializer<Object> var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("Can not pass null JsonSerializer");
        }

        this._nullKeySerializer = var1;
    }

    public final SerializationConfig getConfig() {
        return this._config;
    }

    public final boolean isEnabled(MapperFeature var1) {
        return this._config.isEnabled(var1);
    }

    public final boolean isEnabled(SerializationFeature var1) {
        return this._config.isEnabled(var1);
    }

    public final boolean canOverrideAccessModifiers() {
        return this._config.canOverrideAccessModifiers();
    }

    public final AnnotationIntrospector getAnnotationIntrospector() {
        return this._config.getAnnotationIntrospector();
    }

    public final Class<?> getSerializationView() {
        return this._serializationView;
    }

    public final FilterProvider getFilterProvider() {
        return this._config.getFilterProvider();
    }

    public Locale getLocale() {
        return this._config.getLocale();
    }

    public TimeZone getTimeZone() {
        return this._config.getTimeZone();
    }

    public JavaType constructType(Type var1) {
        return this._config.getTypeFactory().constructType(var1);
    }

    public JavaType constructSpecializedType(JavaType var1, Class<?> var2) {
        return this._config.constructSpecializedType(var1, var2);
    }

    public TypeFactory getTypeFactory() {
        return this._config.getTypeFactory();
    }

    public abstract WritableObjectId findObjectId(Object object, ObjectIdGenerator<?> objectIdGenerator);

    public JsonSerializer<Object> findValueSerializer(Class<?> var1, BeanProperty var2) {
        JsonSerializer var3 = this._knownSerializers.untypedValueSerializer(var1);
        if (var3 == null) {
            var3 = this._serializerCache.untypedValueSerializer(var1);
            if (var3 == null) {
                var3 = this._serializerCache.untypedValueSerializer(this._config.constructType(var1));
                if (var3 == null) {
                    var3 = this._createAndCacheUntypedSerializer(var1, var2);
                    if (var3 == null) {
                        return this.getUnknownTypeSerializer(var1);
                    }
                }
            }
        }

        return this._handleContextual(var3, var2);
    }

    public JsonSerializer<Object> findValueSerializer(JavaType var1, BeanProperty var2) {
        JsonSerializer var3 = this._knownSerializers.untypedValueSerializer(var1);
        if (var3 == null) {
            var3 = this._serializerCache.untypedValueSerializer(var1);
            if (var3 == null) {
                var3 = this._createAndCacheUntypedSerializer(var1, var2);
                if (var3 == null) {
                    return this.getUnknownTypeSerializer(var1.getRawClass());
                }
            }
        }

        return this._handleContextual(var3, var2);
    }

    public JsonSerializer<Object> findTypedValueSerializer(Class<?> var1, boolean var2, BeanProperty var3) {
        JsonSerializer var4 = this._knownSerializers.typedValueSerializer(var1);
        if (var4 != null) {
            return var4;
        }

        var4 = this._serializerCache.typedValueSerializer(var1);
        if (var4 != null) {
            return var4;
        }

        var4 = this.findValueSerializer(var1, var3);
        TypeSerializer var5 = this._serializerFactory.createTypeSerializer(this._config, this._config.constructType(var1));
        if (var5 != null) {
            var5 = var5.forProperty(var3);
            var4 = new TypeWrappedSerializer(var5, var4);
        }

        if (var2) {
            this._serializerCache.addTypedSerializer(var1, var4);
        }

        return var4;
    }

    public JsonSerializer<Object> findTypedValueSerializer(JavaType var1, boolean var2, BeanProperty var3) {
        JsonSerializer var4 = this._knownSerializers.typedValueSerializer(var1);
        if (var4 != null) {
            return var4;
        }

        var4 = this._serializerCache.typedValueSerializer(var1);
        if (var4 != null) {
            return var4;
        }

        var4 = this.findValueSerializer(var1, var3);
        TypeSerializer var5 = this._serializerFactory.createTypeSerializer(this._config, var1);
        if (var5 != null) {
            var5 = var5.forProperty(var3);
            var4 = new TypeWrappedSerializer(var5, var4);
        }

        if (var2) {
            this._serializerCache.addTypedSerializer(var1, var4);
        }

        return var4;
    }

    public JsonSerializer<Object> findKeySerializer(JavaType var1, BeanProperty var2) {
        JsonSerializer var3 = this._serializerFactory.createKeySerializer(this._config, var1);
        if (var3 == null) {
            if (this._keySerializer == null) {
                var3 = StdKeySerializers.getStdKeySerializer(var1);
            } else {
                var3 = this._keySerializer;
            }
        }

        return this._handleContextualResolvable(var3, var2);
    }

    public JsonSerializer<Object> getDefaultNullKeySerializer() {
        return this._nullKeySerializer;
    }

    public JsonSerializer<Object> getDefaultNullValueSerializer() {
        return this._nullValueSerializer;
    }

    public JsonSerializer<Object> findNullKeySerializer(JavaType var1, BeanProperty var2) {
        return this.getDefaultNullKeySerializer();
    }

    public JsonSerializer<Object> findNullValueSerializer(BeanProperty var1) {
        return this.getDefaultNullValueSerializer();
    }

    public JsonSerializer<Object> getUnknownTypeSerializer(Class<?> var1) {
        return this._unknownTypeSerializer;
    }

    public abstract JsonSerializer<Object> serializerInstance(Annotated annotated, Object object);

    public abstract ObjectIdGenerator<?> objectIdGeneratorInstance(Annotated annotated, ObjectIdInfo objectIdInfo);

    public final void defaultSerializeValue(Object var1, JsonGenerator var2) {
        if (var1 == null) {
            this.getDefaultNullValueSerializer().serialize(null, var2, this);
        } else {
            Class var3 = var1.getClass();
            this.findTypedValueSerializer(var3, true, null).serialize(var1, var2, this);
        }
    }

    public final void defaultSerializeField(String var1, Object var2, JsonGenerator var3) {
        var3.writeFieldName(var1);
        if (var2 == null) {
            this.getDefaultNullValueSerializer().serialize(null, var3, this);
        } else {
            Class var4 = var2.getClass();
            this.findTypedValueSerializer(var4, true, null).serialize(var2, var3, this);
        }
    }

    public final void defaultSerializeDateValue(long var1, JsonGenerator var3) {
        if (this.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)) {
            var3.writeNumber(var1);
        } else {
            var3.writeString(this._dateFormat().format(new Date(var1)));
        }
    }

    public final void defaultSerializeDateValue(Date var1, JsonGenerator var2) {
        if (this.isEnabled(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)) {
            var2.writeNumber(var1.getTime());
        } else {
            var2.writeString(this._dateFormat().format(var1));
        }
    }

    public void defaultSerializeDateKey(long var1, JsonGenerator var3) {
        if (this.isEnabled(SerializationFeature.WRITE_DATE_KEYS_AS_TIMESTAMPS)) {
            var3.writeFieldName(String.valueOf(var1));
        } else {
            var3.writeFieldName(this._dateFormat().format(new Date(var1)));
        }
    }

    public void defaultSerializeDateKey(Date var1, JsonGenerator var2) {
        if (this.isEnabled(SerializationFeature.WRITE_DATE_KEYS_AS_TIMESTAMPS)) {
            var2.writeFieldName(String.valueOf(var1.getTime()));
        } else {
            var2.writeFieldName(this._dateFormat().format(var1));
        }
    }

    public final void defaultSerializeNull(JsonGenerator var1) {
        this.getDefaultNullValueSerializer().serialize(null, var1, this);
    }

    protected void _reportIncompatibleRootType(Object var1, JavaType var2) {
        if (var2.isPrimitive()) {
            Class var3 = ClassUtil.wrapperType(var2.getRawClass());
            if (var3.isAssignableFrom(var1.getClass())) {
                return;
            }
        }

        throw new JsonMappingException("Incompatible types: declared root type (" + var2 + ") vs " + var1.getClass().getName());
    }

    protected JsonSerializer<Object> _findExplicitUntypedSerializer(Class<?> var1, BeanProperty var2) {
        JsonSerializer var3 = this._knownSerializers.untypedValueSerializer(var1);
        if (var3 != null) {
            return var3;
        }

        var3 = this._serializerCache.untypedValueSerializer(var1);
        if (var3 != null) {
            return var3;
        }

        try {
            return this._createAndCacheUntypedSerializer(var1, var2);
        } catch (Exception var5) {
            return null;
        }
    }

    protected JsonSerializer<Object> _createAndCacheUntypedSerializer(Class<?> var1, BeanProperty var2) {
        JsonSerializer var3;
        try {
            var3 = this._createUntypedSerializer(this._config.constructType(var1), var2);
        } catch (IllegalArgumentException var5) {
            throw new JsonMappingException(var5.getMessage(), null, var5);
        }

        if (var3 != null) {
            this._serializerCache.addAndResolveNonTypedSerializer(var1, var3, this);
        }

        return var3;
    }

    protected JsonSerializer<Object> _createAndCacheUntypedSerializer(JavaType var1, BeanProperty var2) {
        JsonSerializer var3;
        try {
            var3 = this._createUntypedSerializer(var1, var2);
        } catch (IllegalArgumentException var5) {
            throw new JsonMappingException(var5.getMessage(), null, var5);
        }

        if (var3 != null) {
            this._serializerCache.addAndResolveNonTypedSerializer(var1, var3, this);
        }

        return var3;
    }

    protected JsonSerializer<Object> _createUntypedSerializer(JavaType var1, BeanProperty var2) {
        return this._serializerFactory.createSerializer(this, var1, var2);
    }

    protected JsonSerializer<Object> _handleContextualResolvable(JsonSerializer<?> var1, BeanProperty var2) {
        if (var1 instanceof ResolvableSerializer) {
            ((ResolvableSerializer)var1).resolve(this);
        }

        return this._handleContextual(var1, var2);
    }

    protected JsonSerializer<Object> _handleResolvable(JsonSerializer<?> var1) {
        if (var1 instanceof ResolvableSerializer) {
            ((ResolvableSerializer)var1).resolve(this);
        }

        return var1;
    }

    protected JsonSerializer<Object> _handleContextual(JsonSerializer<?> var1, BeanProperty var2) {
        if (var1 instanceof ContextualSerializer) {
            var1 = ((ContextualSerializer)var1).createContextual(this, var2);
        }

        return var1;
    }

    protected final DateFormat _dateFormat() {
        if (this._dateFormat != null) {
            return this._dateFormat;
        }

        DateFormat var1 = this._config.getDateFormat();
        DateFormat var2;
        this._dateFormat = var2 = (DateFormat)var1.clone();
        return var2;
    }
}


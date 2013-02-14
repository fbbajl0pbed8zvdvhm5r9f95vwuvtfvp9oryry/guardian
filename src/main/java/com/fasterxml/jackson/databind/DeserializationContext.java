package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.core.Base64Variant;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualKeyDeserializer;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.deser.DeserializerCache;
import com.fasterxml.jackson.databind.deser.DeserializerFactory;
import com.fasterxml.jackson.databind.deser.impl.ReadableObjectId;
import com.fasterxml.jackson.databind.deser.impl.TypeWrappedDeserializer;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.ArrayBuilders;
import com.fasterxml.jackson.databind.util.ClassUtil;
import com.fasterxml.jackson.databind.util.LinkedNode;
import com.fasterxml.jackson.databind.util.ObjectBuffer;
import java.text.DateFormat;
import java.text.ParseException;
import java.util.Calendar;
import java.util.Collection;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DeserializationContext {
    private static final int MAX_ERROR_STR_LEN = 500;
    protected final DeserializerCache _cache;
    protected final DeserializerFactory _factory;
    protected final DeserializationConfig _config;
    protected final int _featureFlags;
    protected final Class<?> _view;
    protected JsonParser _parser;
    protected final InjectableValues _injectableValues;
    protected ArrayBuilders _arrayBuilders;
    protected ObjectBuffer _objectBuffer;
    protected DateFormat _dateFormat;

    protected DeserializationContext(DeserializerFactory var1) {
        this(var1, null);
    }

    public DeserializationContext(DeserializerFactory var1, DeserializerCache var2) {
        if (var1 == null) {
            throw new IllegalArgumentException("Can not pass null DeserializerFactory");
        }

        this._factory = var1;
        this._cache = var2 == null ? new DeserializerCache() : var2;
        this._featureFlags = 0;
        this._config = null;
        this._injectableValues = null;
        this._view = null;
    }

    public DeserializationContext(DeserializationContext var1, DeserializerFactory var2) {
        this._cache = var1._cache;
        this._factory = var2;
        this._config = var1._config;
        this._featureFlags = var1._featureFlags;
        this._view = var1._view;
        this._parser = var1._parser;
        this._injectableValues = var1._injectableValues;
    }

    public DeserializationContext(DeserializationContext var1, DeserializationConfig var2, JsonParser var3, InjectableValues var4) {
        this._cache = var1._cache;
        this._factory = var1._factory;
        this._config = var2;
        this._featureFlags = var2.getDeserializationFeatures();
        this._view = var2.getActiveView();
        this._parser = var3;
        this._injectableValues = var4;
    }

    public DeserializationConfig getConfig() {
        return this._config;
    }

    public final boolean isEnabled(DeserializationFeature var1) {
        return (this._featureFlags & var1.getMask()) != 0;
    }

    public final boolean isEnabled(MapperFeature var1) {
        return this._config.isEnabled(var1);
    }

    public final AnnotationIntrospector getAnnotationIntrospector() {
        return this._config.getAnnotationIntrospector();
    }

    public final JsonParser getParser() {
        return this._parser;
    }

    public final Object findInjectableValue(Object var1, BeanProperty var2, Object var3) {
        if (this._injectableValues == null) {
            throw new IllegalStateException("No 'injectableValues' configured, can not inject value with id [" + var1 + "]");
        } else {
            return this._injectableValues.findInjectableValue(var1, this, var2, var3);
        }
    }

    public final Class<?> getActiveView() {
        return this._view;
    }

    public final boolean canOverrideAccessModifiers() {
        return this._config.canOverrideAccessModifiers();
    }

    public final Base64Variant getBase64Variant() {
        return this._config.getBase64Variant();
    }

    public final JsonNodeFactory getNodeFactory() {
        return this._config.getNodeFactory();
    }

    public final TypeFactory getTypeFactory() {
        return this._config.getTypeFactory();
    }

    public Locale getLocale() {
        return this._config.getLocale();
    }

    public TimeZone getTimeZone() {
        return this._config.getTimeZone();
    }

    public boolean hasValueDeserializerFor(JavaType var1) {
        return this._cache.hasValueDeserializerFor(this, this._factory, var1);
    }

    public final JsonDeserializer<Object> findContextualValueDeserializer(JavaType var1, BeanProperty var2) {
        JsonDeserializer var3 = this._cache.findValueDeserializer(this, this._factory, var1);
        if (var3 != null && var3 instanceof ContextualDeserializer) {
            var3 = ((ContextualDeserializer)var3).createContextual(this, var2);
        }

        return var3;
    }

    public final JsonDeserializer<Object> findRootValueDeserializer(JavaType var1) {
        JsonDeserializer var2 = this._cache.findValueDeserializer(this, this._factory, var1);
        if (var2 == null) {
            return null;
        }

        if (var2 instanceof ContextualDeserializer) {
            var2 = ((ContextualDeserializer)var2).createContextual(this, null);
        }

        TypeDeserializer var3 = this._factory.findTypeDeserializer(this._config, var1);
        if (var3 != null) {
            var3 = var3.forProperty(null);
            return new TypeWrappedDeserializer(var3, var2);
        } else {
            return var2;
        }
    }

    public final KeyDeserializer findKeyDeserializer(JavaType var1, BeanProperty var2) {
        KeyDeserializer var3 = this._cache.findKeyDeserializer(this, this._factory, var1);
        if (var3 instanceof ContextualKeyDeserializer) {
            var3 = ((ContextualKeyDeserializer)var3).createContextual(this, var2);
        }

        return var3;
    }

    public abstract ReadableObjectId findObjectId(Object object, ObjectIdGenerator<?> objectIdGenerator);

    public final JavaType constructType(Class<?> var1) {
        return this._config.constructType(var1);
    }

    public Class<?> findClass(String var1) {
        return ClassUtil.findClass(var1);
    }

    public abstract JsonDeserializer<Object> deserializerInstance(Annotated annotated, Object object);

    public abstract KeyDeserializer keyDeserializerInstance(Annotated annotated, Object object);

    public abstract ObjectIdGenerator<?> objectIdGeneratorInstance(Annotated annotated, ObjectIdInfo objectIdInfo);

    public final ObjectBuffer leaseObjectBuffer() {
        ObjectBuffer var1 = this._objectBuffer;
        if (var1 == null) {
            var1 = new ObjectBuffer();
        } else {
            this._objectBuffer = null;
        }

        return var1;
    }

    public final void returnObjectBuffer(ObjectBuffer var1) {
        if (this._objectBuffer == null || var1.initialCapacity() >= this._objectBuffer.initialCapacity()) {
            this._objectBuffer = var1;
        }
    }

    public final ArrayBuilders getArrayBuilders() {
        if (this._arrayBuilders == null) {
            this._arrayBuilders = new ArrayBuilders();
        }

        return this._arrayBuilders;
    }

    public Date parseDate(String var1) {
        try {
            return this.getDateFormat().parse(var1);
        } catch (ParseException var3) {
            throw new IllegalArgumentException("Failed to parse Date value '" + var1 + "': " + var3.getMessage());
        }
    }

    public Calendar constructCalendar(Date var1) {
        Calendar var2 = Calendar.getInstance(this.getTimeZone());
        var2.setTime(var1);
        return var2;
    }

    public boolean handleUnknownProperty(JsonParser var1, JsonDeserializer<?> var2, Object var3, String var4) {
        LinkedNode var5 = this._config.getProblemHandlers();
        if (var5 != null) {
            while (var5 != null) {
                if (((DeserializationProblemHandler)var5.value()).handleUnknownProperty(this, var1, var2, var3, var4)) {
                    return true;
                }

                var5 = var5.next();
            }
        }

        return false;
    }

    public void reportUnknownProperty(Object var1, String var2, JsonDeserializer<?> var3) {
        if (this.isEnabled(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)) {
            Collection var4 = var3 == null ? null : var3.getKnownPropertyNames();
            throw UnrecognizedPropertyException.from(this._parser, var1, var2, var4);
        }
    }

    public JsonMappingException mappingException(Class<?> var1) {
        return this.mappingException(var1, this._parser.getCurrentToken());
    }

    public JsonMappingException mappingException(Class<?> var1, JsonToken var2) {
        String var3 = this._calcName(var1);
        return JsonMappingException.from(this._parser, "Can not deserialize instance of " + var3 + " out of " + var2 + " token");
    }

    public JsonMappingException mappingException(String var1) {
        return JsonMappingException.from(this.getParser(), var1);
    }

    public JsonMappingException instantiationException(Class<?> var1, Throwable var2) {
        return JsonMappingException.from(this._parser, "Can not construct instance of " + var1.getName() + ", problem: " + var2.getMessage(), var2);
    }

    public JsonMappingException instantiationException(Class<?> var1, String var2) {
        return JsonMappingException.from(this._parser, "Can not construct instance of " + var1.getName() + ", problem: " + var2);
    }

    public JsonMappingException weirdStringException(Class<?> var1, String var2) {
        return JsonMappingException.from(
            this._parser, "Can not construct instance of " + var1.getName() + " from String value '" + this._valueDesc() + "': " + var2
        );
    }

    public JsonMappingException weirdNumberException(Class<?> var1, String var2) {
        return JsonMappingException.from(
            this._parser, "Can not construct instance of " + var1.getName() + " from number value (" + this._valueDesc() + "): " + var2
        );
    }

    public JsonMappingException weirdKeyException(Class<?> var1, String var2, String var3) {
        return JsonMappingException.from(
            this._parser, "Can not construct Map key of type " + var1.getName() + " from String \"" + this._desc(var2) + "\": " + var3
        );
    }

    public JsonMappingException wrongTokenException(JsonParser var1, JsonToken var2, String var3) {
        return JsonMappingException.from(var1, "Unexpected token (" + var1.getCurrentToken() + "), expected " + var2 + ": " + var3);
    }

    public JsonMappingException unknownTypeException(JavaType var1, String var2) {
        return JsonMappingException.from(this._parser, "Could not resolve type id '" + var2 + "' into a subtype of " + var1);
    }

    protected DateFormat getDateFormat() {
        if (this._dateFormat != null) {
            return this._dateFormat;
        }

        DateFormat var1 = this._config.getDateFormat();
        DateFormat var2;
        this._dateFormat = var2 = (DateFormat)var1.clone();
        return var2;
    }

    protected String determineClassName(Object var1) {
        return ClassUtil.getClassDescription(var1);
    }

    protected String _calcName(Class<?> var1) {
        return var1.isArray() ? this._calcName(var1.getComponentType()) + "[]" : var1.getName();
    }

    protected String _valueDesc() {
        try {
            return this._desc(this._parser.getText());
        } catch (Exception var2) {
            return "[N/A]";
        }
    }

    protected String _desc(String var1) {
        if (var1.length() > 500) {
            var1 = var1.substring(0, 500) + "]...[" + var1.substring(var1.length() - 500);
        }

        return var1;
    }
}


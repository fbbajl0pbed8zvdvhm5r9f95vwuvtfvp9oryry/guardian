package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.annotation.JsonAutoDetect$Visibility;
import com.fasterxml.jackson.annotation.JsonInclude$Include;
import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.FormatSchema;
import com.fasterxml.jackson.core.JsonEncoding;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonFactory$Feature;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonGenerator$Feature;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.PrettyPrinter;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import com.fasterxml.jackson.core.io.SegmentedStringWriter;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.core.type.ResolvedType;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.core.util.ByteArrayBuilder;
import com.fasterxml.jackson.core.util.DefaultPrettyPrinter;
import com.fasterxml.jackson.databind.cfg.BaseSettings;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import com.fasterxml.jackson.databind.cfg.HandlerInstantiator;
import com.fasterxml.jackson.databind.deser.BeanDeserializerFactory;
import com.fasterxml.jackson.databind.deser.DefaultDeserializationContext;
import com.fasterxml.jackson.databind.deser.DefaultDeserializationContext$Impl;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import com.fasterxml.jackson.databind.introspect.BasicClassIntrospector;
import com.fasterxml.jackson.databind.introspect.ClassIntrospector;
import com.fasterxml.jackson.databind.introspect.JacksonAnnotationIntrospector;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker;
import com.fasterxml.jackson.databind.introspect.VisibilityChecker$Std;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import com.fasterxml.jackson.databind.jsontype.SubtypeResolver;
import com.fasterxml.jackson.databind.jsontype.TypeResolverBuilder;
import com.fasterxml.jackson.databind.jsontype.impl.StdSubtypeResolver;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.TreeTraversingParser;
import com.fasterxml.jackson.databind.ser.BeanSerializerFactory;
import com.fasterxml.jackson.databind.ser.DefaultSerializerProvider;
import com.fasterxml.jackson.databind.ser.DefaultSerializerProvider$Impl;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import com.fasterxml.jackson.databind.ser.SerializerFactory;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.SimpleType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.RootNameLookup;
import com.fasterxml.jackson.databind.util.StdDateFormat;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import java.io.Closeable;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.net.URL;
import java.text.DateFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectMapper extends ObjectCodec implements Versioned {
    private static final JavaType JSON_NODE_TYPE = SimpleType.constructUnsafe(JsonNode.class);
    protected static final ClassIntrospector DEFAULT_INTROSPECTOR = BasicClassIntrospector.instance;
    protected static final AnnotationIntrospector DEFAULT_ANNOTATION_INTROSPECTOR = new JacksonAnnotationIntrospector();
    protected static final VisibilityChecker<?> STD_VISIBILITY_CHECKER = VisibilityChecker$Std.defaultInstance();
    protected static final BaseSettings DEFAULT_BASE = new BaseSettings(
        DEFAULT_INTROSPECTOR,
        DEFAULT_ANNOTATION_INTROSPECTOR,
        STD_VISIBILITY_CHECKER,
        null,
        TypeFactory.defaultInstance(),
        null,
        StdDateFormat.instance,
        null,
        Locale.getDefault(),
        TimeZone.getTimeZone("GMT")
    );
    protected final JsonFactory _jsonFactory;
    protected TypeFactory _typeFactory;
    protected InjectableValues _injectableValues;
    protected SubtypeResolver _subtypeResolver;
    protected final RootNameLookup _rootNames;
    protected final HashMap<ClassKey, Class<?>> _mixInAnnotations = new HashMap<>();
    protected SerializationConfig _serializationConfig;
    protected DefaultSerializerProvider _serializerProvider;
    protected SerializerFactory _serializerFactory;
    protected DeserializationConfig _deserializationConfig;
    protected DefaultDeserializationContext _deserializationContext;
    protected final ConcurrentHashMap<JavaType, JsonDeserializer<Object>> _rootDeserializers = new ConcurrentHashMap<>(64, 0.6F, 2);

    public ObjectMapper() {
        this(null, null, null);
    }

    public ObjectMapper(JsonFactory var1) {
        this(var1, null, null);
    }

    public ObjectMapper(JsonFactory var1, DefaultSerializerProvider var2, DefaultDeserializationContext var3) {
        if (var1 == null) {
            this._jsonFactory = new MappingJsonFactory(this);
        } else {
            this._jsonFactory = var1;
            if (var1.getCodec() == null) {
                this._jsonFactory.setCodec(this);
            }
        }

        this._subtypeResolver = new StdSubtypeResolver();
        this._rootNames = new RootNameLookup();
        this._typeFactory = TypeFactory.defaultInstance();
        this._serializationConfig = new SerializationConfig(DEFAULT_BASE, this._subtypeResolver, this._mixInAnnotations);
        this._deserializationConfig = new DeserializationConfig(DEFAULT_BASE, this._subtypeResolver, this._mixInAnnotations);
        this._serializerProvider = var2 == null ? new DefaultSerializerProvider$Impl() : var2;
        this._deserializationContext = var3 == null ? new DefaultDeserializationContext$Impl(BeanDeserializerFactory.instance) : var3;
        this._serializerFactory = BeanSerializerFactory.instance;
    }

    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    public ObjectMapper registerModule(Module var1) {
        String var2 = var1.getModuleName();
        if (var2 == null) {
            throw new IllegalArgumentException("Module without defined name");
        }

        Version var3 = var1.version();
        if (var3 == null) {
            throw new IllegalArgumentException("Module without defined version");
        }

        ObjectMapper var4 = this;
        var1.setupModule(new ObjectMapper$1(this, var4));
        return this;
    }

    public SerializationConfig getSerializationConfig() {
        return this._serializationConfig;
    }

    public DeserializationConfig getDeserializationConfig() {
        return this._deserializationConfig;
    }

    public ObjectMapper setSerializerFactory(SerializerFactory var1) {
        this._serializerFactory = var1;
        return this;
    }

    public ObjectMapper setSerializerProvider(DefaultSerializerProvider var1) {
        this._serializerProvider = var1;
        return this;
    }

    public SerializerProvider getSerializerProvider() {
        return this._serializerProvider;
    }

    public final void setMixInAnnotations(Map<Class<?>, Class<?>> var1) {
        this._mixInAnnotations.clear();
        if (var1 != null && var1.size() > 0) {
            for (Entry var3 : var1.entrySet()) {
                this._mixInAnnotations.put(new ClassKey((Class<?>)var3.getKey()), (Class<?>)var3.getValue());
            }
        }
    }

    public final void addMixInAnnotations(Class<?> var1, Class<?> var2) {
        this._mixInAnnotations.put(new ClassKey(var1), var2);
    }

    public final Class<?> findMixInClassFor(Class<?> var1) {
        return this._mixInAnnotations == null ? null : this._mixInAnnotations.get(new ClassKey(var1));
    }

    public final int mixInCount() {
        return this._mixInAnnotations == null ? 0 : this._mixInAnnotations.size();
    }

    public VisibilityChecker<?> getVisibilityChecker() {
        return this._serializationConfig.getDefaultVisibilityChecker();
    }

    public void setVisibilityChecker(VisibilityChecker<?> var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
    }

    public ObjectMapper setVisibility(PropertyAccessor var1, JsonAutoDetect$Visibility var2) {
        this._deserializationConfig = this._deserializationConfig.withVisibility(var1, var2);
        this._serializationConfig = this._serializationConfig.withVisibility(var1, var2);
        return this;
    }

    public SubtypeResolver getSubtypeResolver() {
        return this._subtypeResolver;
    }

    public ObjectMapper setSubtypeResolver(SubtypeResolver var1) {
        this._subtypeResolver = var1;
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public ObjectMapper setAnnotationIntrospector(AnnotationIntrospector var1) {
        this._serializationConfig = this._serializationConfig.with(var1);
        this._deserializationConfig = this._deserializationConfig.with(var1);
        return this;
    }

    public ObjectMapper setPropertyNamingStrategy(PropertyNamingStrategy var1) {
        this._serializationConfig = this._serializationConfig.with(var1);
        this._deserializationConfig = this._deserializationConfig.with(var1);
        return this;
    }

    public ObjectMapper setSerializationInclusion(JsonInclude$Include var1) {
        this._serializationConfig = this._serializationConfig.withSerializationInclusion(var1);
        return this;
    }

    public ObjectMapper enableDefaultTyping() {
        return this.enableDefaultTyping(ObjectMapper$DefaultTyping.OBJECT_AND_NON_CONCRETE);
    }

    public ObjectMapper enableDefaultTyping(ObjectMapper$DefaultTyping var1) {
        return this.enableDefaultTyping(var1, JsonTypeInfo$As.WRAPPER_ARRAY);
    }

    public ObjectMapper enableDefaultTyping(ObjectMapper$DefaultTyping var1, JsonTypeInfo$As var2) {
        ObjectMapper$DefaultTypeResolverBuilder var3 = new ObjectMapper$DefaultTypeResolverBuilder(var1);
        TypeResolverBuilder var4 = var3.init(JsonTypeInfo$Id.CLASS, null);
        var4 = var4.inclusion(var2);
        return this.setDefaultTyping(var4);
    }

    public ObjectMapper enableDefaultTypingAsProperty(ObjectMapper$DefaultTyping var1, String var2) {
        ObjectMapper$DefaultTypeResolverBuilder var3 = new ObjectMapper$DefaultTypeResolverBuilder(var1);
        TypeResolverBuilder var4 = var3.init(JsonTypeInfo$Id.CLASS, null);
        var4 = var4.inclusion(JsonTypeInfo$As.PROPERTY);
        var4 = var4.typeProperty(var2);
        return this.setDefaultTyping(var4);
    }

    public ObjectMapper disableDefaultTyping() {
        return this.setDefaultTyping(null);
    }

    public ObjectMapper setDefaultTyping(TypeResolverBuilder<?> var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public void registerSubtypes(Class<?>... var1) {
        this.getSubtypeResolver().registerSubtypes(var1);
    }

    public void registerSubtypes(NamedType... var1) {
        this.getSubtypeResolver().registerSubtypes(var1);
    }

    public TypeFactory getTypeFactory() {
        return this._typeFactory;
    }

    public ObjectMapper setTypeFactory(TypeFactory var1) {
        this._typeFactory = var1;
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public JavaType constructType(Type var1) {
        return this._typeFactory.constructType(var1);
    }

    public ObjectMapper setNodeFactory(JsonNodeFactory var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        return this;
    }

    public ObjectMapper addHandler(DeserializationProblemHandler var1) {
        this._deserializationConfig = this._deserializationConfig.withHandler(var1);
        return this;
    }

    public ObjectMapper clearProblemHandlers() {
        this._deserializationConfig = this._deserializationConfig.withNoProblemHandlers();
        return this;
    }

    public void setFilters(FilterProvider var1) {
        this._serializationConfig = this._serializationConfig.withFilters(var1);
    }

    @Override
    public JsonFactory getJsonFactory() {
        return this._jsonFactory;
    }

    public ObjectMapper setDateFormat(DateFormat var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public Object setHandlerInstantiator(HandlerInstantiator var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public ObjectMapper setInjectableValues(InjectableValues var1) {
        this._injectableValues = var1;
        return this;
    }

    public ObjectMapper setLocale(Locale var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public ObjectMapper setTimeZone(TimeZone var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public ObjectMapper configure(MapperFeature var1, boolean var2) {
        this._serializationConfig = var2 ? this._serializationConfig.with(var1) : this._serializationConfig.without(var1);
        this._deserializationConfig = var2 ? this._deserializationConfig.with(var1) : this._deserializationConfig.without(var1);
        return this;
    }

    public ObjectMapper configure(SerializationFeature var1, boolean var2) {
        this._serializationConfig = var2 ? this._serializationConfig.with(var1) : this._serializationConfig.without(var1);
        return this;
    }

    public ObjectMapper configure(DeserializationFeature var1, boolean var2) {
        this._deserializationConfig = var2 ? this._deserializationConfig.with(var1) : this._deserializationConfig.without(var1);
        return this;
    }

    public ObjectMapper configure(JsonParser$Feature var1, boolean var2) {
        this._jsonFactory.configure(var1, var2);
        return this;
    }

    public ObjectMapper configure(JsonGenerator$Feature var1, boolean var2) {
        this._jsonFactory.configure(var1, var2);
        return this;
    }

    public ObjectMapper enable(MapperFeature... var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public ObjectMapper disable(MapperFeature... var1) {
        this._deserializationConfig = this._deserializationConfig.without(var1);
        this._serializationConfig = this._serializationConfig.without(var1);
        return this;
    }

    public ObjectMapper enable(DeserializationFeature var1) {
        this._deserializationConfig = this._deserializationConfig.with(var1);
        return this;
    }

    public ObjectMapper enable(DeserializationFeature var1, DeserializationFeature... var2) {
        this._deserializationConfig = this._deserializationConfig.with(var1, var2);
        return this;
    }

    public ObjectMapper disable(DeserializationFeature var1) {
        this._deserializationConfig = this._deserializationConfig.without(var1);
        return this;
    }

    public ObjectMapper disable(DeserializationFeature var1, DeserializationFeature... var2) {
        this._deserializationConfig = this._deserializationConfig.without(var1, var2);
        return this;
    }

    public ObjectMapper enable(SerializationFeature var1) {
        this._serializationConfig = this._serializationConfig.with(var1);
        return this;
    }

    public ObjectMapper enable(SerializationFeature var1, SerializationFeature... var2) {
        this._serializationConfig = this._serializationConfig.with(var1, var2);
        return this;
    }

    public ObjectMapper disable(SerializationFeature var1) {
        this._serializationConfig = this._serializationConfig.without(var1);
        return this;
    }

    public ObjectMapper disable(SerializationFeature var1, SerializationFeature... var2) {
        this._serializationConfig = this._serializationConfig.without(var1, var2);
        return this;
    }

    public boolean isEnabled(MapperFeature var1) {
        return this._serializationConfig.isEnabled(var1);
    }

    public boolean isEnabled(SerializationFeature var1) {
        return this._serializationConfig.isEnabled(var1);
    }

    public boolean isEnabled(DeserializationFeature var1) {
        return this._deserializationConfig.isEnabled(var1);
    }

    public boolean isEnabled(JsonFactory$Feature var1) {
        return this._jsonFactory.isEnabled(var1);
    }

    public boolean isEnabled(JsonParser$Feature var1) {
        return this._jsonFactory.isEnabled(var1);
    }

    public boolean isEnabled(JsonGenerator$Feature var1) {
        return this._jsonFactory.isEnabled(var1);
    }

    public JsonNodeFactory getNodeFactory() {
        return this._deserializationConfig.getNodeFactory();
    }

    @Override
    public <T> T readValue(JsonParser var1, Class<T> var2) {
        return (T)this._readValue(this.getDeserializationConfig(), var1, this._typeFactory.constructType(var2));
    }

    @Override
    public <T> T readValue(JsonParser var1, TypeReference<?> var2) {
        return (T)this._readValue(this.getDeserializationConfig(), var1, this._typeFactory.constructType(var2));
    }

    @Override
    public final <T> T readValue(JsonParser var1, ResolvedType var2) {
        return (T)this._readValue(this.getDeserializationConfig(), var1, (JavaType)var2);
    }

    public <T> T readValue(JsonParser var1, JavaType var2) {
        return (T)this._readValue(this.getDeserializationConfig(), var1, var2);
    }

    @Override
    public <T extends TreeNode> T readTree(JsonParser var1) {
        DeserializationConfig var2 = this.getDeserializationConfig();
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == null) {
            var3 = var1.nextToken();
            if (var3 == null) {
                return null;
            }
        }

        JsonNode var4 = (JsonNode)this._readValue(var2, var1, JSON_NODE_TYPE);
        if (var4 == null) {
            var4 = this.getNodeFactory().nullNode();
        }

        return (T)var4;
    }

    public <T> MappingIterator<T> readValues(JsonParser var1, ResolvedType var2) {
        return this.readValues(var1, (JavaType)var2);
    }

    public <T> MappingIterator<T> readValues(JsonParser var1, JavaType var2) {
        DeserializationConfig var3 = this.getDeserializationConfig();
        DefaultDeserializationContext var4 = this.createDeserializationContext(var1, var3);
        JsonDeserializer var5 = this._findRootDeserializer(var4, var2);
        return new MappingIterator<>(var2, var1, var4, var5, false, null);
    }

    public <T> MappingIterator<T> readValues(JsonParser var1, Class<T> var2) {
        return this.readValues(var1, this._typeFactory.constructType(var2));
    }

    public <T> MappingIterator<T> readValues(JsonParser var1, TypeReference<?> var2) {
        return this.readValues(var1, this._typeFactory.constructType(var2));
    }

    public JsonNode readTree(InputStream var1) {
        JsonNode var2 = (JsonNode)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), JSON_NODE_TYPE);
        return var2 == null ? NullNode.instance : var2;
    }

    public JsonNode readTree(Reader var1) {
        JsonNode var2 = (JsonNode)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), JSON_NODE_TYPE);
        return var2 == null ? NullNode.instance : var2;
    }

    public JsonNode readTree(String var1) {
        JsonNode var2 = (JsonNode)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), JSON_NODE_TYPE);
        return var2 == null ? NullNode.instance : var2;
    }

    public JsonNode readTree(byte[] var1) {
        JsonNode var2 = (JsonNode)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), JSON_NODE_TYPE);
        return var2 == null ? NullNode.instance : var2;
    }

    public JsonNode readTree(File var1) {
        JsonNode var2 = (JsonNode)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), JSON_NODE_TYPE);
        return var2 == null ? NullNode.instance : var2;
    }

    public JsonNode readTree(URL var1) {
        JsonNode var2 = (JsonNode)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), JSON_NODE_TYPE);
        return var2 == null ? NullNode.instance : var2;
    }

    @Override
    public void writeValue(JsonGenerator var1, Object var2) {
        SerializationConfig var3 = this.getSerializationConfig();
        if (var3.isEnabled(SerializationFeature.CLOSE_CLOSEABLE) && var2 instanceof Closeable) {
            this._writeCloseableValue(var1, var2, var3);
        } else {
            this._serializerProvider(var3).serializeValue(var1, var2);
            if (var3.isEnabled(SerializationFeature.FLUSH_AFTER_WRITE_VALUE)) {
                var1.flush();
            }
        }
    }

    public void writeTree(JsonGenerator var1, JsonNode var2) {
        SerializationConfig var3 = this.getSerializationConfig();
        this._serializerProvider(var3).serializeValue(var1, var2);
        if (var3.isEnabled(SerializationFeature.FLUSH_AFTER_WRITE_VALUE)) {
            var1.flush();
        }
    }

    public ObjectNode createObjectNode() {
        return this._deserializationConfig.getNodeFactory().objectNode();
    }

    public ArrayNode createArrayNode() {
        return this._deserializationConfig.getNodeFactory().arrayNode();
    }

    @Override
    public JsonParser treeAsTokens(TreeNode var1) {
        return new TreeTraversingParser((JsonNode)var1, this);
    }

    @Override
    public <T> T treeToValue(TreeNode var1, Class<T> var2) {
        try {
            return (T)(var2 != Object.class && var2.isAssignableFrom(var1.getClass()) ? var1 : this.readValue(this.treeAsTokens(var1), var2));
        } catch (JsonProcessingException var4) {
            throw var4;
        } catch (IOException var5) {
            throw new IllegalArgumentException(var5.getMessage(), var5);
        }
    }

    public <T extends JsonNode> T valueToTree(Object var1) {
        if (var1 == null) {
            return null;
        }

        TokenBuffer var2 = new TokenBuffer(this);

        try {
            this.writeValue(var2, var1);
            JsonParser var4 = var2.asParser();
            JsonNode var3 = this.readTree(var4);
            var4.close();
            return (T)var3;
        } catch (IOException var5) {
            throw new IllegalArgumentException(var5.getMessage(), var5);
        }
    }

    public boolean canSerialize(Class<?> var1) {
        return this._serializerProvider(this.getSerializationConfig()).hasSerializerFor(var1);
    }

    public boolean canDeserialize(JavaType var1) {
        return this.createDeserializationContext(null, this.getDeserializationConfig()).hasValueDeserializerFor(var1);
    }

    public <T> T readValue(File var1, Class<T> var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(File var1, TypeReference var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(File var1, JavaType var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), var2);
    }

    public <T> T readValue(URL var1, Class<T> var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(URL var1, TypeReference var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(URL var1, JavaType var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), var2);
    }

    public <T> T readValue(String var1, Class<T> var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(String var1, TypeReference var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(String var1, JavaType var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), var2);
    }

    public <T> T readValue(Reader var1, Class<T> var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(Reader var1, TypeReference var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(Reader var1, JavaType var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), var2);
    }

    public <T> T readValue(InputStream var1, Class<T> var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(InputStream var1, TypeReference var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(InputStream var1, JavaType var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), var2);
    }

    public <T> T readValue(byte[] var1, Class<T> var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(byte[] var1, int var2, int var3, Class<T> var4) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1, var2, var3), this._typeFactory.constructType(var4));
    }

    public <T> T readValue(byte[] var1, TypeReference var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), this._typeFactory.constructType(var2));
    }

    public <T> T readValue(byte[] var1, int var2, int var3, TypeReference var4) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1, var2, var3), this._typeFactory.constructType(var4));
    }

    public <T> T readValue(byte[] var1, JavaType var2) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1), var2);
    }

    public <T> T readValue(byte[] var1, int var2, int var3, JavaType var4) {
        return (T)this._readMapAndClose(this._jsonFactory.createJsonParser(var1, var2, var3), var4);
    }

    public void writeValue(File var1, Object var2) {
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var1, JsonEncoding.UTF8), var2);
    }

    public void writeValue(OutputStream var1, Object var2) {
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var1, JsonEncoding.UTF8), var2);
    }

    public void writeValue(Writer var1, Object var2) {
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var1), var2);
    }

    public String writeValueAsString(Object var1) {
        SegmentedStringWriter var2 = new SegmentedStringWriter(this._jsonFactory._getBufferRecycler());
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var2), var1);
        return var2.getAndClear();
    }

    public byte[] writeValueAsBytes(Object var1) {
        ByteArrayBuilder var2 = new ByteArrayBuilder(this._jsonFactory._getBufferRecycler());
        this._configAndWriteValue(this._jsonFactory.createJsonGenerator(var2, JsonEncoding.UTF8), var1);
        byte[] var3 = var2.toByteArray();
        var2.release();
        return var3;
    }

    public ObjectWriter writer() {
        return new ObjectWriter(this, this.getSerializationConfig());
    }

    public ObjectWriter writer(SerializationFeature var1) {
        return new ObjectWriter(this, this.getSerializationConfig().with(var1));
    }

    public ObjectWriter writer(SerializationFeature var1, SerializationFeature... var2) {
        return new ObjectWriter(this, this.getSerializationConfig().with(var1, var2));
    }

    public ObjectWriter writer(DateFormat var1) {
        return new ObjectWriter(this, this.getSerializationConfig().with(var1));
    }

    public ObjectWriter writerWithView(Class<?> var1) {
        return new ObjectWriter(this, this.getSerializationConfig().withView(var1));
    }

    public ObjectWriter writerWithType(Class<?> var1) {
        JavaType var2 = var1 == null ? null : this._typeFactory.constructType(var1);
        return new ObjectWriter(this, this.getSerializationConfig(), var2, null);
    }

    public ObjectWriter writerWithType(JavaType var1) {
        return new ObjectWriter(this, this.getSerializationConfig(), var1, null);
    }

    public ObjectWriter writerWithType(TypeReference<?> var1) {
        JavaType var2 = var1 == null ? null : this._typeFactory.constructType(var1);
        return new ObjectWriter(this, this.getSerializationConfig(), var2, null);
    }

    public ObjectWriter writer(PrettyPrinter var1) {
        if (var1 == null) {
            var1 = ObjectWriter.NULL_PRETTY_PRINTER;
        }

        return new ObjectWriter(this, this.getSerializationConfig(), null, var1);
    }

    public ObjectWriter writerWithDefaultPrettyPrinter() {
        return new ObjectWriter(this, this.getSerializationConfig(), null, this._defaultPrettyPrinter());
    }

    public ObjectWriter writer(FilterProvider var1) {
        return new ObjectWriter(this, this.getSerializationConfig().withFilters(var1));
    }

    public ObjectWriter writer(FormatSchema var1) {
        return new ObjectWriter(this, this.getSerializationConfig(), var1);
    }

    public ObjectReader reader() {
        return new ObjectReader(this, this.getDeserializationConfig()).with(this._injectableValues);
    }

    public ObjectReader reader(DeserializationFeature var1) {
        return new ObjectReader(this, this.getDeserializationConfig().with(var1));
    }

    public ObjectReader reader(DeserializationFeature var1, DeserializationFeature... var2) {
        return new ObjectReader(this, this.getDeserializationConfig().with(var1, var2));
    }

    public ObjectReader readerForUpdating(Object var1) {
        JavaType var2 = this._typeFactory.constructType(var1.getClass());
        return new ObjectReader(this, this.getDeserializationConfig(), var2, var1, null, this._injectableValues);
    }

    public ObjectReader reader(JavaType var1) {
        return new ObjectReader(this, this.getDeserializationConfig(), var1, null, null, this._injectableValues);
    }

    public ObjectReader reader(Class<?> var1) {
        return this.reader(this._typeFactory.constructType(var1));
    }

    public ObjectReader reader(TypeReference<?> var1) {
        return this.reader(this._typeFactory.constructType(var1));
    }

    public ObjectReader reader(JsonNodeFactory var1) {
        return new ObjectReader(this, this.getDeserializationConfig()).with(var1);
    }

    public ObjectReader reader(FormatSchema var1) {
        return new ObjectReader(this, this.getDeserializationConfig(), null, null, var1, this._injectableValues);
    }

    public ObjectReader reader(InjectableValues var1) {
        return new ObjectReader(this, this.getDeserializationConfig(), null, null, null, var1);
    }

    public ObjectReader readerWithView(Class<?> var1) {
        return new ObjectReader(this, this.getDeserializationConfig().withView(var1));
    }

    public <T> T convertValue(Object var1, Class<T> var2) {
        if (var1 == null) {
            return null;
        } else {
            return (T)(var2 != Object.class && var2.isAssignableFrom(var1.getClass()) ? var1 : this._convert(var1, this._typeFactory.constructType(var2)));
        }
    }

    public <T> T convertValue(Object var1, TypeReference<?> var2) {
        return this.convertValue(var1, this._typeFactory.constructType(var2));
    }

    public <T> T convertValue(Object var1, JavaType var2) {
        if (var1 == null) {
            return null;
        }

        Class var3 = var2.getRawClass();
        return (T)(var3 != Object.class && !var2.hasGenericTypes() && var3.isAssignableFrom(var1.getClass()) ? var1 : this._convert(var1, var2));
    }

    protected Object _convert(Object var1, JavaType var2) {
        TokenBuffer var3 = new TokenBuffer(this);

        try {
            SerializationConfig var4 = this.getSerializationConfig().without(SerializationFeature.WRAP_ROOT_VALUE);
            this._serializerProvider(var4).serializeValue(var3, var1);
            JsonParser var5 = var3.asParser();
            DeserializationConfig var7 = this.getDeserializationConfig();
            JsonToken var8 = this._initForReading(var5);
            Object var6;
            if (var8 == JsonToken.VALUE_NULL) {
                DefaultDeserializationContext var9 = this.createDeserializationContext(var5, var7);
                var6 = this._findRootDeserializer(var9, var2).getNullValue();
            } else if (var8 != JsonToken.END_ARRAY && var8 != JsonToken.END_OBJECT) {
                DefaultDeserializationContext var12 = this.createDeserializationContext(var5, var7);
                JsonDeserializer var10 = this._findRootDeserializer(var12, var2);
                var6 = var10.deserialize(var5, var12);
            } else {
                var6 = null;
            }

            var5.close();
            return var6;
        } catch (IOException var11) {
            throw new IllegalArgumentException(var11.getMessage(), var11);
        }
    }

    public JsonSchema generateJsonSchema(Class<?> var1) {
        return this._serializerProvider(this.getSerializationConfig()).generateJsonSchema(var1);
    }

    protected DefaultSerializerProvider _serializerProvider(SerializationConfig var1) {
        return this._serializerProvider.createInstance(var1, this._serializerFactory);
    }

    protected PrettyPrinter _defaultPrettyPrinter() {
        return new DefaultPrettyPrinter();
    }

    protected final void _configAndWriteValue(JsonGenerator var1, Object var2) {
        SerializationConfig var3 = this.getSerializationConfig();
        if (var3.isEnabled(SerializationFeature.INDENT_OUTPUT)) {
            var1.useDefaultPrettyPrinter();
        }

        if (var3.isEnabled(SerializationFeature.CLOSE_CLOSEABLE) && var2 instanceof Closeable) {
            this._configAndWriteCloseable(var1, var2, var3);
        } else {
            boolean var4 = false;

            try {
                this._serializerProvider(var3).serializeValue(var1, var2);
                var4 = true;
                var1.close();
            } finally {
                if (!var4) {
                    try {
                        var1.close();
                    } catch (IOException var11) {
                    }
                }
            }
        }
    }

    protected final void _configAndWriteValue(JsonGenerator var1, Object var2, Class<?> var3) {
        SerializationConfig var4 = this.getSerializationConfig().withView(var3);
        if (var4.isEnabled(SerializationFeature.INDENT_OUTPUT)) {
            var1.useDefaultPrettyPrinter();
        }

        if (var4.isEnabled(SerializationFeature.CLOSE_CLOSEABLE) && var2 instanceof Closeable) {
            this._configAndWriteCloseable(var1, var2, var4);
        } else {
            boolean var5 = false;

            try {
                this._serializerProvider(var4).serializeValue(var1, var2);
                var5 = true;
                var1.close();
            } finally {
                if (!var5) {
                    try {
                        var1.close();
                    } catch (IOException var12) {
                    }
                }
            }
        }
    }

    private final void _configAndWriteCloseable(JsonGenerator var1, Object var2, SerializationConfig var3) {
        Closeable var4 = (Closeable)var2;

        try {
            this._serializerProvider(var3).serializeValue(var1, var2);
            JsonGenerator var5 = var1;
            var1 = null;
            var5.close();
            Closeable var6 = var4;
            var4 = null;
            var6.close();
        } finally {
            if (var1 != null) {
                try {
                    var1.close();
                } catch (IOException var15) {
                }
            }

            if (var4 != null) {
                try {
                    var4.close();
                } catch (IOException var14) {
                }
            }
        }
    }

    private final void _writeCloseableValue(JsonGenerator var1, Object var2, SerializationConfig var3) {
        Closeable var4 = (Closeable)var2;

        try {
            this._serializerProvider(var3).serializeValue(var1, var2);
            if (var3.isEnabled(SerializationFeature.FLUSH_AFTER_WRITE_VALUE)) {
                var1.flush();
            }

            Closeable var5 = var4;
            var4 = null;
            var5.close();
        } finally {
            if (var4 != null) {
                try {
                    var4.close();
                } catch (IOException var11) {
                }
            }
        }
    }

    protected final DefaultDeserializationContext createDeserializationContext(JsonParser var1, DeserializationConfig var2) {
        return this._deserializationContext.createInstance(var2, var1, this._injectableValues);
    }

    protected Object _readValue(DeserializationConfig var1, JsonParser var2, JavaType var3) {
        JsonToken var5 = this._initForReading(var2);
        Object var4;
        if (var5 == JsonToken.VALUE_NULL) {
            DefaultDeserializationContext var6 = this.createDeserializationContext(var2, var1);
            var4 = this._findRootDeserializer(var6, var3).getNullValue();
        } else if (var5 != JsonToken.END_ARRAY && var5 != JsonToken.END_OBJECT) {
            DefaultDeserializationContext var8 = this.createDeserializationContext(var2, var1);
            JsonDeserializer var7 = this._findRootDeserializer(var8, var3);
            if (var1.useRootWrapping()) {
                var4 = this._unwrapAndDeserialize(var2, var8, var1, var3, var7);
            } else {
                var4 = var7.deserialize(var2, var8);
            }
        } else {
            var4 = null;
        }

        var2.clearCurrentToken();
        return var4;
    }

    protected Object _readMapAndClose(JsonParser var1, JavaType var2) {
        try {
            JsonToken var4 = this._initForReading(var1);
            Object var3;
            if (var4 == JsonToken.VALUE_NULL) {
                DefaultDeserializationContext var5 = this.createDeserializationContext(var1, this.getDeserializationConfig());
                var3 = this._findRootDeserializer(var5, var2).getNullValue();
            } else if (var4 != JsonToken.END_ARRAY && var4 != JsonToken.END_OBJECT) {
                DeserializationConfig var15 = this.getDeserializationConfig();
                DefaultDeserializationContext var6 = this.createDeserializationContext(var1, var15);
                JsonDeserializer var7 = this._findRootDeserializer(var6, var2);
                if (var15.useRootWrapping()) {
                    var3 = this._unwrapAndDeserialize(var1, var6, var15, var2, var7);
                } else {
                    var3 = var7.deserialize(var1, var6);
                }
            } else {
                var3 = null;
            }

            var1.clearCurrentToken();
            return var3;
        } finally {
            try {
                var1.close();
            } catch (IOException var13) {
            }
        }
    }

    protected JsonToken _initForReading(JsonParser var1) {
        JsonToken var2 = var1.getCurrentToken();
        if (var2 == null) {
            var2 = var1.nextToken();
            if (var2 == null) {
                throw JsonMappingException.from(var1, "No content to map due to end-of-input");
            }
        }

        return var2;
    }

    protected Object _unwrapAndDeserialize(
        JsonParser var1, DeserializationContext var2, DeserializationConfig var3, JavaType var4, JsonDeserializer<Object> var5
    ) {
        String var6 = var3.getRootName();
        if (var6 == null) {
            SerializedString var7 = this._rootNames.findRootName(var4, var3);
            var6 = var7.getValue();
        }

        if (var1.getCurrentToken() != JsonToken.START_OBJECT) {
            throw JsonMappingException.from(var1, "Current token not START_OBJECT (needed to unwrap root name '" + var6 + "'), but " + var1.getCurrentToken());
        } else if (var1.nextToken() != JsonToken.FIELD_NAME) {
            throw JsonMappingException.from(var1, "Current token not FIELD_NAME (to contain expected root name '" + var6 + "'), but " + var1.getCurrentToken());
        } else {
            String var9 = var1.getCurrentName();
            if (!var6.equals(var9)) {
                throw JsonMappingException.from(var1, "Root name '" + var9 + "' does not match expected ('" + var6 + "') for type " + var4);
            } else {
                var1.nextToken();
                Object var8 = var5.deserialize(var1, var2);
                if (var1.nextToken() != JsonToken.END_OBJECT) {
                    throw JsonMappingException.from(
                        var1, "Current token not END_OBJECT (to match wrapper object with root name '" + var6 + "'), but " + var1.getCurrentToken()
                    );
                } else {
                    return var8;
                }
            }
        }
    }

    protected JsonDeserializer<Object> _findRootDeserializer(DeserializationContext var1, JavaType var2) {
        JsonDeserializer var3 = this._rootDeserializers.get(var2);
        if (var3 != null) {
            return var3;
        }

        var3 = var1.findRootValueDeserializer(var2);
        if (var3 == null) {
            throw new JsonMappingException("Can not find a deserializer for type " + var2);
        }

        this._rootDeserializers.put(var2, var3);
        return var3;
    }
}


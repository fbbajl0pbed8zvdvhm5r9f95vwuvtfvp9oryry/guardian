package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.FormatSchema;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonParser$Feature;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.ObjectCodec;
import com.fasterxml.jackson.core.TreeNode;
import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.core.Versioned;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.core.type.ResolvedType;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.cfg.DatabindVersion;
import com.fasterxml.jackson.databind.deser.DefaultDeserializationContext;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.NullNode;
import com.fasterxml.jackson.databind.node.TreeTraversingParser;
import com.fasterxml.jackson.databind.type.SimpleType;
import com.fasterxml.jackson.databind.type.TypeFactory;
import com.fasterxml.jackson.databind.util.RootNameLookup;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.lang.reflect.Type;
import java.net.URL;
import java.util.Iterator;
import java.util.Locale;
import java.util.TimeZone;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ObjectReader extends ObjectCodec implements Versioned {
    private static final JavaType JSON_NODE_TYPE = SimpleType.constructUnsafe(JsonNode.class);
    protected final DeserializationConfig _config;
    protected final DefaultDeserializationContext _context;
    protected final JsonFactory _jsonFactory;
    protected final boolean _unwrapRoot;
    protected final JavaType _valueType;
    protected final Object _valueToUpdate;
    protected final FormatSchema _schema;
    protected final InjectableValues _injectableValues;
    protected final ConcurrentHashMap<JavaType, JsonDeserializer<Object>> _rootDeserializers;
    protected final RootNameLookup _rootNames;

    protected ObjectReader(ObjectMapper var1, DeserializationConfig var2) {
        this(var1, var2, null, null, null, null);
    }

    protected ObjectReader(ObjectMapper var1, DeserializationConfig var2, JavaType var3, Object var4, FormatSchema var5, InjectableValues var6) {
        this._config = var2;
        this._context = var1._deserializationContext;
        this._rootDeserializers = var1._rootDeserializers;
        this._jsonFactory = var1._jsonFactory;
        this._rootNames = var1._rootNames;
        this._valueType = var3;
        this._valueToUpdate = var4;
        if (var4 != null && var3.isArrayType()) {
            throw new IllegalArgumentException("Can not update an array value");
        }

        this._schema = var5;
        this._injectableValues = var6;
        this._unwrapRoot = var2.useRootWrapping();
    }

    protected ObjectReader(ObjectReader var1, DeserializationConfig var2, JavaType var3, Object var4, FormatSchema var5, InjectableValues var6) {
        this._config = var2;
        this._context = var1._context;
        this._rootDeserializers = var1._rootDeserializers;
        this._jsonFactory = var1._jsonFactory;
        this._rootNames = var1._rootNames;
        this._valueType = var3;
        this._valueToUpdate = var4;
        if (var4 != null && var3.isArrayType()) {
            throw new IllegalArgumentException("Can not update an array value");
        }

        this._schema = var5;
        this._injectableValues = var6;
        this._unwrapRoot = var2.useRootWrapping();
    }

    protected ObjectReader(ObjectReader var1, DeserializationConfig var2) {
        this._config = var2;
        this._context = var1._context;
        this._rootDeserializers = var1._rootDeserializers;
        this._jsonFactory = var1._jsonFactory;
        this._rootNames = var1._rootNames;
        this._valueType = var1._valueType;
        this._valueToUpdate = var1._valueToUpdate;
        this._schema = var1._schema;
        this._injectableValues = var1._injectableValues;
        this._unwrapRoot = var2.useRootWrapping();
    }

    @Override
    public Version version() {
        return DatabindVersion.instance.version();
    }

    public ObjectReader with(DeserializationFeature var1) {
        DeserializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader with(DeserializationFeature var1, DeserializationFeature... var2) {
        DeserializationConfig var3 = this._config.with(var1, var2);
        return var3 == this._config ? this : new ObjectReader(this, var3);
    }

    public ObjectReader withFeatures(DeserializationFeature... var1) {
        DeserializationConfig var2 = this._config.withFeatures(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader without(DeserializationFeature var1) {
        DeserializationConfig var2 = this._config.without(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader without(DeserializationFeature var1, DeserializationFeature... var2) {
        DeserializationConfig var3 = this._config.without(var1, var2);
        return var3 == this._config ? this : new ObjectReader(this, var3);
    }

    public ObjectReader withoutFeatures(DeserializationFeature... var1) {
        DeserializationConfig var2 = this._config.withoutFeatures(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader with(InjectableValues var1) {
        return this._injectableValues == var1 ? this : new ObjectReader(this, this._config, this._valueType, this._valueToUpdate, this._schema, var1);
    }

    public ObjectReader with(JsonNodeFactory var1) {
        DeserializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader withRootName(String var1) {
        DeserializationConfig var2 = this._config.withRootName(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader with(FormatSchema var1) {
        return this._schema == var1 ? this : new ObjectReader(this, this._config, this._valueType, this._valueToUpdate, var1, this._injectableValues);
    }

    public ObjectReader withType(JavaType var1) {
        return var1 != null && var1.equals(this._valueType)
            ? this
            : new ObjectReader(this, this._config, var1, this._valueToUpdate, this._schema, this._injectableValues);
    }

    public ObjectReader withType(Class<?> var1) {
        return this.withType(this._config.constructType(var1));
    }

    public ObjectReader withType(Type var1) {
        return this.withType(this._config.getTypeFactory().constructType(var1));
    }

    public ObjectReader withType(TypeReference<?> var1) {
        return this.withType(this._config.getTypeFactory().constructType(var1.getType()));
    }

    public ObjectReader withValueToUpdate(Object var1) {
        if (var1 == this._valueToUpdate) {
            return this;
        }

        if (var1 == null) {
            throw new IllegalArgumentException("cat not update null value");
        }

        JavaType var2 = this._valueType == null ? this._config.constructType(var1.getClass()) : this._valueType;
        return new ObjectReader(this, this._config, var2, var1, this._schema, this._injectableValues);
    }

    public ObjectReader withView(Class<?> var1) {
        DeserializationConfig var2 = this._config.withView(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader with(Locale var1) {
        DeserializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public ObjectReader with(TimeZone var1) {
        DeserializationConfig var2 = this._config.with(var1);
        return var2 == this._config ? this : new ObjectReader(this, var2);
    }

    public boolean isEnabled(DeserializationFeature var1) {
        return this._config.isEnabled(var1);
    }

    public boolean isEnabled(MapperFeature var1) {
        return this._config.isEnabled(var1);
    }

    public boolean isEnabled(JsonParser$Feature var1) {
        return this._jsonFactory.isEnabled(var1);
    }

    @Override
    public JsonFactory getJsonFactory() {
        return this._jsonFactory;
    }

    public TypeFactory getTypeFactory() {
        return this._config.getTypeFactory();
    }

    public <T> T readValue(JsonParser var1) {
        return (T)this._bind(var1);
    }

    @Override
    public <T> T readValue(JsonParser var1, Class<T> var2) {
        return this.withType(var2).readValue(var1);
    }

    @Override
    public <T> T readValue(JsonParser var1, TypeReference<?> var2) {
        return this.withType(var2).readValue(var1);
    }

    @Override
    public <T> T readValue(JsonParser var1, ResolvedType var2) {
        return this.withType((JavaType)var2).readValue(var1);
    }

    public <T> T readValue(JsonParser var1, JavaType var2) {
        return this.withType(var2).readValue(var1);
    }

    @Override
    public <T extends TreeNode> T readTree(JsonParser var1) {
        return (T)this._bindAsTree(var1);
    }

    @Override
    public <T> Iterator<T> readValues(JsonParser var1, Class<T> var2) {
        return this.withType(var2).readValues(var1);
    }

    @Override
    public <T> Iterator<T> readValues(JsonParser var1, TypeReference<?> var2) {
        return this.withType(var2).readValues(var1);
    }

    @Override
    public <T> Iterator<T> readValues(JsonParser var1, ResolvedType var2) {
        return this.readValues(var1, (JavaType)var2);
    }

    public <T> Iterator<T> readValues(JsonParser var1, JavaType var2) {
        return this.withType(var2).readValues(var1);
    }

    public <T> T readValue(InputStream var1) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1));
    }

    public <T> T readValue(Reader var1) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1));
    }

    public <T> T readValue(String var1) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1));
    }

    public <T> T readValue(byte[] var1) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1));
    }

    public <T> T readValue(byte[] var1, int var2, int var3) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1, var2, var3));
    }

    public <T> T readValue(File var1) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1));
    }

    public <T> T readValue(URL var1) {
        return (T)this._bindAndClose(this._jsonFactory.createJsonParser(var1));
    }

    public <T> T readValue(JsonNode var1) {
        return (T)this._bindAndClose(this.treeAsTokens(var1));
    }

    public JsonNode readTree(InputStream var1) {
        return this._bindAndCloseAsTree(this._jsonFactory.createJsonParser(var1));
    }

    public JsonNode readTree(Reader var1) {
        return this._bindAndCloseAsTree(this._jsonFactory.createJsonParser(var1));
    }

    public JsonNode readTree(String var1) {
        return this._bindAndCloseAsTree(this._jsonFactory.createJsonParser(var1));
    }

    public <T> MappingIterator<T> readValues(JsonParser var1) {
        DefaultDeserializationContext var2 = this.createDeserializationContext(var1, this._config);
        return new MappingIterator<>(this._valueType, var1, var2, this._findRootDeserializer(var2, this._valueType), false, this._valueToUpdate);
    }

    public <T> MappingIterator<T> readValues(InputStream var1) {
        JsonParser var2 = this._jsonFactory.createJsonParser(var1);
        if (this._schema != null) {
            var2.setSchema(this._schema);
        }

        DefaultDeserializationContext var3 = this.createDeserializationContext(var2, this._config);
        return new MappingIterator<>(this._valueType, var2, var3, this._findRootDeserializer(var3, this._valueType), true, this._valueToUpdate);
    }

    public <T> MappingIterator<T> readValues(Reader var1) {
        JsonParser var2 = this._jsonFactory.createJsonParser(var1);
        if (this._schema != null) {
            var2.setSchema(this._schema);
        }

        DefaultDeserializationContext var3 = this.createDeserializationContext(var2, this._config);
        return new MappingIterator<>(this._valueType, var2, var3, this._findRootDeserializer(var3, this._valueType), true, this._valueToUpdate);
    }

    public <T> MappingIterator<T> readValues(String var1) {
        JsonParser var2 = this._jsonFactory.createJsonParser(var1);
        if (this._schema != null) {
            var2.setSchema(this._schema);
        }

        DefaultDeserializationContext var3 = this.createDeserializationContext(var2, this._config);
        return new MappingIterator<>(this._valueType, var2, var3, this._findRootDeserializer(var3, this._valueType), true, this._valueToUpdate);
    }

    public <T> MappingIterator<T> readValues(byte[] var1, int var2, int var3) {
        JsonParser var4 = this._jsonFactory.createJsonParser(var1, var2, var3);
        if (this._schema != null) {
            var4.setSchema(this._schema);
        }

        DefaultDeserializationContext var5 = this.createDeserializationContext(var4, this._config);
        return new MappingIterator<>(this._valueType, var4, var5, this._findRootDeserializer(var5, this._valueType), true, this._valueToUpdate);
    }

    public final <T> MappingIterator<T> readValues(byte[] var1) {
        return this.readValues(var1, 0, var1.length);
    }

    public <T> MappingIterator<T> readValues(File var1) {
        JsonParser var2 = this._jsonFactory.createJsonParser(var1);
        if (this._schema != null) {
            var2.setSchema(this._schema);
        }

        DefaultDeserializationContext var3 = this.createDeserializationContext(var2, this._config);
        return new MappingIterator<>(this._valueType, var2, var3, this._findRootDeserializer(var3, this._valueType), true, this._valueToUpdate);
    }

    public <T> MappingIterator<T> readValues(URL var1) {
        JsonParser var2 = this._jsonFactory.createJsonParser(var1);
        if (this._schema != null) {
            var2.setSchema(this._schema);
        }

        DefaultDeserializationContext var3 = this.createDeserializationContext(var2, this._config);
        return new MappingIterator<>(this._valueType, var2, var3, this._findRootDeserializer(var3, this._valueType), true, this._valueToUpdate);
    }

    protected final DefaultDeserializationContext createDeserializationContext(JsonParser var1, DeserializationConfig var2) {
        return this._context.createInstance(var2, var1, this._injectableValues);
    }

    protected Object _bind(JsonParser var1) {
        JsonToken var3 = _initForReading(var1);
        Object var2;
        if (var3 == JsonToken.VALUE_NULL) {
            if (this._valueToUpdate == null) {
                DefaultDeserializationContext var4 = this.createDeserializationContext(var1, this._config);
                var2 = this._findRootDeserializer(var4, this._valueType).getNullValue();
            } else {
                var2 = this._valueToUpdate;
            }
        } else if (var3 != JsonToken.END_ARRAY && var3 != JsonToken.END_OBJECT) {
            DefaultDeserializationContext var6 = this.createDeserializationContext(var1, this._config);
            JsonDeserializer var5 = this._findRootDeserializer(var6, this._valueType);
            if (this._unwrapRoot) {
                var2 = this._unwrapAndDeserialize(var1, var6, this._valueType, var5);
            } else if (this._valueToUpdate == null) {
                var2 = var5.deserialize(var1, var6);
            } else {
                var5.deserialize(var1, var6, this._valueToUpdate);
                var2 = this._valueToUpdate;
            }
        } else {
            var2 = this._valueToUpdate;
        }

        var1.clearCurrentToken();
        return var2;
    }

    protected Object _bindAndClose(JsonParser var1) {
        if (this._schema != null) {
            var1.setSchema(this._schema);
        }

        try {
            JsonToken var3 = _initForReading(var1);
            Object var2;
            if (var3 == JsonToken.VALUE_NULL) {
                if (this._valueToUpdate == null) {
                    DefaultDeserializationContext var4 = this.createDeserializationContext(var1, this._config);
                    var2 = this._findRootDeserializer(var4, this._valueType).getNullValue();
                } else {
                    var2 = this._valueToUpdate;
                }
            } else if (var3 != JsonToken.END_ARRAY && var3 != JsonToken.END_OBJECT) {
                DefaultDeserializationContext var13 = this.createDeserializationContext(var1, this._config);
                JsonDeserializer var5 = this._findRootDeserializer(var13, this._valueType);
                if (this._unwrapRoot) {
                    var2 = this._unwrapAndDeserialize(var1, var13, this._valueType, var5);
                } else if (this._valueToUpdate == null) {
                    var2 = var5.deserialize(var1, var13);
                } else {
                    var5.deserialize(var1, var13, this._valueToUpdate);
                    var2 = this._valueToUpdate;
                }
            } else {
                var2 = this._valueToUpdate;
            }

            return var2;
        } finally {
            try {
                var1.close();
            } catch (IOException var11) {
            }
        }
    }

    protected JsonNode _bindAsTree(JsonParser var1) {
        JsonToken var3 = _initForReading(var1);
        JsonNode var2;
        if (var3 != JsonToken.VALUE_NULL && var3 != JsonToken.END_ARRAY && var3 != JsonToken.END_OBJECT) {
            DefaultDeserializationContext var4 = this.createDeserializationContext(var1, this._config);
            JsonDeserializer var5 = this._findRootDeserializer(var4, JSON_NODE_TYPE);
            if (this._unwrapRoot) {
                var2 = (JsonNode)this._unwrapAndDeserialize(var1, var4, JSON_NODE_TYPE, var5);
            } else {
                var2 = (JsonNode)var5.deserialize(var1, var4);
            }
        } else {
            var2 = NullNode.instance;
        }

        var1.clearCurrentToken();
        return var2;
    }

    protected JsonNode _bindAndCloseAsTree(JsonParser var1) {
        if (this._schema != null) {
            var1.setSchema(this._schema);
        }

        try {
            return this._bindAsTree(var1);
        } finally {
            try {
                var1.close();
            } catch (IOException var9) {
            }
        }
    }

    protected static JsonToken _initForReading(JsonParser var0) {
        JsonToken var1 = var0.getCurrentToken();
        if (var1 == null) {
            var1 = var0.nextToken();
            if (var1 == null) {
                throw JsonMappingException.from(var0, "No content to map due to end-of-input");
            }
        }

        return var1;
    }

    protected JsonDeserializer<Object> _findRootDeserializer(DeserializationContext var1, JavaType var2) {
        if (var2 == null) {
            throw new JsonMappingException("No value type configured for ObjectReader");
        }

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

    protected Object _unwrapAndDeserialize(JsonParser var1, DeserializationContext var2, JavaType var3, JsonDeserializer<Object> var4) {
        String var5 = this._config.getRootName();
        if (var5 == null) {
            SerializedString var6 = this._rootNames.findRootName(var3, this._config);
            var5 = var6.getValue();
        }

        if (var1.getCurrentToken() != JsonToken.START_OBJECT) {
            throw JsonMappingException.from(var1, "Current token not START_OBJECT (needed to unwrap root name '" + var5 + "'), but " + var1.getCurrentToken());
        }

        if (var1.nextToken() != JsonToken.FIELD_NAME) {
            throw JsonMappingException.from(var1, "Current token not FIELD_NAME (to contain expected root name '" + var5 + "'), but " + var1.getCurrentToken());
        }

        String var8 = var1.getCurrentName();
        if (!var5.equals(var8)) {
            throw JsonMappingException.from(var1, "Root name '" + var8 + "' does not match expected ('" + var5 + "') for type " + var3);
        }

        var1.nextToken();
        Object var7;
        if (this._valueToUpdate == null) {
            var7 = var4.deserialize(var1, var2);
        } else {
            var4.deserialize(var1, var2, this._valueToUpdate);
            var7 = this._valueToUpdate;
        }

        if (var1.nextToken() != JsonToken.END_OBJECT) {
            throw JsonMappingException.from(
                var1, "Current token not END_OBJECT (to match wrapper object with root name '" + var5 + "'), but " + var1.getCurrentToken()
            );
        } else {
            return var7;
        }
    }

    public JsonNode createArrayNode() {
        return this._config.getNodeFactory().arrayNode();
    }

    public JsonNode createObjectNode() {
        return this._config.getNodeFactory().objectNode();
    }

    @Override
    public JsonParser treeAsTokens(TreeNode var1) {
        return new TreeTraversingParser((JsonNode)var1, this);
    }

    @Override
    public <T> T treeToValue(TreeNode var1, Class<T> var2) {
        try {
            return this.readValue(this.treeAsTokens(var1), var2);
        } catch (JsonProcessingException var4) {
            throw var4;
        } catch (IOException var5) {
            throw new IllegalArgumentException(var5.getMessage(), var5);
        }
    }

    @Override
    public void writeValue(JsonGenerator var1, Object var2) {
        throw new UnsupportedOperationException("Not implemented for ObjectReader");
    }
}


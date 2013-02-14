package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.JsonSerializer$None;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.cfg.HandlerInstantiator;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.impl.WritableObjectId;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DefaultSerializerProvider extends SerializerProvider {
    protected IdentityHashMap<Object, WritableObjectId> _seenObjectIds;
    protected ArrayList<ObjectIdGenerator<?>> _objectIdGenerators;

    protected DefaultSerializerProvider() {
    }

    protected DefaultSerializerProvider(SerializerProvider var1, SerializationConfig var2, SerializerFactory var3) {
        super(var1, var2, var3);
    }

    public abstract DefaultSerializerProvider createInstance(SerializationConfig serializationConfig, SerializerFactory serializerFactory);

    public void serializeValue(JsonGenerator var1, Object var2) {
        JsonSerializer var3;
        boolean var4;
        if (var2 == null) {
            var3 = this.getDefaultNullValueSerializer();
            var4 = false;
        } else {
            Class var5 = var2.getClass();
            var3 = this.findTypedValueSerializer(var5, true, null);
            String var6 = this._config.getRootName();
            if (var6 == null) {
                var4 = this._config.isEnabled(SerializationFeature.WRAP_ROOT_VALUE);
                if (var4) {
                    var1.writeStartObject();
                    var1.writeFieldName(this._rootNames.findRootName(var2.getClass(), this._config));
                }
            } else if (var6.length() == 0) {
                var4 = false;
            } else {
                var4 = true;
                var1.writeStartObject();
                var1.writeFieldName(var6);
            }
        }

        try {
            var3.serialize(var2, var1, this);
            if (var4) {
                var1.writeEndObject();
            }
        } catch (IOException var7) {
            throw var7;
        } catch (Exception var8) {
            String var9 = var8.getMessage();
            if (var9 == null) {
                var9 = "[no message for " + var8.getClass().getName() + "]";
            }

            throw new JsonMappingException(var9, var8);
        }
    }

    public void serializeValue(JsonGenerator var1, Object var2, JavaType var3) {
        boolean var4;
        JsonSerializer var5;
        if (var2 == null) {
            var5 = this.getDefaultNullValueSerializer();
            var4 = false;
        } else {
            if (!var3.getRawClass().isAssignableFrom(var2.getClass())) {
                this._reportIncompatibleRootType(var2, var3);
            }

            var5 = this.findTypedValueSerializer(var3, true, null);
            var4 = this._config.isEnabled(SerializationFeature.WRAP_ROOT_VALUE);
            if (var4) {
                var1.writeStartObject();
                var1.writeFieldName(this._rootNames.findRootName(var3, this._config));
            }
        }

        try {
            var5.serialize(var2, var1, this);
            if (var4) {
                var1.writeEndObject();
            }
        } catch (IOException var8) {
            throw var8;
        } catch (Exception var9) {
            String var7 = var9.getMessage();
            if (var7 == null) {
                var7 = "[no message for " + var9.getClass().getName() + "]";
            }

            throw new JsonMappingException(var7, var9);
        }
    }

    public JsonSchema generateJsonSchema(Class<?> var1) {
        if (var1 == null) {
            throw new IllegalArgumentException("A class must be provided");
        } else {
            JsonSerializer var2 = this.findValueSerializer(var1, null);
            JsonNode var3 = var2 instanceof SchemaAware ? ((SchemaAware)var2).getSchema(this, null) : JsonSchema.getDefaultSchemaNode();
            if (!(var3 instanceof ObjectNode)) {
                throw new IllegalArgumentException("Class " + var1.getName() + " would not be serialized as a JSON object and therefore has no schema");
            } else {
                return new JsonSchema((ObjectNode)var3);
            }
        }
    }

    public boolean hasSerializerFor(Class<?> var1) {
        return this._findExplicitUntypedSerializer(var1, null) != null;
    }

    public int cachedSerializersCount() {
        return this._serializerCache.size();
    }

    public void flushCachedSerializers() {
        this._serializerCache.flush();
    }

    @Override
    public ObjectIdGenerator<?> objectIdGeneratorInstance(Annotated var1, ObjectIdInfo var2) {
        Class var3 = var2.getGeneratorType();
        HandlerInstantiator var4 = this._config.getHandlerInstantiator();
        ObjectIdGenerator var5;
        if (var4 != null) {
            var5 = var4.objectIdGeneratorInstance(this._config, var1, var3);
        } else {
            var5 = ClassUtil.createInstance(var3, this._config.canOverrideAccessModifiers());
        }

        return var5.forScope(var2.getScope());
    }

    @Override
    public WritableObjectId findObjectId(Object var1, ObjectIdGenerator<?> var2) {
        if (this._seenObjectIds == null) {
            this._seenObjectIds = new IdentityHashMap<>();
        } else {
            WritableObjectId var3 = this._seenObjectIds.get(var1);
            if (var3 != null) {
                return var3;
            }
        }

        ObjectIdGenerator var7 = null;
        if (this._objectIdGenerators == null) {
            this._objectIdGenerators = new ArrayList<>(8);
        } else {
            int var4 = 0;

            for (int var5 = this._objectIdGenerators.size(); var4 < var5; var4++) {
                ObjectIdGenerator var6 = this._objectIdGenerators.get(var4);
                if (var6.canUseFor(var2)) {
                    var7 = var6;
                    break;
                }
            }
        }

        if (var7 == null) {
            var7 = var2.newForSerialization(this);
            this._objectIdGenerators.add(var7);
        }

        WritableObjectId var8 = new WritableObjectId(var7);
        this._seenObjectIds.put(var1, var8);
        return var8;
    }

    @Override
    public JsonSerializer<Object> serializerInstance(Annotated var1, Object var2) {
        if (var2 == null) {
            return null;
        }

        JsonSerializer var3;
        if (var2 instanceof JsonSerializer) {
            var3 = (JsonSerializer)var2;
        } else {
            if (!(var2 instanceof Class)) {
                throw new IllegalStateException(
                    "AnnotationIntrospector returned serializer definition of type "
                        + var2.getClass().getName()
                        + "; expected type JsonSerializer or Class<JsonSerializer> instead"
                );
            }

            Class var4 = (Class)var2;
            if (var4 == JsonSerializer$None.class || var4 == NoClass.class) {
                return null;
            }

            if (!JsonSerializer.class.isAssignableFrom(var4)) {
                throw new IllegalStateException("AnnotationIntrospector returned Class " + var4.getName() + "; expected Class<JsonSerializer>");
            }

            HandlerInstantiator var5 = this._config.getHandlerInstantiator();
            if (var5 != null) {
                var3 = var5.serializerInstance(this._config, var1, var4);
            } else {
                var3 = ClassUtil.createInstance(var4, this._config.canOverrideAccessModifiers());
            }
        }

        return this._handleResolvable(var3);
    }
}


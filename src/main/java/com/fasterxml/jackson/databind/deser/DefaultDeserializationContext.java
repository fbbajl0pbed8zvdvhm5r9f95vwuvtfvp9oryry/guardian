package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.annotation.ObjectIdGenerator$IdKey;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.InjectableValues;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonDeserializer$None;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.KeyDeserializer$None;
import com.fasterxml.jackson.databind.annotation.NoClass;
import com.fasterxml.jackson.databind.cfg.HandlerInstantiator;
import com.fasterxml.jackson.databind.deser.impl.ReadableObjectId;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.ObjectIdInfo;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.util.LinkedHashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class DefaultDeserializationContext extends DeserializationContext {
    protected LinkedHashMap _objectIds;

    protected DefaultDeserializationContext(DeserializerFactory var1, DeserializerCache var2) {
        super(var1, var2);
    }

    protected DefaultDeserializationContext(DefaultDeserializationContext var1, DeserializationConfig var2, JsonParser var3, InjectableValues var4) {
        super(var1, var2, var3, var4);
    }

    protected DefaultDeserializationContext(DefaultDeserializationContext var1, DeserializerFactory var2) {
        super(var1, var2);
    }

    @Override
    public ReadableObjectId findObjectId(Object var1, ObjectIdGenerator var2) {
        ObjectIdGenerator$IdKey var3 = var2.key(var1);
        if (this._objectIds == null) {
            this._objectIds = new LinkedHashMap();
        } else {
            ReadableObjectId var4 = (ReadableObjectId)this._objectIds.get(var3);
            if (var4 != null) {
                return var4;
            }
        }

        ReadableObjectId var5 = new ReadableObjectId(var1);
        this._objectIds.put(var3, var5);
        return var5;
    }

    @Override
    public ObjectIdGenerator objectIdGeneratorInstance(Annotated var1, ObjectIdInfo var2) {
        Class var3 = var2.getGeneratorType();
        HandlerInstantiator var4 = this._config.getHandlerInstantiator();
        ObjectIdGenerator var5;
        if (var4 != null) {
            var5 = var4.objectIdGeneratorInstance(this._config, var1, var3);
        } else {
            var5 = (ObjectIdGenerator)ClassUtil.createInstance(var3, this._config.canOverrideAccessModifiers());
        }

        return var5.forScope(var2.getScope());
    }

    @Override
    public JsonDeserializer deserializerInstance(Annotated var1, Object var2) {
        if (var2 == null) {
            return null;
        }

        JsonDeserializer var3;
        if (var2 instanceof JsonDeserializer) {
            var3 = (JsonDeserializer)var2;
        } else {
            if (!(var2 instanceof Class)) {
                throw new IllegalStateException(
                    "AnnotationIntrospector returned deserializer definition of type "
                        + var2.getClass().getName()
                        + "; expected type JsonDeserializer or Class<JsonDeserializer> instead"
                );
            }

            Class var4 = (Class)var2;
            if (var4 == JsonDeserializer$None.class || var4 == NoClass.class) {
                return null;
            }

            if (!JsonDeserializer.class.isAssignableFrom(var4)) {
                throw new IllegalStateException("AnnotationIntrospector returned Class " + var4.getName() + "; expected Class<JsonDeserializer>");
            }

            HandlerInstantiator var5 = this._config.getHandlerInstantiator();
            if (var5 != null) {
                var3 = var5.deserializerInstance(this._config, var1, var4);
            } else {
                var3 = (JsonDeserializer)ClassUtil.createInstance(var4, this._config.canOverrideAccessModifiers());
            }
        }

        if (var3 instanceof ResolvableDeserializer) {
            ((ResolvableDeserializer)var3).resolve(this);
        }

        return var3;
    }

    @Override
    public final KeyDeserializer keyDeserializerInstance(Annotated var1, Object var2) {
        if (var2 == null) {
            return null;
        }

        KeyDeserializer var3;
        if (var2 instanceof KeyDeserializer) {
            var3 = (KeyDeserializer)var2;
        } else {
            if (!(var2 instanceof Class)) {
                throw new IllegalStateException(
                    "AnnotationIntrospector returned key deserializer definition of type "
                        + var2.getClass().getName()
                        + "; expected type KeyDeserializer or Class<KeyDeserializer> instead"
                );
            }

            Class var4 = (Class)var2;
            if (var4 == KeyDeserializer$None.class || var4 == NoClass.class) {
                return null;
            }

            if (!KeyDeserializer.class.isAssignableFrom(var4)) {
                throw new IllegalStateException("AnnotationIntrospector returned Class " + var4.getName() + "; expected Class<KeyDeserializer>");
            }

            HandlerInstantiator var5 = this._config.getHandlerInstantiator();
            if (var5 != null) {
                var3 = var5.keyDeserializerInstance(this._config, var1, var4);
            } else {
                var3 = (KeyDeserializer)ClassUtil.createInstance(var4, this._config.canOverrideAccessModifiers());
            }
        }

        if (var3 instanceof ResolvableDeserializer) {
            ((ResolvableDeserializer)var3).resolve(this);
        }

        return var3;
    }

    public abstract DefaultDeserializationContext with(DeserializerFactory deserializerFactory);

    public abstract DefaultDeserializationContext createInstance(
        DeserializationConfig deserializationConfig, JsonParser jsonParser, InjectableValues injectableValues
    );
}


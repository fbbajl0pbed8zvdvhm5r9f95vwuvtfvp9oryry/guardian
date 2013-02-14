package com.fasterxml.jackson.databind.module;

import com.fasterxml.jackson.core.Version;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.Module$SetupContext;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.jsontype.NamedType;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleModule extends Module {
    protected final String _name;
    protected final Version _version;
    protected SimpleSerializers _serializers = null;
    protected SimpleDeserializers _deserializers = null;
    protected SimpleSerializers _keySerializers = null;
    protected SimpleKeyDeserializers _keyDeserializers = null;
    protected SimpleAbstractTypeResolver _abstractTypes = null;
    protected SimpleValueInstantiators _valueInstantiators = null;
    protected HashMap<Class<?>, Class<?>> _mixins = null;
    protected LinkedHashSet<NamedType> _subtypes = null;

    public SimpleModule() {
        this._name = "SimpleModule-" + System.identityHashCode(this);
        this._version = Version.unknownVersion();
    }

    public SimpleModule(String var1) {
        this(var1, Version.unknownVersion());
    }

    public SimpleModule(Version var1) {
        this._name = var1.getArtifactId();
        this._version = var1;
    }

    public SimpleModule(String var1, Version var2) {
        this._name = var1;
        this._version = var2;
    }

    public void setSerializers(SimpleSerializers var1) {
        this._serializers = var1;
    }

    public void setDeserializers(SimpleDeserializers var1) {
        this._deserializers = var1;
    }

    public void setKeySerializers(SimpleSerializers var1) {
        this._keySerializers = var1;
    }

    public void setKeyDeserializers(SimpleKeyDeserializers var1) {
        this._keyDeserializers = var1;
    }

    public void setAbstractTypes(SimpleAbstractTypeResolver var1) {
        this._abstractTypes = var1;
    }

    public void setValueInstantiators(SimpleValueInstantiators var1) {
        this._valueInstantiators = var1;
    }

    public SimpleModule addSerializer(JsonSerializer<?> var1) {
        if (this._serializers == null) {
            this._serializers = new SimpleSerializers();
        }

        this._serializers.addSerializer(var1);
        return this;
    }

    public <T> SimpleModule addSerializer(Class<? extends T> var1, JsonSerializer<T> var2) {
        if (this._serializers == null) {
            this._serializers = new SimpleSerializers();
        }

        this._serializers.addSerializer(var1, var2);
        return this;
    }

    public <T> SimpleModule addKeySerializer(Class<? extends T> var1, JsonSerializer<T> var2) {
        if (this._keySerializers == null) {
            this._keySerializers = new SimpleSerializers();
        }

        this._keySerializers.addSerializer(var1, var2);
        return this;
    }

    public <T> SimpleModule addDeserializer(Class<T> var1, JsonDeserializer<? extends T> var2) {
        if (this._deserializers == null) {
            this._deserializers = new SimpleDeserializers();
        }

        this._deserializers.addDeserializer(var1, var2);
        return this;
    }

    public SimpleModule addKeyDeserializer(Class<?> var1, KeyDeserializer var2) {
        if (this._keyDeserializers == null) {
            this._keyDeserializers = new SimpleKeyDeserializers();
        }

        this._keyDeserializers.addDeserializer(var1, var2);
        return this;
    }

    public <T> SimpleModule addAbstractTypeMapping(Class<T> var1, Class<? extends T> var2) {
        if (this._abstractTypes == null) {
            this._abstractTypes = new SimpleAbstractTypeResolver();
        }

        this._abstractTypes = this._abstractTypes.addMapping(var1, var2);
        return this;
    }

    public SimpleModule addValueInstantiator(Class<?> var1, ValueInstantiator var2) {
        if (this._valueInstantiators == null) {
            this._valueInstantiators = new SimpleValueInstantiators();
        }

        this._valueInstantiators = this._valueInstantiators.addValueInstantiator(var1, var2);
        return this;
    }

    public SimpleModule registerSubtypes(Class<?>... var1) {
        if (this._subtypes == null) {
            this._subtypes = new LinkedHashSet<>(Math.max(16, var1.length));
        }

        for (Class var5 : var1) {
            this._subtypes.add(new NamedType(var5));
        }

        return this;
    }

    public SimpleModule registerSubtypes(NamedType... var1) {
        if (this._subtypes == null) {
            this._subtypes = new LinkedHashSet<>(Math.max(16, var1.length));
        }

        for (NamedType var5 : var1) {
            this._subtypes.add(var5);
        }

        return this;
    }

    public SimpleModule setMixInAnnotation(Class<?> var1, Class<?> var2) {
        if (this._mixins == null) {
            this._mixins = new HashMap<>();
        }

        this._mixins.put(var1, var2);
        return this;
    }

    @Override
    public String getModuleName() {
        return this._name;
    }

    @Override
    public void setupModule(Module$SetupContext var1) {
        if (this._serializers != null) {
            var1.addSerializers(this._serializers);
        }

        if (this._deserializers != null) {
            var1.addDeserializers(this._deserializers);
        }

        if (this._keySerializers != null) {
            var1.addKeySerializers(this._keySerializers);
        }

        if (this._keyDeserializers != null) {
            var1.addKeyDeserializers(this._keyDeserializers);
        }

        if (this._abstractTypes != null) {
            var1.addAbstractTypeResolver(this._abstractTypes);
        }

        if (this._valueInstantiators != null) {
            var1.addValueInstantiators(this._valueInstantiators);
        }

        if (this._subtypes != null && this._subtypes.size() > 0) {
            var1.registerSubtypes(this._subtypes.toArray(new NamedType[this._subtypes.size()]));
        }

        if (this._mixins != null) {
            for (Entry var3 : this._mixins.entrySet()) {
                var1.setMixInAnnotations((Class<?>)var3.getKey(), (Class<?>)var3.getValue());
            }
        }
    }

    @Override
    public Version version() {
        return this._version;
    }
}


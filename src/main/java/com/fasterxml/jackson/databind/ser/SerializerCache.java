package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.impl.ReadOnlyClassToSerializerMap;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SerializerCache {
    private HashMap<SerializerCache$TypeKey, JsonSerializer<Object>> _sharedMap = new HashMap<>(64);
    private ReadOnlyClassToSerializerMap _readOnlyMap = null;

    public ReadOnlyClassToSerializerMap getReadOnlyLookupMap() {
        ReadOnlyClassToSerializerMap var1;
        synchronized (this) {
            var1 = this._readOnlyMap;
            if (var1 == null) {
                this._readOnlyMap = var1 = ReadOnlyClassToSerializerMap.from(this._sharedMap);
            }
        }

        return var1.instance();
    }

    public synchronized int size() {
        return this._sharedMap.size();
    }

    public JsonSerializer<Object> untypedValueSerializer(Class<?> var1) {
        synchronized (this) {
            return this._sharedMap.get(new SerializerCache$TypeKey(var1, false));
        }
    }

    public JsonSerializer<Object> untypedValueSerializer(JavaType var1) {
        synchronized (this) {
            return this._sharedMap.get(new SerializerCache$TypeKey(var1, false));
        }
    }

    public JsonSerializer<Object> typedValueSerializer(JavaType var1) {
        synchronized (this) {
            return this._sharedMap.get(new SerializerCache$TypeKey(var1, true));
        }
    }

    public JsonSerializer<Object> typedValueSerializer(Class<?> var1) {
        synchronized (this) {
            return this._sharedMap.get(new SerializerCache$TypeKey(var1, true));
        }
    }

    public void addTypedSerializer(JavaType var1, JsonSerializer<Object> var2) {
        synchronized (this) {
            if (this._sharedMap.put(new SerializerCache$TypeKey(var1, true), var2) == null) {
                this._readOnlyMap = null;
            }
        }
    }

    public void addTypedSerializer(Class<?> var1, JsonSerializer<Object> var2) {
        synchronized (this) {
            if (this._sharedMap.put(new SerializerCache$TypeKey(var1, true), var2) == null) {
                this._readOnlyMap = null;
            }
        }
    }

    public void addAndResolveNonTypedSerializer(Class<?> var1, JsonSerializer<Object> var2, SerializerProvider var3) {
        synchronized (this) {
            if (this._sharedMap.put(new SerializerCache$TypeKey(var1, false), var2) == null) {
                this._readOnlyMap = null;
            }

            if (var2 instanceof ResolvableSerializer) {
                ((ResolvableSerializer)var2).resolve(var3);
            }
        }
    }

    public void addAndResolveNonTypedSerializer(JavaType var1, JsonSerializer<Object> var2, SerializerProvider var3) {
        synchronized (this) {
            if (this._sharedMap.put(new SerializerCache$TypeKey(var1, false), var2) == null) {
                this._readOnlyMap = null;
            }

            if (var2 instanceof ResolvableSerializer) {
                ((ResolvableSerializer)var2).resolve(var3);
            }
        }
    }

    public synchronized void flush() {
        this._sharedMap.clear();
    }
}


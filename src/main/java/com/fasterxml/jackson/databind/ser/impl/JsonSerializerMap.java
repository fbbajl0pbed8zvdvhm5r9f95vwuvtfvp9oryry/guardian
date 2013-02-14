package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ser.SerializerCache$TypeKey;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JsonSerializerMap {
    private final JsonSerializerMap$Bucket[] _buckets;
    private final int _size;

    public JsonSerializerMap(Map<SerializerCache$TypeKey, JsonSerializer<Object>> var1) {
        int var2 = findSize(var1.size());
        this._size = var2;
        int var3 = var2 - 1;
        JsonSerializerMap$Bucket[] var4 = new JsonSerializerMap$Bucket[var2];

        for (Entry var6 : var1.entrySet()) {
            SerializerCache$TypeKey var7 = (SerializerCache$TypeKey)var6.getKey();
            int var8 = var7.hashCode() & var3;
            var4[var8] = new JsonSerializerMap$Bucket(var4[var8], var7, (JsonSerializer<Object>)var6.getValue());
        }

        this._buckets = var4;
    }

    private static final int findSize(int var0) {
        int var1 = var0 <= 64 ? var0 + var0 : var0 + (var0 >> 2);
        byte var2 = 8;

        while (var2 < var1) {
            var2 += var2;
        }

        return var2;
    }

    public int size() {
        return this._size;
    }

    public JsonSerializer<Object> find(SerializerCache$TypeKey var1) {
        int var2 = var1.hashCode() & this._buckets.length - 1;
        JsonSerializerMap$Bucket var3 = this._buckets[var2];
        if (var3 == null) {
            return null;
        }

        if (var1.equals(var3.key)) {
            return var3.value;
        }

        while ((var3 = var3.next) != null) {
            if (var1.equals(var3.key)) {
                return var3.value;
            }
        }

        return null;
    }
}


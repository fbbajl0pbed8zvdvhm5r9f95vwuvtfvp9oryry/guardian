package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertySerializerMap$Multi extends PropertySerializerMap {
    private static final int MAX_ENTRIES = 8;
    private final PropertySerializerMap$TypeAndSerializer[] _entries;

    public PropertySerializerMap$Multi(PropertySerializerMap$TypeAndSerializer[] var1) {
        this._entries = var1;
    }

    @Override
    public JsonSerializer<Object> serializerFor(Class<?> var1) {
        int var2 = 0;

        for (int var3 = this._entries.length; var2 < var3; var2++) {
            PropertySerializerMap$TypeAndSerializer var4 = this._entries[var2];
            if (var4.type == var1) {
                return var4.serializer;
            }
        }

        return null;
    }

    @Override
    public PropertySerializerMap newWith(Class<?> var1, JsonSerializer<Object> var2) {
        int var3 = this._entries.length;
        if (var3 == 8) {
            return this;
        }

        PropertySerializerMap$TypeAndSerializer[] var4 = new PropertySerializerMap$TypeAndSerializer[var3 + 1];
        System.arraycopy(this._entries, 0, var4, 0, var3);
        var4[var3] = new PropertySerializerMap$TypeAndSerializer(var1, var2);
        return new PropertySerializerMap$Multi(var4);
    }
}


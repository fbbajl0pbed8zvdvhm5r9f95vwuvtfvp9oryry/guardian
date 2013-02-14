package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ser.SerializerCache$TypeKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class JsonSerializerMap$Bucket {
    public final SerializerCache$TypeKey key;
    public final JsonSerializer<Object> value;
    public final JsonSerializerMap$Bucket next;

    public JsonSerializerMap$Bucket(JsonSerializerMap$Bucket var1, SerializerCache$TypeKey var2, JsonSerializer<Object> var3) {
        this.next = var1;
        this.key = var2;
        this.value = var3;
    }
}


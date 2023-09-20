package net.minecraft.server.packs.metadata;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.Util;

public interface MetadataSectionType<T> extends MetadataSectionSerializer<T> {
    JsonObject toJson(T data);

    static <T> MetadataSectionType<T> fromCodec(final String name, final Codec<T> codec) {
        return new MetadataSectionType<T>() {
            @Override
            public String getMetadataSectionName() {
                return name;
            }

            @Override
            public T fromJson(JsonObject json) {
                return Util.getOrThrow(codec.parse(JsonOps.INSTANCE, json), JsonParseException::new);
            }

            @Override
            public JsonObject toJson(T data) {
                return Util.getOrThrow(codec.encodeStart(JsonOps.INSTANCE, data), IllegalArgumentException::new).getAsJsonObject();
            }
        };
    }
}


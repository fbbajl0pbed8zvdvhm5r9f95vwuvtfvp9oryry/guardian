package net.minecraft.server.packs.metadata;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

public interface MetadataSectionType<T> extends MetadataSectionSerializer<T> {
    JsonObject toJson(T var1);

    static <T> MetadataSectionType<T> fromCodec(final String string, final Codec<T> codec) {
        return new MetadataSectionType<T>() {
            public String getMetadataSectionName() {
                return string;
            }

            public T fromJson(JsonObject jsonObject) {
                return codec.parse(JsonOps.INSTANCE, jsonObject).getOrThrow(false, (stringx) -> {
                });
            }

            public JsonObject toJson(T object) {
                return ((JsonElement)codec.encodeStart(JsonOps.INSTANCE, object).getOrThrow(false, (stringx) -> {
                })).getAsJsonObject();
            }
        };
    }
}


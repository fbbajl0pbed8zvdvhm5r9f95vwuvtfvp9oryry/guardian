package net.minecraft.server.packs.metadata;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.Util;

public interface MetadataSectionType<T> extends MetadataSectionSerializer<T> {
    JsonObject toJson(T var1);

    static <T> MetadataSectionType<T> fromCodec(final String string, final Codec<T> codec) {
        return new MetadataSectionType<T>() {
            public String getMetadataSectionName() {
                return string;
            }

            public T fromJson(JsonObject jsonObject) {
                return Util.getOrThrow(codec.parse(JsonOps.INSTANCE, jsonObject), JsonParseException::new);
            }

            public JsonObject toJson(T object) {
                return ((JsonElement)Util.getOrThrow(codec.encodeStart(JsonOps.INSTANCE, object), IllegalArgumentException::new)).getAsJsonObject();
            }
        };
    }
}


package net.minecraft.core;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import java.util.HashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.JavaOps;

public class Cloner<T> {
    private final Codec<T> directCodec;

    Cloner(Codec<T> directCodec) {
        this.directCodec = directCodec;
    }

    public T clone(T object, HolderLookup.Provider lookupProvider1, HolderLookup.Provider lookupProvider2) {
        DynamicOps<Object> dynamicOps = RegistryOps.create(JavaOps.INSTANCE, lookupProvider1);
        DynamicOps<Object> dynamicOps2 = RegistryOps.create(JavaOps.INSTANCE, lookupProvider2);
        Object object2 = Util.getOrThrow(
            this.directCodec.encodeStart(dynamicOps, object), exception -> new IllegalStateException("Failed to encode: " + exception)
        );
        return Util.getOrThrow(this.directCodec.parse(dynamicOps2, object2), exception -> new IllegalStateException("Failed to decode: " + exception));
    }

    public static class Factory {
        private final Map<ResourceKey<? extends Registry<?>>, Cloner<?>> codecs = new HashMap<>();

        public <T> Cloner.Factory addCodec(ResourceKey<? extends Registry<? extends T>> registryKey, Codec<T> codec) {
            this.codecs.put(registryKey, new Cloner<>(codec));
            return this;
        }

        @Nullable
        public <T> Cloner<T> cloner(ResourceKey<? extends Registry<? extends T>> registryKey) {
            return (Cloner<T>)this.codecs.get(registryKey);
        }
    }
}


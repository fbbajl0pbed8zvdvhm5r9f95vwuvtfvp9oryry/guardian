package net.minecraft.resources;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;

public class RegistryWriteOps<T> extends DelegatingOps<T> {
    private final RegistryAccess registryAccess;

    public static <T> RegistryWriteOps<T> create(DynamicOps<T> ops, RegistryAccess dynamicRegistries) {
        return new RegistryWriteOps<>(ops, dynamicRegistries);
    }

    private RegistryWriteOps(DynamicOps<T> dynamicOps, RegistryAccess registryAccess) {
        super(dynamicOps);
        this.registryAccess = registryAccess;
    }

    protected <E> DataResult<T> encode(E instance, T prefix, ResourceKey<? extends Registry<E>> registryKey, Codec<E> mapCodec) {
        Optional<WritableRegistry<E>> optional = this.registryAccess.ownedRegistry(registryKey);
        if (optional.isPresent()) {
            WritableRegistry<E> writableRegistry = optional.get();
            Optional<ResourceKey<E>> optional2 = writableRegistry.getResourceKey(instance);
            if (optional2.isPresent()) {
                ResourceKey<E> resourceKey = optional2.get();
                return ResourceLocation.CODEC.encode(resourceKey.location(), this.delegate, prefix);
            }
        }

        return mapCodec.encode(instance, this, prefix);
    }
}


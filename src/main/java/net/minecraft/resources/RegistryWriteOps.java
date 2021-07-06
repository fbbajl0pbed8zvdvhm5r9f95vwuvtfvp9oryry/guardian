package net.minecraft.resources;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.WritableRegistry;

/**
 * A {@link DelegatingOps} which uses a backing {@link RegistryAccess} to write elements.
 */
public class RegistryWriteOps<T> extends DelegatingOps<T> {
    private final RegistryAccess registryAccess;

    public static <T> RegistryWriteOps<T> create(DynamicOps<T> delegate, RegistryAccess registryAccess) {
        return new RegistryWriteOps<>(delegate, registryAccess);
    }

    private RegistryWriteOps(DynamicOps<T> delegate, RegistryAccess registryAccess) {
        super(delegate);
        this.registryAccess = registryAccess;
    }

    /**
     * Encodes an element of a given registry.
     * Since the registry key needs to be provided in order to know what registry to encode the element into, this cannot override the {@code encode} method in {@link DelegatingOps}.
     * Instead, callers that use this ops (such as {@link net.minecraft.resources.RegistryFileCodec}) are forced to {@code instanceof} check if the ops is a {@code RegistryWriteOps} and call the specialized {@code encode} method instead.
     * 
     * @param element The object to encode, optionally, an element in a registry
     * @param registryKey The registry in which the element may be found.
     * @param elementCodec A direct codec to serialize an element. If the registry key does not exist in the held {@link #registryAccess}, or the element does not exist in the registry, this will be used as the fallback encoder.
     */
    protected <E> DataResult<T> encode(E element, T prefix, ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec) {
        Optional<WritableRegistry<E>> optional = this.registryAccess.ownedRegistry(registryKey);
        if (optional.isPresent()) {
            WritableRegistry<E> writableRegistry = optional.get();
            Optional<ResourceKey<E>> optional2 = writableRegistry.getResourceKey(element);
            if (optional2.isPresent()) {
                ResourceKey<E> resourceKey = optional2.get();
                return ResourceLocation.CODEC.encode(resourceKey.location(), this.delegate, prefix);
            }
        }

        return elementCodec.encode(element, this, prefix);
    }
}


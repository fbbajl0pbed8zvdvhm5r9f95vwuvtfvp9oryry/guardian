package net.minecraft.resources;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;

public final class RegistryDataPackCodec<E> implements Codec<MappedRegistry<E>> {
    private final Codec<MappedRegistry<E>> directCodec;
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<E> elementCodec;

    public static <E> RegistryDataPackCodec<E> create(ResourceKey<? extends Registry<E>> registryKey, Lifecycle lifecycle, Codec<E> elementCodec) {
        return new RegistryDataPackCodec<>(registryKey, lifecycle, elementCodec);
    }

    private RegistryDataPackCodec(ResourceKey<? extends Registry<E>> registryKey, Lifecycle lifecycle, Codec<E> elementCodec) {
        this.directCodec = MappedRegistry.directCodec(registryKey, lifecycle, elementCodec);
        this.registryKey = registryKey;
        this.elementCodec = elementCodec;
    }

    public <T> DataResult<T> encode(MappedRegistry<E> input, DynamicOps<T> ops, T prefix) {
        return this.directCodec.encode(input, ops, prefix);
    }

    @Override
    public <T> DataResult<Pair<MappedRegistry<E>, T>> decode(DynamicOps<T> ops, T input) {
        DataResult<Pair<MappedRegistry<E>, T>> dataResult = this.directCodec.decode(ops, input);
        return ops instanceof RegistryReadOps
            ? dataResult.flatMap(
                result -> ((RegistryReadOps)ops)
                    .decodeElements(result.getFirst(), this.registryKey, this.elementCodec)
                    .map(registry -> Pair.of((MappedRegistry<E>)registry, (T)result.getSecond()))
            )
            : dataResult;
    }

    @Override
    public String toString() {
        return "RegistryDataPackCodec[" + this.directCodec + " " + this.registryKey + " " + this.elementCodec + "]";
    }
}


package net.minecraft.resources;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;

public final class RegistryFileCodec<E> implements Codec<Supplier<E>> {
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<E> elementCodec;
    private final boolean allowInline;

    public static <E> RegistryFileCodec<E> create(ResourceKey<? extends Registry<E>> registryKey, Codec<E> codec) {
        return create(registryKey, codec, true);
    }

    /**
     * Gets the codecs for all registry objects
     */
    public static <E> Codec<List<Supplier<E>>> homogeneousList(ResourceKey<? extends Registry<E>> registryKey, Codec<E> registryKeyCodec) {
        return Codec.either(
                create(registryKey, registryKeyCodec, false).listOf(), registryKeyCodec.<Supplier<>>xmap(object -> () -> object, Supplier::get).listOf()
            )
            .xmap(either -> either.map(list -> (List<Supplier<E>>)list, list -> (List<Supplier<E>>)list), Either::left);
    }

    private static <E> RegistryFileCodec<E> create(ResourceKey<? extends Registry<E>> registryKey, Codec<E> registryKeyCodec, boolean allowInlineDefinitions) {
        return new RegistryFileCodec<>(registryKey, registryKeyCodec, allowInlineDefinitions);
    }

    private RegistryFileCodec(ResourceKey<? extends Registry<E>> resourceKey, Codec<E> codec, boolean bl) {
        this.registryKey = resourceKey;
        this.elementCodec = codec;
        this.allowInline = bl;
    }

    public <T> DataResult<T> encode(Supplier<E> supplier, DynamicOps<T> dynamicOps, T object) {
        return dynamicOps instanceof RegistryWriteOps
            ? ((RegistryWriteOps)dynamicOps).encode(supplier.get(), object, this.registryKey, this.elementCodec)
            : this.elementCodec.encode(supplier.get(), dynamicOps, object);
    }

    @Override
    public <T> DataResult<Pair<Supplier<E>, T>> decode(DynamicOps<T> dynamicOps, T object) {
        return dynamicOps instanceof RegistryReadOps
            ? ((RegistryReadOps)dynamicOps).decodeElement(object, this.registryKey, this.elementCodec, this.allowInline)
            : this.elementCodec.decode(dynamicOps, object).map(pair -> pair.mapFirst(objectx -> () -> (E)objectx));
    }

    @Override
    public String toString() {
        return "RegistryFileCodec[" + this.registryKey + " " + this.elementCodec + "]";
    }
}


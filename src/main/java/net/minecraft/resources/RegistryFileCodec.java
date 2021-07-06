package net.minecraft.resources;

import com.mojang.datafixers.util.Either;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;

/**
 * A codec that wraps a single element, or "file", within a registry. Possibly allows inline definitions, and always falls back to the element codec (and thus writing the registry element inline) if it fails to decode from the registry.
 */
public final class RegistryFileCodec<E> implements Codec<Supplier<E>> {
    private final ResourceKey<? extends Registry<E>> registryKey;
    private final Codec<E> elementCodec;
    private final boolean allowInline;

    /**
     * Creates a codec for a single registry element, which is held as an un-resolved {@code Supplier<E>}. Both inline definitions of the object, and references to an existing registry element id are allowed.
     * 
     * @param registryKey The registry which elements may belong to.
     * @param elementCodec The codec used to decode either inline definitions, or elements before entering them into the registry.
     */
    public static <E> RegistryFileCodec<E> create(ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec) {
        return create(registryKey, elementCodec, true);
    }

    /**
     * Creates a codec of registry elements, represented as un-resolved {@code Supplier<E>}s. This list can consist of either:
     * <ol>
     * <li>A list of registry element ids, which are resolved by the registry ops and element codec into registered elements.</li>
     * <li>A list of inline definitions of registry elements, which are not registered.</li>
     * </ol>
     * Due to a deficiency of {@link com.mojang.serialization.codecs.EitherCodec}, when the first fails to resolve a single element, this will instead fallback to trying to interpret the list as a list of inline definitions. And will <strong>not report the earlier error</strong>, instead reporting that the list consists of elements that are "Not a JSON object".
     * 
     * @param registryKey The registry which elements may belong to.
     * @param elementCodec The codec used to decode either inline definitions, or elements before entering them into the registry.
     */
    public static <E> Codec<List<Supplier<E>>> homogeneousList(ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec) {
        return Codec.either(create(registryKey, elementCodec, false).listOf(), elementCodec.<Supplier<>>xmap(element -> () -> element, Supplier::get).listOf())
            .xmap(either -> either.map(elements -> (List<Supplier<E>>)elements, elements -> (List<Supplier<E>>)elements), Either::left);
    }

    private static <E> RegistryFileCodec<E> create(ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec, boolean allowInline) {
        return new RegistryFileCodec<>(registryKey, elementCodec, allowInline);
    }

    private RegistryFileCodec(ResourceKey<? extends Registry<E>> registryKey, Codec<E> elementCodec, boolean allowInline) {
        this.registryKey = registryKey;
        this.elementCodec = elementCodec;
        this.allowInline = allowInline;
    }

    public <T> DataResult<T> encode(Supplier<E> input, DynamicOps<T> ops, T prefix) {
        return ops instanceof RegistryWriteOps
            ? ((RegistryWriteOps)ops).encode(input.get(), prefix, this.registryKey, this.elementCodec)
            : this.elementCodec.encode(input.get(), ops, prefix);
    }

    @Override
    public <T> DataResult<Pair<Supplier<E>, T>> decode(DynamicOps<T> ops, T input) {
        return ops instanceof RegistryReadOps
            ? ((RegistryReadOps)ops).decodeElement(input, this.registryKey, this.elementCodec, this.allowInline)
            : this.elementCodec.decode(ops, input).map(result -> result.mapFirst(element -> () -> (E)element));
    }

    @Override
    public String toString() {
        return "RegistryFileCodec[" + this.registryKey + " " + this.elementCodec + "]";
    }
}


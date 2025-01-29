package net.minecraft.registry;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.entry.RegistryEntry;

public record RegistryPair<T>(Either<RegistryEntry<T>, RegistryKey<T>> contents) {
    public RegistryPair(RegistryEntry<T> entry) {
        this(Either.left(entry));
    }

    public RegistryPair(RegistryKey<T> key) {
        this(Either.right(key));
    }

    public static <T> Codec<RegistryPair<T>> createCodec(RegistryKey<Registry<T>> registryRef, Codec<RegistryEntry<T>> entryCodec) {
        return Codec.either(
                entryCodec,
                RegistryKey.createCodec(registryRef)
                    .comapFlatMap(registryKey -> DataResult.error(() -> "Cannot parse as key without registry"), Function.identity())
            )
            .xmap(RegistryPair::new, RegistryPair::contents);
    }

    public static <T> PacketCodec<RegistryByteBuf, RegistryPair<T>> createPacketCodec(
        RegistryKey<Registry<T>> registryRef, PacketCodec<RegistryByteBuf, RegistryEntry<T>> entryPacketCodec
    ) {
        return PacketCodec.tuple(PacketCodecs.either(entryPacketCodec, RegistryKey.createPacketCodec(registryRef)), RegistryPair::contents, RegistryPair::new);
    }

    public Optional<T> getValue(Registry<T> registry) {
        return this.contents.map(entry -> Optional.of(entry.value()), registry::getOptionalValue);
    }

    public Optional<RegistryEntry<T>> getEntry(RegistryWrapper.WrapperLookup registries) {
        return this.contents.map(Optional::of, key -> registries.getOptionalEntry((RegistryKey<T>)key).map(entry -> (RegistryEntry<T>)entry));
    }

    public Optional<RegistryKey<T>> getKey() {
        return this.contents.map(RegistryEntry::getKey, Optional::of);
    }
}


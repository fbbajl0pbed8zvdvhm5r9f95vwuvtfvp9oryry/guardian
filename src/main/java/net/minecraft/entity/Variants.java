package net.minecraft.entity;

import java.util.Optional;
import net.minecraft.registry.DynamicRegistryManager;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import net.minecraft.util.Identifier;

public class Variants {
    public static final String VARIANT_NBT_KEY = "variant";

    public static <T> RegistryEntry<T> getOrDefaultOrThrow(DynamicRegistryManager registries, RegistryKey<T> variantKey) {
        Registry<T> registry = registries.getOrThrow(variantKey.getRegistryRef());
        return registry.getOptional(variantKey).or(registry::getDefaultEntry).orElseThrow();
    }

    public static <T> RegistryEntry<T> getDefaultOrThrow(DynamicRegistryManager registries, RegistryKey<? extends Registry<T>> registryRef) {
        return registries.getOrThrow(registryRef).getDefaultEntry().orElseThrow();
    }

    public static <T> void writeVariantToNbt(WriteView view, RegistryEntry<T> variantEntry) {
        variantEntry.getKey().ifPresent(key -> view.put("variant", Identifier.CODEC, key.getValue()));
    }

    public static <T> Optional<RegistryEntry<T>> readVariantFromNbt(ReadView view, RegistryKey<? extends Registry<T>> registryRef) {
        return view.read("variant", Identifier.CODEC).map(id -> RegistryKey.of(registryRef, id)).flatMap(view.getRegistries()::getOptionalEntry);
    }
}


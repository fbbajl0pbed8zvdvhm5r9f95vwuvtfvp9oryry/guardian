package net.minecraft.world.entity.variant;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class VariantUtils {
    public static final String TAG_VARIANT = "variant";

    public static <T> Holder<T> getDefaultOrAny(RegistryAccess registryAccess, ResourceKey<T> resourceKey) {
        Registry<T> registry = registryAccess.lookupOrThrow(resourceKey.registryKey());
        return registry.get(resourceKey).or(registry::getAny).orElseThrow();
    }

    public static <T> Holder<T> getAny(RegistryAccess registryAccess, ResourceKey<? extends Registry<T>> resourceKey) {
        return registryAccess.lookupOrThrow(resourceKey).getAny().orElseThrow();
    }

    public static <T> void writeVariant(CompoundTag compoundTag, Holder<T> holder) {
        holder.unwrapKey().ifPresent(resourceKey -> compoundTag.store("variant", ResourceLocation.CODEC, resourceKey.location()));
    }

    public static <T> Optional<Holder<T>> readVariant(CompoundTag compoundTag, RegistryAccess registryAccess, ResourceKey<? extends Registry<T>> resourceKey) {
        return compoundTag.read("variant", ResourceLocation.CODEC)
            .map(resourceLocation -> ResourceKey.create(resourceKey, resourceLocation))
            .flatMap(registryAccess::get);
    }
}


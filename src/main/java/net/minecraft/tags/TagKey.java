package net.minecraft.tags;

import com.google.common.collect.Interner;
import com.google.common.collect.Interners;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public record TagKey<T>(ResourceKey<? extends Registry<T>> registry, ResourceLocation location) {
    private static final Interner<TagKey<?>> VALUES = Interners.newStrongInterner();

    /** @deprecated */
    @Deprecated
    public TagKey(ResourceKey<? extends Registry<T>> resourceKey, ResourceLocation resourceLocation) {
        this.registry = resourceKey;
        this.location = resourceLocation;
    }

    public static <T> Codec<TagKey<T>> codec(ResourceKey<? extends Registry<T>> resourceKey) {
        return ResourceLocation.CODEC.xmap((resourceLocation) -> {
            return create(resourceKey, resourceLocation);
        }, TagKey::location);
    }

    public static <T> Codec<TagKey<T>> hashedCodec(ResourceKey<? extends Registry<T>> resourceKey) {
        return Codec.STRING.comapFlatMap((string) -> {
            return string.startsWith("#") ? ResourceLocation.read(string.substring(1)).map((resourceLocation) -> {
                return create(resourceKey, resourceLocation);
            }) : DataResult.error("Not a tag id");
        }, (tagKey) -> {
            return "#" + tagKey.location;
        });
    }

    public static <T> TagKey<T> create(ResourceKey<? extends Registry<T>> resourceKey, ResourceLocation resourceLocation) {
        return (TagKey)VALUES.intern(new TagKey(resourceKey, resourceLocation));
    }

    public String toString() {
        ResourceLocation var10000 = this.registry.location();
        return "TagKey[" + var10000 + " / " + this.location + "]";
    }

    public ResourceKey<? extends Registry<T>> registry() {
        return this.registry;
    }

    public ResourceLocation location() {
        return this.location;
    }
}


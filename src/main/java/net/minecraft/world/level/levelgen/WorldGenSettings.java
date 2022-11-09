package net.minecraft.world.level.levelgen;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;

public record WorldGenSettings(WorldOptions options, WorldDimensions dimensions) {
    public static final Codec<WorldGenSettings> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(WorldOptions.CODEC.forGetter(WorldGenSettings::options), WorldDimensions.CODEC.forGetter(WorldGenSettings::dimensions)).apply(instance, (App)instance.stable(WorldGenSettings::new));
    });

    public WorldGenSettings(WorldOptions worldOptions, WorldDimensions worldDimensions) {
        this.options = worldOptions;
        this.dimensions = worldDimensions;
    }

    public static <T> DataResult<T> encode(DynamicOps<T> dynamicOps, WorldOptions worldOptions, WorldDimensions worldDimensions) {
        return CODEC.encodeStart(dynamicOps, new WorldGenSettings(worldOptions, worldDimensions));
    }

    public static <T> DataResult<T> encode(DynamicOps<T> dynamicOps, WorldOptions worldOptions, RegistryAccess registryAccess) {
        return encode(dynamicOps, worldOptions, new WorldDimensions(registryAccess.registryOrThrow(Registries.LEVEL_STEM)));
    }

    public WorldOptions options() {
        return this.options;
    }

    public WorldDimensions dimensions() {
        return this.dimensions;
    }
}


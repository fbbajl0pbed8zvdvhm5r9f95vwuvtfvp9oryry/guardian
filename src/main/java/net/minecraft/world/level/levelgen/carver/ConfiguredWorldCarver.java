package net.minecraft.world.level.levelgen.carver;

import com.mojang.serialization.Codec;
import java.util.function.Function;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;

public record ConfiguredWorldCarver<WC extends CarverConfiguration>(WorldCarver<WC> worldCarver, WC config) {
    public static final Codec<ConfiguredWorldCarver<?>> DIRECT_CODEC;
    public static final Codec<Holder<ConfiguredWorldCarver<?>>> CODEC;
    public static final Codec<HolderSet<ConfiguredWorldCarver<?>>> LIST_CODEC;

    public ConfiguredWorldCarver(WorldCarver<WC> worldCarver, WC carverConfiguration) {
        this.worldCarver = worldCarver;
        this.config = carverConfiguration;
    }

    public boolean isStartChunk(RandomSource randomSource) {
        return this.worldCarver.isStartChunk(this.config, randomSource);
    }

    public boolean carve(CarvingContext carvingContext, ChunkAccess chunkAccess, Function<BlockPos, Holder<Biome>> function, RandomSource randomSource, Aquifer aquifer, ChunkPos chunkPos, CarvingMask carvingMask) {
        return SharedConstants.debugVoidTerrain(chunkAccess.getPos()) ? false : this.worldCarver.carve(carvingContext, this.config, chunkAccess, function, randomSource, aquifer, chunkPos, carvingMask);
    }

    public WorldCarver<WC> worldCarver() {
        return this.worldCarver;
    }

    public WC config() {
        return this.config;
    }

    static {
        DIRECT_CODEC = BuiltInRegistries.CARVER.byNameCodec().dispatch((configuredWorldCarver) -> {
            return configuredWorldCarver.worldCarver;
        }, WorldCarver::configuredCodec);
        CODEC = RegistryFileCodec.create(Registries.CONFIGURED_CARVER, DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registries.CONFIGURED_CARVER, DIRECT_CODEC);
    }
}


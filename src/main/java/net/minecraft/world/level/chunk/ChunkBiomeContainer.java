package net.minecraft.world.level.chunk;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.IdMap;
import net.minecraft.core.QuartPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.dimension.DimensionType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ChunkBiomeContainer implements BiomeManager.NoiseBiomeSource {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int WIDTH_BITS = Mth.ceillog2(16) - 2;
    private static final int HORIZONTAL_MASK = (1 << WIDTH_BITS) - 1;
    public static final int MAX_SIZE = 1 << WIDTH_BITS + WIDTH_BITS + DimensionType.BITS_FOR_Y - 2;
    private final IdMap<Biome> biomeRegistry;
    private final Biome[] biomes;
    private final int quartMinY;
    private final int quartHeight;

    protected ChunkBiomeContainer(IdMap<Biome> biomeRegistry, LevelHeightAccessor level, Biome[] biomes) {
        this.biomeRegistry = biomeRegistry;
        this.biomes = biomes;
        this.quartMinY = QuartPos.fromBlock(level.getMinBuildHeight());
        this.quartHeight = QuartPos.fromBlock(level.getHeight()) - 1;
    }

    public ChunkBiomeContainer(IdMap<Biome> biomeRegistry, LevelHeightAccessor level, int[] biomes) {
        this(biomeRegistry, level, new Biome[biomes.length]);
        int i = -1;

        for (int j = 0; j < this.biomes.length; j++) {
            int k = biomes[j];
            Biome biome = biomeRegistry.byId(k);
            if (biome == null) {
                if (i == -1) {
                    i = j;
                }

                this.biomes[j] = biomeRegistry.byId(0);
            } else {
                this.biomes[j] = biome;
            }
        }

        if (i != -1) {
            LOGGER.warn("Invalid biome data received, starting from {}: {}", i, Arrays.toString(biomes));
        }
    }

    public ChunkBiomeContainer(IdMap<Biome> biomeRegistry, LevelHeightAccessor level, ChunkPos pos, BiomeSource biomeSource) {
        this(biomeRegistry, level, pos, biomeSource, null);
    }

    public ChunkBiomeContainer(IdMap<Biome> biomeRegistry, LevelHeightAccessor level, ChunkPos pos, BiomeSource biomeSource, @Nullable int[] biomes) {
        this(biomeRegistry, level, new Biome[(1 << WIDTH_BITS + WIDTH_BITS) * ceilDiv(level.getHeight(), 4)]);
        int i = QuartPos.fromBlock(pos.getMinBlockX());
        int j = this.quartMinY;
        int k = QuartPos.fromBlock(pos.getMinBlockZ());

        for (int l = 0; l < this.biomes.length; l++) {
            if (biomes != null && l < biomes.length) {
                this.biomes[l] = biomeRegistry.byId(biomes[l]);
            }

            if (this.biomes[l] == null) {
                this.biomes[l] = generateBiomeForIndex(biomeSource, i, j, k, l);
            }
        }
    }

    private static int ceilDiv(int i, int j) {
        return (i + j - 1) / j;
    }

    private static Biome generateBiomeForIndex(BiomeSource source, int x, int y, int z, int index) {
        int i = index & HORIZONTAL_MASK;
        int j = index >> WIDTH_BITS + WIDTH_BITS;
        int k = index >> WIDTH_BITS & HORIZONTAL_MASK;
        return source.getNoiseBiome(x + i, y + j, z + k);
    }

    public int[] writeBiomes() {
        int[] is = new int[this.biomes.length];

        for (int i = 0; i < this.biomes.length; i++) {
            is[i] = this.biomeRegistry.getId(this.biomes[i]);
        }

        return is;
    }

    /**
     * Gets the biome at the given quart positions.
     * Note that the coordinates passed into this method are 1/4 the scale of block coordinates. The noise biome is then used by the {@link net.minecraft.world.level.biome.BiomeZoomer} to produce a biome for each unique position, whilst only saving the biomes once per each 4x4x4 cube.
     */
    @Override
    public Biome getNoiseBiome(int x, int y, int z) {
        int i = x & HORIZONTAL_MASK;
        int j = Mth.clamp(y - this.quartMinY, 0, this.quartHeight);
        int k = z & HORIZONTAL_MASK;
        return this.biomes[j << WIDTH_BITS + WIDTH_BITS | k << WIDTH_BITS | i];
    }
}


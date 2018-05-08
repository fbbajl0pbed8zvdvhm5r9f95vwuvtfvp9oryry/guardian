package net.minecraft.world.biome.source;

import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.biome.source.settings.TheEndBiomeSourceSettings;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.noise.SimplexNoise;
import net.minecraft.world.gen.structure.StructureFeature;

public class TheEndBiomeSource extends BiomeSource {
    private final SimplexNoise islands;
    private final WorldGenRandom random;
    private final Biome[] possibleBiomes = new Biome[]{
        Biomes.SKY, Biomes.SKY_ISLAND_HIGH, Biomes.SKY_ISLAND_MEDIUM, Biomes.SKY_ISLAND_LOW, Biomes.SKY_ISLAND_BARREN
    };

    public TheEndBiomeSource(TheEndBiomeSourceSettings theEndBiomeSourceSettings) {
        this.random = new WorldGenRandom(theEndBiomeSourceSettings.getSeed());
        this.random.consumeCount(17292);
        this.islands = new SimplexNoise(this.random);
    }

    @Nullable
    @Override
    public Biome getBiome(BlockPos blockPos, @Nullable Biome biome) {
        return this.getBiome(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    private Biome getBiome(int i, int j) {
        if ((long)i * i + (long)j * j <= 4096L) {
            return Biomes.SKY;
        } else {
            float f = this.getHeight(i, j, 1, 1);
            if (f > 40.0F) {
                return Biomes.SKY_ISLAND_HIGH;
            } else if (f >= 0.0F) {
                return Biomes.SKY_ISLAND_MEDIUM;
            } else {
                return f < -20.0F ? Biomes.SKY_ISLAND_LOW : Biomes.SKY_ISLAND_BARREN;
            }
        }
    }

    @Override
    public Biome[] getNoiseBiomes(int i, int j, int k, int l) {
        return this.getBiomes(i, j, k, l);
    }

    @Override
    public Biome[] getBiomes(int i, int j, int k, int l, boolean bl) {
        Biome[] biomes = new Biome[k * l];
        Long2ObjectMap<Biome> long2ObjectMap = new Long2ObjectOpenHashMap<>();

        for (int m = 0; m < k; m++) {
            for (int n = 0; n < l; n++) {
                int o = m + i >> 4;
                int p = n + j >> 4;
                long q = ChunkPos.toLong(o, p);
                Biome biome = long2ObjectMap.get(q);
                if (biome == null) {
                    biome = this.getBiome(o, p);
                    long2ObjectMap.put(q, biome);
                }

                biomes[m + n * k] = biome;
            }
        }

        return biomes;
    }

    @Override
    public Set<Biome> getBiomesWithin(int i, int j, int k) {
        int l = i - k >> 2;
        int m = j - k >> 2;
        int n = i + k >> 2;
        int o = j + k >> 2;
        int p = n - l + 1;
        int q = o - m + 1;
        return Sets.newHashSet(this.getBiomes(l, m, p, q));
    }

    @Nullable
    @Override
    public BlockPos findBiome(int i, int j, int k, List<Biome> list, Random random) {
        int l = i - k >> 2;
        int m = j - k >> 2;
        int n = i + k >> 2;
        int o = j + k >> 2;
        int p = n - l + 1;
        int q = o - m + 1;
        Biome[] biomes = this.getBiomes(l, m, p, q);
        BlockPos blockPos = null;
        int r = 0;

        for (int s = 0; s < p * q; s++) {
            int t = l + s % p << 2;
            int u = m + s / p << 2;
            if (list.contains(biomes[s])) {
                if (blockPos == null || random.nextInt(r + 1) == 0) {
                    blockPos = new BlockPos(t, 0, u);
                }

                r++;
            }
        }

        return blockPos;
    }

    @Override
    public float getHeight(int i, int j, int k, int l) {
        float f = i * 2 + k;
        float g = j * 2 + l;
        float h = 100.0F - MathHelper.sqrt(f * f + g * g) * 8.0F;
        h = MathHelper.clamp(h, -100.0F, 80.0F);

        for (int m = -12; m <= 12; m++) {
            for (int n = -12; n <= 12; n++) {
                long o = i + m;
                long p = j + n;
                if (o * o + p * p > 4096L && this.islands.getValue(o, p) < -0.9F) {
                    float q = (MathHelper.abs((float)o) * 3439.0F + MathHelper.abs((float)p) * 147.0F) % 13.0F + 9.0F;
                    f = k - m * 2;
                    g = l - n * 2;
                    float r = 100.0F - MathHelper.sqrt(f * f + g * g) * q;
                    r = MathHelper.clamp(r, -100.0F, 80.0F);
                    h = Math.max(h, r);
                }
            }
        }

        return h;
    }

    @Override
    public boolean canGenerateStructure(StructureFeature<?> structureFeature) {
        return this.allowedStructures.computeIfAbsent(structureFeature, structureFeaturex -> {
            for (Biome biome : this.possibleBiomes) {
                if (biome.hasStructure(structureFeaturex)) {
                    return true;
                }
            }

            return false;
        });
    }

    @Override
    public Set<BlockState> getSurfaceBlocks() {
        if (this.surfaceBlocks.isEmpty()) {
            for (Biome biome : this.possibleBiomes) {
                this.surfaceBlocks.add(biome.getSurfaceBuilderConfig().getTopMaterial());
            }
        }

        return this.surfaceBlocks;
    }
}


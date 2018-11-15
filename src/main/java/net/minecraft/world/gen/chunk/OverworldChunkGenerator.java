package net.minecraft.world.gen.chunk;

import java.util.BitSet;
import java.util.List;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.unmapped.C_56080523;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.spawner.PhantomSpawner;

public class OverworldChunkGenerator extends C_56080523<OverworldGeneratorSettings> {
    private static final float[] biomeWeights = Utils.make(new float[25], fs -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                fs[i + 2 + (j + 2) * 5] = f;
            }
        }
    });
    private final PerlinNoise f_22734829;
    private final boolean f_63476178;
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();

    public OverworldChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, OverworldGeneratorSettings overworldGeneratorSettings) {
        super(worldAccess, biomeSource, 4, 8, 256, overworldGeneratorSettings, true);
        this.f_57077007.consumeCount(2620);
        this.f_22734829 = new PerlinNoise(this.f_57077007, 16);
        this.f_63476178 = worldAccess.getData().getGeneratorType() == WorldGeneratorType.AMPLIFIED;
    }

    @Override
    protected void m_77550574(ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int i = 0; i < 16; i++) {
            for (int j = 0; j < 16; j++) {
                for (int k = 0; k < 256; k++) {
                    mutable.set(i, k, j);
                    if (bitSet.get(i | j << 4 | k << 8)) {
                        chunkAccess.setBlockState(mutable, this.f_32998530, false);
                    } else if (k < this.world.getSeaLevel()) {
                        chunkAccess.setBlockState(mutable, this.f_20712294, false);
                    }
                }
            }
        }
    }

    @Override
    public void m_31974134(WorldGenRegion worldGenRegion) {
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        Biome biome = worldGenRegion.getChunkAt(i, j).getBiomes()[0];
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), i << 4, j << 4);
        NaturalSpawner.populateChunk(worldGenRegion, biome, i, j, worldGenRandom);
    }

    @Override
    protected void m_05656948(double[] ds, int i, int j, int k) {
        double d = 684.412F;
        double e = 684.412F;
        double f = 8.555149841308594;
        double g = 4.277574920654297;
        int l = -10;
        int m = 3;
        this.m_78706107(ds, i, j, k, 684.412F, 684.412F, 8.555149841308594, 4.277574920654297, 3, -10);
    }

    @Override
    protected double m_00229075(double d, double e, int i) {
        double f = 8.5;
        double g = (i - (8.5 + d * 8.5 / 8.0 * 4.0)) * 12.0 * 128.0 / 256.0 / e;
        if (g < 0.0) {
            g *= 4.0;
        }

        return g;
    }

    @Override
    protected double[] m_00697703(int i, int j) {
        double[] ds = new double[2];
        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        int k = 2;
        float l = this.biomeSource.m_90158132(i, j).getDepth();

        for (int m = -2; m <= 2; m++) {
            for (int n = -2; n <= 2; n++) {
                Biome biome = this.biomeSource.m_90158132(i + m, j + n);
                float o = biome.getDepth();
                float p = biome.getScale();
                if (this.f_63476178 && o > 0.0F) {
                    o = 1.0F + o * 2.0F;
                    p = 1.0F + p * 4.0F;
                }

                float q = biomeWeights[m + 2 + (n + 2) * 5] / (o + 2.0F);
                if (biome.getDepth() > l) {
                    q /= 2.0F;
                }

                f += p * q;
                g += o * q;
                h += q;
            }
        }

        f /= h;
        g /= h;
        f = f * 0.9F + 0.1F;
        g = (g * 4.0F - 1.0F) / 8.0F;
        ds[0] = g + this.m_47242522(i, j);
        ds[1] = f;
        return ds;
    }

    private double m_47242522(int i, int j) {
        double d = this.f_22734829.m_30672920(i * 200, 10.0, j * 200, 1.0, 0.0, true) / 8000.0;
        if (d < 0.0) {
            d = -d * 0.3;
        }

        d = d * 3.0 - 2.0;
        if (d < 0.0) {
            d /= 28.0;
        } else {
            if (d > 1.0) {
                d = 1.0;
            }

            d /= 40.0;
        }

        return d;
    }

    @Override
    public List<Biome.SpawnEntry> m_07648116(MobCategory mobCategory, BlockPos blockPos) {
        if (Feature.WITCH_HUT.isWitchHut(this.world, blockPos)) {
            if (mobCategory == MobCategory.MONSTER) {
                return Feature.WITCH_HUT.getSpawnEntries();
            }

            if (mobCategory == MobCategory.CREATURE) {
                return Feature.WITCH_HUT.m_87927497();
            }
        } else if (mobCategory == MobCategory.MONSTER && Feature.OCEAN_MONUMENT.isInsideBounds(this.world, blockPos)) {
            return Feature.OCEAN_MONUMENT.getSpawnEntries();
        }

        return super.m_07648116(mobCategory, blockPos);
    }

    @Override
    public void m_24100391(World world, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(world, bl, bl2);
    }

    @Override
    public int m_91293047() {
        return this.world.getSeaLevel() + 1;
    }

    @Override
    public int m_11324881(WorldView worldView) {
        return worldView.getSeaLevel() - 1;
    }
}


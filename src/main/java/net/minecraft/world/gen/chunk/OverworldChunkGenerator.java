package net.minecraft.world.gen.chunk;

import java.util.List;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.unmapped.C_2633669;
import net.minecraft.unmapped.C_8133245;
import net.minecraft.unmapped.C_8737174;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.spawner.PhantomSpawner;
import net.minecraft.world.village.VillageSiege;

public class OverworldChunkGenerator extends C_8737174<OverworldGeneratorSettings> {
    private static final float[] biomeWeights = Utils.make(new float[25], fs -> {
        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                fs[i + 2 + (j + 2) * 5] = f;
            }
        }
    });
    private final PerlinNoise f_3015534;
    private final boolean f_2876389;
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();
    private final C_8133245 f_4202050 = new C_8133245();
    private final C_2633669 f_8942195 = new C_2633669();
    private final VillageSiege f_3351774 = new VillageSiege();

    public OverworldChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, OverworldGeneratorSettings overworldGeneratorSettings) {
        super(worldAccess, biomeSource, 4, 8, 256, overworldGeneratorSettings, true);
        this.f_4890978.consumeCount(2620);
        this.f_3015534 = new PerlinNoise(this.f_4890978, 16);
        this.f_2876389 = worldAccess.getData().getGeneratorType() == WorldGeneratorType.AMPLIFIED;
    }

    @Override
    public void m_1060834(WorldGenRegion worldGenRegion) {
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        Biome biome = worldGenRegion.m_0668165(i, j).getBiomes()[0];
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), i << 4, j << 4);
        NaturalSpawner.populateChunk(worldGenRegion, biome, i, j, worldGenRandom);
    }

    @Override
    protected void m_0245893(double[] ds, int i, int j) {
        double d = 684.412F;
        double e = 684.412F;
        double f = 8.555149841308594;
        double g = 4.277574920654297;
        int k = -10;
        int l = 3;
        this.m_9321027(ds, i, j, 684.412F, 684.412F, 8.555149841308594, 4.277574920654297, 3, -10);
    }

    @Override
    protected double m_7755795(double d, double e, int i) {
        double f = 8.5;
        double g = (i - (8.5 + d * 8.5 / 8.0 * 4.0)) * 12.0 * 128.0 / 256.0 / e;
        if (g < 0.0) {
            g *= 4.0;
        }

        return g;
    }

    @Override
    protected double[] m_8210015(int i, int j) {
        double[] ds = new double[2];
        float f = 0.0F;
        float g = 0.0F;
        float h = 0.0F;
        int k = 2;
        float l = this.biomeSource.m_3282501(i, j).getDepth();

        for (int m = -2; m <= 2; m++) {
            for (int n = -2; n <= 2; n++) {
                Biome biome = this.biomeSource.m_3282501(i + m, j + n);
                float o = biome.getDepth();
                float p = biome.getScale();
                if (this.f_2876389 && o > 0.0F) {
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
        ds[0] = g + this.m_1482274(i, j);
        ds[1] = f;
        return ds;
    }

    private double m_1482274(int i, int j) {
        double d = this.f_3015534.m_1554066(i * 200, 10.0, j * 200, 1.0, 0.0, true) / 8000.0;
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
    public List<Biome.SpawnEntry> m_6970926(MobCategory mobCategory, BlockPos blockPos) {
        if (Feature.WITCH_HUT.isWitchHut(this.world, blockPos)) {
            if (mobCategory == MobCategory.MONSTER) {
                return Feature.WITCH_HUT.getSpawnEntries();
            }

            if (mobCategory == MobCategory.CREATURE) {
                return Feature.WITCH_HUT.m_9055656();
            }
        } else if (mobCategory == MobCategory.MONSTER) {
            if (Feature.f_1389645.isInsideBounds(this.world, blockPos)) {
                return Feature.f_1389645.getSpawnEntries();
            }

            if (Feature.OCEAN_MONUMENT.isInsideBounds(this.world, blockPos)) {
                return Feature.OCEAN_MONUMENT.getSpawnEntries();
            }
        }

        return super.m_6970926(mobCategory, blockPos);
    }

    @Override
    public void m_2645757(ServerWorld serverWorld, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(serverWorld, bl, bl2);
        this.f_4202050.m_5402306(serverWorld, bl, bl2);
        this.f_8942195.m_1689049(serverWorld, bl, bl2);
        this.f_3351774.tick(serverWorld, bl, bl2);
    }

    @Override
    public int m_8170306() {
        return this.world.getSeaLevel() + 1;
    }

    @Override
    public int m_6907383() {
        return 63;
    }
}


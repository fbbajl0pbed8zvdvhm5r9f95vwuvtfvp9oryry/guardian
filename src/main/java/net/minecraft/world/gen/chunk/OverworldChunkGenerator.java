package net.minecraft.world.gen.chunk;

import java.util.BitSet;
import java.util.List;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.ProtoChunk;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.spawner.PhantomSpawner;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OverworldChunkGenerator extends AbstractChunkGenerator<OverworldGeneratorSettings> {
    private static final Logger LOGGER = LogManager.getLogger();
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    private final PerlinSimplexNoise perlinNoise3;
    private final OverworldGeneratorSettings settings;
    private final PerlinNoise scaleNoise;
    private final PerlinNoise depthNoise;
    private final WorldGeneratorType type;
    private final float[] biomeWeights;
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();
    private final BlockState defaultBlock;
    private final BlockState defaultLiquid;

    public OverworldChunkGenerator(WorldAccess worldAccess, BiomeSource biomeSource, OverworldGeneratorSettings overworldGeneratorSettings) {
        super(worldAccess, biomeSource);
        this.type = worldAccess.getData().getGeneratorType();
        WorldGenRandom worldGenRandom = new WorldGenRandom(this.seed);
        this.minLimitPerlinNoise = new PerlinNoise(worldGenRandom, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(worldGenRandom, 16);
        this.perlinNoise1 = new PerlinNoise(worldGenRandom, 8);
        this.perlinNoise3 = new PerlinSimplexNoise(worldGenRandom, 4);
        this.scaleNoise = new PerlinNoise(worldGenRandom, 10);
        this.depthNoise = new PerlinNoise(worldGenRandom, 16);
        this.biomeWeights = new float[25];

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                this.biomeWeights[i + 2 + (j + 2) * 5] = f;
            }
        }

        this.settings = overworldGeneratorSettings;
        this.defaultBlock = this.settings.getDefaultBlock();
        this.defaultLiquid = this.settings.getDefaultFluid();
    }

    @Override
    protected void generate(int i, int j, ChunkAccess chunkAccess) {
        BitSet bitSet = chunkAccess.getNoiseMask();
        int[] is = new int[256];
        double[] ds = this.generateHeightMap(chunkAccess);
        this.m_55976499(bitSet, is, ds, 4, 32, 8, 4);
        HeightMap heightMap = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.OCEAN_FLOOR_WORLDGEN);
        HeightMap heightMap2 = ((ProtoChunk)chunkAccess).addHeightMap(HeightMap.Type.WORLD_SURFACE_WORLDGEN);

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = is[l + k * 16];
                heightMap.update(k, m, l, this.defaultBlock);
                if (m < this.world.getSeaLevel()) {
                    heightMap2.update(k, this.world.getSeaLevel(), l, this.defaultLiquid);
                } else {
                    heightMap2.update(k, m, l, this.defaultBlock);
                }
            }
        }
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
                        chunkAccess.setBlockState(mutable, this.defaultBlock, false);
                    } else if (k < this.world.getSeaLevel()) {
                        chunkAccess.setBlockState(mutable, this.defaultLiquid, false);
                    }
                }
            }
        }
    }

    @Override
    public void populate(WorldGenRegion worldGenRegion) {
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        Biome biome = worldGenRegion.getChunkAt(i, j).getBiomes()[0];
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), i << 4, j << 4);
        NaturalSpawner.populateChunk(worldGenRegion, biome, i, j, worldGenRandom);
    }

    private double[] generateHeightMap(ChunkAccess chunkAccess) {
        int i = chunkAccess.getPos().x;
        int j = chunkAccess.getPos().z;
        Biome[] biomes = this.biomeSource.getNoiseBiomes(i * 4 - 2, j * 4 - 2, 10, 10);
        double[] ds = new double[825];
        double[] es = this.depthNoise
            .getRegion(
                i * 4, j * 4, 5, 5, this.settings.getDepthNoiseScaleZ(), this.settings.getDepthNoiseScaleX(), this.settings.getDepthNoiseScaleComponent()
            );
        float f = this.settings.getHeightScale();
        float g = this.settings.getCoordinateScale();
        double[] fs = this.perlinNoise1
            .getRegion(
                i * 4,
                0,
                j * 4,
                5,
                33,
                5,
                f / this.settings.getMainNoiseScaleX(),
                g / this.settings.getMainNoiseScaleY(),
                f / this.settings.getMainNoiseScaleZ()
            );
        double[] gs = this.minLimitPerlinNoise.getRegion(i * 4, 0, j * 4, 5, 33, 5, f, g, f);
        double[] hs = this.maxLimitPerlinNoise.getRegion(i * 4, 0, j * 4, 5, 33, 5, f, g, f);
        int k = 0;
        int l = 0;

        for (int m = 0; m < 5; m++) {
            for (int n = 0; n < 5; n++) {
                float h = 0.0F;
                float o = 0.0F;
                float p = 0.0F;
                int q = 2;
                Biome biome = biomes[m + 2 + (n + 2) * 10];

                for (int r = -2; r <= 2; r++) {
                    for (int s = -2; s <= 2; s++) {
                        Biome biome2 = biomes[m + r + 2 + (n + s + 2) * 10];
                        float t = this.settings.getBiomeDepthOffset() + biome2.getDepth() * this.settings.getBiomeDepthWeight();
                        float u = this.settings.getBiomeScaleOffset() + biome2.getScale() * this.settings.getBiomeScaleWeight();
                        if (this.type == WorldGeneratorType.AMPLIFIED && t > 0.0F) {
                            t = 1.0F + t * 2.0F;
                            u = 1.0F + u * 4.0F;
                        }

                        float v = this.biomeWeights[r + 2 + (s + 2) * 5] / (t + 2.0F);
                        if (biome2.getDepth() > biome.getDepth()) {
                            v /= 2.0F;
                        }

                        h += u * v;
                        o += t * v;
                        p += v;
                    }
                }

                h /= p;
                o /= p;
                h = h * 0.9F + 0.1F;
                o = (o * 4.0F - 1.0F) / 8.0F;
                double d = es[l] / 8000.0;
                if (d < 0.0) {
                    d = -d * 0.3;
                }

                d = d * 3.0 - 2.0;
                if (d < 0.0) {
                    d /= 2.0;
                    if (d < -1.0) {
                        d = -1.0;
                    }

                    d /= 1.4;
                    d /= 2.0;
                } else {
                    if (d > 1.0) {
                        d = 1.0;
                    }

                    d /= 8.0;
                }

                l++;
                double e = o;
                double w = h;
                e += d * 0.2;
                e = e * this.settings.getBaseSize() / 8.0;
                double x = this.settings.getBaseSize() + e * 4.0;

                for (int y = 0; y < 33; y++) {
                    double z = (y - x) * this.settings.getStretchY() * 128.0 / 256.0 / w;
                    if (z < 0.0) {
                        z *= 4.0;
                    }

                    double ab = gs[k] / this.settings.getUpperLimitScale();
                    double bb = hs[k] / this.settings.getLowerLimitScale();
                    double cb = (fs[k] / 10.0 + 1.0) / 2.0;
                    double db = MathHelper.clampedLerp(ab, bb, cb) - z;
                    if (y > 29) {
                        double eb = (y - 29) / 3.0F;
                        db = db * (1.0 - eb) - 10.0 * eb;
                    }

                    ds[k] = db;
                    k++;
                }
            }
        }

        return ds;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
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

        return super.getSpawnEntries(mobCategory, blockPos);
    }

    @Override
    public void tickSpawners(World world, boolean bl, boolean bl2) {
        this.phantomSpawner.tick(world, bl, bl2);
    }

    public OverworldGeneratorSettings getSettings() {
        return this.settings;
    }

    @Override
    public double[] getSurfaceNoise(int i, int j) {
        double d = 0.03125;
        return this.perlinNoise3.getRegion(i << 4, j << 4, 16, 16, 0.0625, 0.0625, 1.0);
    }

    @Override
    public int getSpawnHeight() {
        return this.world.getSeaLevel() + 1;
    }
}


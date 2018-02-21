package net.minecraft.world.gen.chunk;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.GenerationStep;
import net.minecraft.world.gen.WorldGenRandom;
import net.minecraft.world.gen.WorldGenRegion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.settings.OverworldGeneratorSettings;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.spawner.PhantomSpawner;
import net.minecraft.world.gen.structure.WithHutStructure;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OverworldChunkGenerator extends AbstractChunkGenerator<OverworldGeneratorSettings> {
    private static final Logger LOGGER = LogManager.getLogger();
    protected static final BlockState STONE = Blocks.STONE.defaultState();
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    private final PerlinSimplexNoise perlinNoise3;
    private final OverworldGeneratorSettings settings;
    private final PerlinNoise scaleNoise;
    private final PerlinNoise depthNoise;
    private final WorldGeneratorType type;
    private final float[] biomeWeights;
    private final BlockState defaultLiquid = Blocks.WATER.defaultState();
    private final PhantomSpawner phantomSpawner = new PhantomSpawner();

    public OverworldChunkGenerator(World world, BiomeSource biomeSource, OverworldGeneratorSettings overworldGeneratorSettings) {
        super(world, biomeSource);
        this.type = world.getData().getGeneratorType();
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
    }

    @Override
    public void generate(ChunkAccess chunkAccess) {
        ChunkPos chunkPos = chunkAccess.getPos();
        int i = chunkPos.x;
        int j = chunkPos.z;
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setBaseChunkSeed(i, j);
        Biome[] biomes = this.biomeSource.getBiomes(i * 16, j * 16, 16, 16);
        chunkAccess.setBiomes(biomes);
        this.buildTerrain(i, j, chunkAccess);
        chunkAccess.addHeightMaps(HeightMap.Type.LIQUID, HeightMap.Type.SOLID);
        this.buildSurfaces(chunkAccess, biomes, worldGenRandom);
        chunkAccess.addHeightMaps(HeightMap.Type.LIQUID, HeightMap.Type.SOLID);
        chunkAccess.setStatus(ChunkStatus.BASE);
    }

    @Override
    public void decorate(WorldGenRegion worldGenRegion) {
        FallingBlock.fallImmediately = true;
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = worldGenRegion.getChunkAt(i + 1, j + 1).getBiomes()[0];
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        long m = worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), k, l);

        for (GenerationStep.Decoration decoration : GenerationStep.Decoration.values()) {
            biome.placeFeatures(decoration, this, worldGenRegion, m, worldGenRandom, blockPos);
        }

        FallingBlock.fallImmediately = false;
    }

    @Override
    public void populate(WorldGenRegion worldGenRegion) {
        int i = worldGenRegion.getChunkX();
        int j = worldGenRegion.getChunkZ();
        int k = i * 16;
        int l = j * 16;
        Biome biome = worldGenRegion.getChunkAt(i + 1, j + 1).getBiomes()[0];
        WorldGenRandom worldGenRandom = new WorldGenRandom();
        worldGenRandom.setDecorationSeed(worldGenRegion.getSeed(), k, l);
        NaturalSpawner.populateChunk(worldGenRegion, biome, k + 8, l + 8, 16, 16, worldGenRandom);
    }

    public void buildTerrain(int i, int j, ChunkAccess chunkAccess) {
        Biome[] biomes = this.biomeSource.getNoiseBiomes(chunkAccess.getPos().x * 4 - 2, chunkAccess.getPos().z * 4 - 2, 10, 10);
        double[] ds = new double[825];
        this.generateHeightMap(biomes, chunkAccess.getPos().x * 4, 0, chunkAccess.getPos().z * 4, ds);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int k = 0; k < 4; k++) {
            int l = k * 5;
            int m = (k + 1) * 5;

            for (int n = 0; n < 4; n++) {
                int o = (l + n) * 33;
                int p = (l + n + 1) * 33;
                int q = (m + n) * 33;
                int r = (m + n + 1) * 33;

                for (int s = 0; s < 32; s++) {
                    double d = 0.125;
                    double e = ds[o + s];
                    double f = ds[p + s];
                    double g = ds[q + s];
                    double h = ds[r + s];
                    double t = (ds[o + s + 1] - e) * 0.125;
                    double u = (ds[p + s + 1] - f) * 0.125;
                    double v = (ds[q + s + 1] - g) * 0.125;
                    double w = (ds[r + s + 1] - h) * 0.125;

                    for (int x = 0; x < 8; x++) {
                        double y = 0.25;
                        double z = e;
                        double ab = f;
                        double bb = (g - e) * 0.25;
                        double cb = (h - f) * 0.25;

                        for (int db = 0; db < 4; db++) {
                            double eb = 0.25;
                            double fb = z;
                            double gb = (ab - z) * 0.25;
                            fb -= gb;

                            for (int hb = 0; hb < 4; hb++) {
                                mutable.set(k * 4 + db, s * 8 + x, n * 4 + hb);
                                if ((fb += gb) > 0.0) {
                                    chunkAccess.setBlockState(mutable, STONE);
                                } else if (s * 8 + x < this.settings.getSeaLevel()) {
                                    chunkAccess.setBlockState(mutable, this.defaultLiquid);
                                }
                            }

                            z += bb;
                            ab += cb;
                        }

                        e += t;
                        f += u;
                        g += v;
                        h += w;
                    }
                }
            }
        }
    }

    private void generateHeightMap(Biome[] biomes, int i, int j, int k, double[] ds) {
        double[] es = this.depthNoise
            .getRegion(i, k, 5, 5, this.settings.getDepthNoiseScaleX(), this.settings.getDepthNoiseScaleZ(), this.settings.getDepthNoiseScaleComponent());
        float f = this.settings.getCoordinateScale();
        float g = this.settings.getHeightScale();
        double[] fs = this.perlinNoise1
            .getRegion(
                i, j, k, 5, 33, 5, f / this.settings.getMainNoiseScaleX(), g / this.settings.getMainNoiseScaleY(), f / this.settings.getMainNoiseScaleZ()
            );
        double[] gs = this.minLimitPerlinNoise.getRegion(i, j, k, 5, 33, 5, f, g, f);
        double[] hs = this.maxLimitPerlinNoise.getRegion(i, j, k, 5, 33, 5, f, g, f);
        int l = 0;
        int m = 0;

        for (int n = 0; n < 5; n++) {
            for (int o = 0; o < 5; o++) {
                float h = 0.0F;
                float p = 0.0F;
                float q = 0.0F;
                int r = 2;
                Biome biome = biomes[n + 2 + (o + 2) * 10];

                for (int s = -2; s <= 2; s++) {
                    for (int t = -2; t <= 2; t++) {
                        Biome biome2 = biomes[n + s + 2 + (o + t + 2) * 10];
                        float u = this.settings.getBiomeDepthOffset() + biome2.getDepth() * this.settings.getBiomeDepthWeight();
                        float v = this.settings.getBiomeScaleOffset() + biome2.getScale() * this.settings.getBiomeScaleWeight();
                        if (this.type == WorldGeneratorType.AMPLIFIED && u > 0.0F) {
                            u = 1.0F + u * 2.0F;
                            v = 1.0F + v * 4.0F;
                        }

                        float w = this.biomeWeights[s + 2 + (t + 2) * 5] / (u + 2.0F);
                        if (biome2.getDepth() > biome.getDepth()) {
                            w /= 2.0F;
                        }

                        h += v * w;
                        p += u * w;
                        q += w;
                    }
                }

                h /= q;
                p /= q;
                h = h * 0.9F + 0.1F;
                p = (p * 4.0F - 1.0F) / 8.0F;
                double d = es[m] / 8000.0;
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

                m++;
                double e = p;
                double x = h;
                e += d * 0.2;
                e = e * this.settings.getBaseSize() / 8.0;
                double y = this.settings.getBaseSize() + e * 4.0;

                for (int z = 0; z < 33; z++) {
                    double ab = (z - y) * this.settings.getStretchY() * 128.0 / 256.0 / x;
                    if (ab < 0.0) {
                        ab *= 4.0;
                    }

                    double bb = gs[l] / this.settings.getUpperLimitScale();
                    double cb = hs[l] / this.settings.getLowerLimitScale();
                    double db = (fs[l] / 10.0 + 1.0) / 2.0;
                    double eb = MathHelper.clampedLerp(bb, cb, db) - ab;
                    if (z > 29) {
                        double fb = (z - 29) / 3.0F;
                        eb = eb * (1.0 - fb) - 10.0 * fb;
                    }

                    ds[l] = eb;
                    l++;
                }
            }
        }
    }

    private void buildSurfaces(ChunkAccess chunkAccess, Biome[] biomes, WorldGenRandom worldGenRandom) {
        double d = 0.03125;
        int i = chunkAccess.getPos().getMinBlockPosX();
        int j = chunkAccess.getPos().getMinBlockPosZ();
        double[] ds = this.perlinNoise3.getRegion(i, j, 16, 16, 0.0625, 0.0625, 1.0);

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                int m = i + k;
                int n = j + l;
                int o = chunkAccess.getHeight(HeightMap.Type.LIQUID, k, l) + 1;
                biomes[l * 16 + k].buildSurfaces(worldGenRandom, chunkAccess, m, n, o, ds[l * 16 + k], this.world.getSeaLevel(), this.world.getSeed());
            }
        }
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        if (mobCategory == MobCategory.MONSTER && ((WithHutStructure)Feature.WITCH_HUT).isWitchHut(this.world, blockPos)) {
            return Feature.WITCH_HUT.getSpawnEntries();
        } else {
            return mobCategory == MobCategory.MONSTER && Feature.OCEAN_MONUMENT.isInsideBounds(this.world, blockPos)
                ? Feature.OCEAN_MONUMENT.getSpawnEntries()
                : biome.getSpawnEntries(mobCategory);
        }
    }

    @Override
    public int tickSpawners(World world, boolean bl, boolean bl2) {
        int i = 0;
        return i + this.phantomSpawner.tick(world, bl, bl2);
    }

    public OverworldGeneratorSettings getSettings() {
        return this.settings;
    }
}


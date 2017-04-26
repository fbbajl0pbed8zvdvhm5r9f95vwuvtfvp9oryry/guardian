package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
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
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.chunk.BlockStateStorage;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.carver.CaveWorldCarver;
import net.minecraft.world.gen.carver.RavineWorldCarver;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.feature.LakeFeature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.MansionStructure;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentStructure;
import net.minecraft.world.gen.structure.StrongholdStructure;
import net.minecraft.world.gen.structure.TempleStructure;
import net.minecraft.world.gen.structure.VillageStructure;

public class OverworldChunkGenerator implements ChunkGenerator {
    protected static final BlockState STONE = Blocks.STONE.defaultState();
    private final Random random;
    private final PerlinNoise minLimitPerlinNoise;
    private final PerlinNoise maxLimitPerlinNoise;
    private final PerlinNoise perlinNoise1;
    private final PerlinSimplexNoise perlinNoise3;
    public PerlinNoise scaleNoise;
    public PerlinNoise depthNoise;
    public PerlinNoise forestNoise;
    private final World world;
    private final boolean placeStructures;
    private final WorldGeneratorType type;
    private final double[] heightMap;
    private final float[] biomeWeights;
    private OverworldGeneratorOptions options;
    private BlockState defaultLiquid = Blocks.WATER.defaultState();
    private double[] depthBuffer = new double[256];
    private final Generator cave = new CaveWorldCarver();
    private final StrongholdStructure stronghold = new StrongholdStructure();
    private final VillageStructure village = new VillageStructure();
    private final MineshaftStructure mineshaft = new MineshaftStructure();
    private final TempleStructure witchHut = new TempleStructure();
    private final Generator ravine = new RavineWorldCarver();
    private final OceanMonumentStructure oceanMonument = new OceanMonumentStructure();
    private final MansionStructure mansion = new MansionStructure(this);
    private Biome[] biomes;
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] depthNoiseBuffer;

    public OverworldChunkGenerator(World world, long l, boolean bl, String string) {
        this.world = world;
        this.placeStructures = bl;
        this.type = world.getData().getGeneratorType();
        this.random = new Random(l);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.perlinNoise3 = new PerlinSimplexNoise(this.random, 4);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
        this.forestNoise = new PerlinNoise(this.random, 8);
        this.heightMap = new double[825];
        this.biomeWeights = new float[25];

        for (int i = -2; i <= 2; i++) {
            for (int j = -2; j <= 2; j++) {
                float f = 10.0F / MathHelper.sqrt(i * i + j * j + 0.2F);
                this.biomeWeights[i + 2 + (j + 2) * 5] = f;
            }
        }

        if (string != null) {
            this.options = OverworldGeneratorOptions.Builder.fromJson(string).build();
            this.defaultLiquid = this.options.useLavaOceans ? Blocks.LAVA.defaultState() : Blocks.WATER.defaultState();
            world.setSeaLevel(this.options.seaLevel);
        }
    }

    public void buildTerrain(int i, int j, BlockStateStorage blockStateStorage) {
        this.biomes = this.world.getBiomeSource().getNoiseBiomes(this.biomes, i * 4 - 2, j * 4 - 2, 10, 10);
        this.generateHeightMap(i * 4, 0, j * 4);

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
                    double e = this.heightMap[o + s];
                    double f = this.heightMap[p + s];
                    double g = this.heightMap[q + s];
                    double h = this.heightMap[r + s];
                    double t = (this.heightMap[o + s + 1] - e) * 0.125;
                    double u = (this.heightMap[p + s + 1] - f) * 0.125;
                    double v = (this.heightMap[q + s + 1] - g) * 0.125;
                    double w = (this.heightMap[r + s + 1] - h) * 0.125;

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
                                if ((fb += gb) > 0.0) {
                                    blockStateStorage.set(k * 4 + db, s * 8 + x, n * 4 + hb, STONE);
                                } else if (s * 8 + x < this.options.seaLevel) {
                                    blockStateStorage.set(k * 4 + db, s * 8 + x, n * 4 + hb, this.defaultLiquid);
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

    public void buildSurfaces(int i, int j, BlockStateStorage blockStateStorage, Biome[] biomes) {
        double d = 0.03125;
        this.depthBuffer = this.perlinNoise3.getRegion(this.depthBuffer, i * 16, j * 16, 16, 16, 0.0625, 0.0625, 1.0);

        for (int k = 0; k < 16; k++) {
            for (int l = 0; l < 16; l++) {
                Biome biome = biomes[l + k * 16];
                biome.prepareAndBuildSurfaces(this.world, this.random, blockStateStorage, i * 16 + k, j * 16 + l, this.depthBuffer[l + k * 16]);
            }
        }
    }

    @Override
    public WorldChunk generateChunk(int i, int j) {
        this.random.setSeed(i * 341873128712L + j * 132897987541L);
        BlockStateStorage blockStateStorage = new BlockStateStorage();
        this.buildTerrain(i, j, blockStateStorage);
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, i * 16, j * 16, 16, 16);
        this.buildSurfaces(i, j, blockStateStorage, this.biomes);
        if (this.options.useCaves) {
            this.cave.place(this.world, i, j, blockStateStorage);
        }

        if (this.options.useRavines) {
            this.ravine.place(this.world, i, j, blockStateStorage);
        }

        if (this.placeStructures) {
            if (this.options.useMineshafts) {
                this.mineshaft.place(this.world, i, j, blockStateStorage);
            }

            if (this.options.useVillages) {
                this.village.place(this.world, i, j, blockStateStorage);
            }

            if (this.options.useStrongholds) {
                this.stronghold.place(this.world, i, j, blockStateStorage);
            }

            if (this.options.useTemples) {
                this.witchHut.place(this.world, i, j, blockStateStorage);
            }

            if (this.options.useMonuments) {
                this.oceanMonument.place(this.world, i, j, blockStateStorage);
            }

            if (this.options.useMansions) {
                this.mansion.place(this.world, i, j, blockStateStorage);
            }
        }

        WorldChunk worldChunk = new WorldChunk(this.world, blockStateStorage, i, j);
        byte[] bs = worldChunk.getBiomes();

        for (int k = 0; k < bs.length; k++) {
            bs[k] = (byte)Biome.getId(this.biomes[k]);
        }

        worldChunk.populateHeightMap();
        return worldChunk;
    }

    private void generateHeightMap(int i, int j, int k) {
        this.depthNoiseBuffer = this.depthNoise
            .getRegion(this.depthNoiseBuffer, i, k, 5, 5, this.options.depthNoiseScaleX, this.options.depthNoiseScaleZ, this.options.depthNoiseScaleExponent);
        float f = this.options.coordinateScale;
        float g = this.options.heightScale;
        this.perlinNoiseBuffer = this.perlinNoise1
            .getRegion(
                this.perlinNoiseBuffer, i, j, k, 5, 33, 5, f / this.options.mainNoiseScaleX, g / this.options.mainNoiseScaleY, f / this.options.mainNoiseScaleZ
            );
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, i, j, k, 5, 33, 5, f, g, f);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, i, j, k, 5, 33, 5, f, g, f);
        int l = 0;
        int m = 0;

        for (int n = 0; n < 5; n++) {
            for (int o = 0; o < 5; o++) {
                float h = 0.0F;
                float p = 0.0F;
                float q = 0.0F;
                int r = 2;
                Biome biome = this.biomes[n + 2 + (o + 2) * 10];

                for (int s = -2; s <= 2; s++) {
                    for (int t = -2; t <= 2; t++) {
                        Biome biome2 = this.biomes[n + s + 2 + (o + t + 2) * 10];
                        float u = this.options.biomeDepthOffset + biome2.getDepth() * this.options.biomeDepthWeight;
                        float v = this.options.biomeScaleOffset + biome2.getScale() * this.options.biomeScaleWeight;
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
                double d = this.depthNoiseBuffer[m] / 8000.0;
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
                e = e * this.options.baseSize / 8.0;
                double y = this.options.baseSize + e * 4.0;

                for (int z = 0; z < 33; z++) {
                    double ab = (z - y) * this.options.stretchY * 128.0 / 256.0 / x;
                    if (ab < 0.0) {
                        ab *= 4.0;
                    }

                    double bb = this.minLimitPerlinNoiseBuffer[l] / this.options.lowerLimitScale;
                    double cb = this.maxLimitPerlinNoiseBuffer[l] / this.options.upperLimitScale;
                    double db = (this.perlinNoiseBuffer[l] / 10.0 + 1.0) / 2.0;
                    double eb = MathHelper.clampedLerp(bb, cb, db) - ab;
                    if (z > 29) {
                        double fb = (z - 29) / 3.0F;
                        eb = eb * (1.0 - fb) + -10.0 * fb;
                    }

                    this.heightMap[l] = eb;
                    l++;
                }
            }
        }
    }

    @Override
    public void populateChunk(int i, int j) {
        FallingBlock.fallImmediately = true;
        int k = i * 16;
        int l = j * 16;
        BlockPos blockPos = new BlockPos(k, 0, l);
        Biome biome = this.world.getBiome(blockPos.add(16, 0, 16));
        this.random.setSeed(this.world.getSeed());
        long m = this.random.nextLong() / 2L * 2L + 1L;
        long n = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(i * m + j * n ^ this.world.getSeed());
        boolean bl = false;
        ChunkPos chunkPos = new ChunkPos(i, j);
        if (this.placeStructures) {
            if (this.options.useMineshafts) {
                this.mineshaft.place(this.world, this.random, chunkPos);
            }

            if (this.options.useVillages) {
                bl = this.village.place(this.world, this.random, chunkPos);
            }

            if (this.options.useStrongholds) {
                this.stronghold.place(this.world, this.random, chunkPos);
            }

            if (this.options.useTemples) {
                this.witchHut.place(this.world, this.random, chunkPos);
            }

            if (this.options.useMonuments) {
                this.oceanMonument.place(this.world, this.random, chunkPos);
            }

            if (this.options.useMansions) {
                this.mansion.place(this.world, this.random, chunkPos);
            }
        }

        if (biome != Biomes.DESERT
            && biome != Biomes.DESERT_HILLS
            && this.options.useWaterLakes
            && !bl
            && this.random.nextInt(this.options.waterLakeChance) == 0) {
            int o = this.random.nextInt(16) + 8;
            int p = this.random.nextInt(256);
            int q = this.random.nextInt(16) + 8;
            new LakeFeature(Blocks.WATER).place(this.world, this.random, blockPos.add(o, p, q));
        }

        if (!bl && this.random.nextInt(this.options.lavaLakeChance / 10) == 0 && this.options.useLavaLakes) {
            int r = this.random.nextInt(16) + 8;
            int s = this.random.nextInt(this.random.nextInt(248) + 8);
            int t = this.random.nextInt(16) + 8;
            if (s < this.world.getSeaLevel() || this.random.nextInt(this.options.lavaLakeChance / 8) == 0) {
                new LakeFeature(Blocks.LAVA).place(this.world, this.random, blockPos.add(r, s, t));
            }
        }

        if (this.options.useDungeons) {
            for (int u = 0; u < this.options.dungeonChance; u++) {
                int v = this.random.nextInt(16) + 8;
                int w = this.random.nextInt(256);
                int x = this.random.nextInt(16) + 8;
                new DungeonFeature().place(this.world, this.random, blockPos.add(v, w, x));
            }
        }

        biome.decorate(this.world, this.random, new BlockPos(k, 0, l));
        NaturalSpawner.populateChunk(this.world, biome, k + 8, l + 8, 16, 16, this.random);
        blockPos = blockPos.add(8, 0, 8);

        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                BlockPos blockPos2 = this.world.getPrecipitationHeight(blockPos.add(y, 0, z));
                BlockPos blockPos3 = blockPos2.down();
                if (this.world.canFreeze(blockPos3)) {
                    this.world.setBlockState(blockPos3, Blocks.ICE.defaultState(), 2);
                }

                if (this.world.canSnowFall(blockPos2, true)) {
                    this.world.setBlockState(blockPos2, Blocks.SNOW_LAYER.defaultState(), 2);
                }
            }
        }

        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean populateChunkAfterTerrain(WorldChunk worldChunk, int i, int j) {
        boolean bl = false;
        if (this.options.useMonuments && this.placeStructures && worldChunk.getInhabitedTime() < 3600L) {
            bl |= this.oceanMonument.place(this.world, this.random, new ChunkPos(i, j));
        }

        return bl;
    }

    @Override
    public List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos) {
        Biome biome = this.world.getBiome(blockPos);
        if (this.placeStructures) {
            if (mobCategory == MobCategory.MONSTER && this.witchHut.isWitchHut(blockPos)) {
                return this.witchHut.getSpawnEntries();
            }

            if (mobCategory == MobCategory.MONSTER && this.options.useMonuments && this.oceanMonument.isInsideBounds(this.world, blockPos)) {
                return this.oceanMonument.getSpawnEntries();
            }
        }

        return biome.getSpawnEntries(mobCategory);
    }

    @Override
    public boolean isInsideStructure(World world, String string, BlockPos blockPos) {
        if (!this.placeStructures) {
            return false;
        } else if ("Stronghold".equals(string) && this.stronghold != null) {
            return this.stronghold.isInside(blockPos);
        } else if ("Mansion".equals(string) && this.mansion != null) {
            return this.mansion.isInside(blockPos);
        } else if ("Monument".equals(string) && this.oceanMonument != null) {
            return this.oceanMonument.isInside(blockPos);
        } else if ("Village".equals(string) && this.village != null) {
            return this.village.isInside(blockPos);
        } else if ("Mineshaft".equals(string) && this.mineshaft != null) {
            return this.mineshaft.isInside(blockPos);
        } else {
            return "Temple".equals(string) && this.witchHut != null ? this.witchHut.isInside(blockPos) : false;
        }
    }

    @Nullable
    @Override
    public BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl) {
        if (!this.placeStructures) {
            return null;
        } else if ("Stronghold".equals(string) && this.stronghold != null) {
            return this.stronghold.findNearestPosition(world, blockPos, bl);
        } else if ("Mansion".equals(string) && this.mansion != null) {
            return this.mansion.findNearestPosition(world, blockPos, bl);
        } else if ("Monument".equals(string) && this.oceanMonument != null) {
            return this.oceanMonument.findNearestPosition(world, blockPos, bl);
        } else if ("Village".equals(string) && this.village != null) {
            return this.village.findNearestPosition(world, blockPos, bl);
        } else if ("Mineshaft".equals(string) && this.mineshaft != null) {
            return this.mineshaft.findNearestPosition(world, blockPos, bl);
        } else {
            return "Temple".equals(string) && this.witchHut != null ? this.witchHut.findNearestPosition(world, blockPos, bl) : null;
        }
    }

    @Override
    public void placeStructures(WorldChunk worldChunk, int i, int j) {
        if (this.placeStructures) {
            if (this.options.useMineshafts) {
                this.mineshaft.place(this.world, i, j, null);
            }

            if (this.options.useVillages) {
                this.village.place(this.world, i, j, null);
            }

            if (this.options.useStrongholds) {
                this.stronghold.place(this.world, i, j, null);
            }

            if (this.options.useTemples) {
                this.witchHut.place(this.world, i, j, null);
            }

            if (this.options.useMonuments) {
                this.oceanMonument.place(this.world, i, j, null);
            }

            if (this.options.useMansions) {
                this.mansion.place(this.world, i, j, null);
            }
        }
    }
}


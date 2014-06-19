package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.Generator;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.carver.CaveWorldCarver;
import net.minecraft.world.gen.carver.RavineWorldCarver;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.feature.LakeFeature;
import net.minecraft.world.gen.noise.PerlinNoise;
import net.minecraft.world.gen.noise.PerlinSimplexNoise;
import net.minecraft.world.gen.structure.MineshaftStructure;
import net.minecraft.world.gen.structure.OceanMonumentStructure;
import net.minecraft.world.gen.structure.StrongholdStructure;
import net.minecraft.world.gen.structure.TempleStructure;
import net.minecraft.world.gen.structure.VillageStructure;

public class OverworldChunkGenerator implements ChunkSource {
    private Random random;
    private PerlinNoise minLimitPerlinNoise;
    private PerlinNoise maxLimitPerlinNoise;
    private PerlinNoise perlinNoise1;
    private PerlinSimplexNoise perlinNoise3;
    public PerlinNoise scaleNoise;
    public PerlinNoise depthNoise;
    public PerlinNoise forestNoise;
    private World world;
    private final boolean placeStructures;
    private WorldGeneratorType type;
    private final double[] heightMap;
    private final float[] biomeWeights;
    private OverworldGeneratorOptions options;
    private Block defaultLiquid = Blocks.WATER;
    private double[] depthBuffer = new double[256];
    private Generator cave = new CaveWorldCarver();
    private StrongholdStructure stronghold = new StrongholdStructure();
    private VillageStructure village = new VillageStructure();
    private MineshaftStructure mineshaft = new MineshaftStructure();
    private TempleStructure witchHut = new TempleStructure();
    private Generator ravine = new RavineWorldCarver();
    private OceanMonumentStructure oceanMonument = new OceanMonumentStructure();
    private Biome[] biomes;
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] depthNoiseBuffer;

    public OverworldChunkGenerator(World var1, long var2, boolean var4, String var5) {
        this.world = var1;
        this.placeStructures = var4;
        this.type = var1.getData().getGeneratorType();
        this.random = new Random(var2);
        this.minLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.maxLimitPerlinNoise = new PerlinNoise(this.random, 16);
        this.perlinNoise1 = new PerlinNoise(this.random, 8);
        this.perlinNoise3 = new PerlinSimplexNoise(this.random, 4);
        this.scaleNoise = new PerlinNoise(this.random, 10);
        this.depthNoise = new PerlinNoise(this.random, 16);
        this.forestNoise = new PerlinNoise(this.random, 8);
        this.heightMap = new double[825];
        this.biomeWeights = new float[25];

        for (int var6 = -2; var6 <= 2; var6++) {
            for (int var7 = -2; var7 <= 2; var7++) {
                float var8 = 10.0F / MathHelper.sqrt(var6 * var6 + var7 * var7 + 0.2F);
                this.biomeWeights[var6 + 2 + (var7 + 2) * 5] = var8;
            }
        }

        if (var5 != null) {
            this.options = OverworldGeneratorOptions__Builder.fromJson(var5).build();
            this.defaultLiquid = this.options.useLavaOceans ? Blocks.LAVA : Blocks.WATER;
        }
    }

    public void buildTerrain(int var1, int var2, Block[] var3) {
        this.biomes = this.world.getBiomeSource().getNoiseBiomes(this.biomes, var1 * 4 - 2, var2 * 4 - 2, 10, 10);
        this.generateHeightMap(var1 * 4, 0, var2 * 4);

        for (int var4 = 0; var4 < 4; var4++) {
            int var5 = var4 * 5;
            int var6 = (var4 + 1) * 5;

            for (int var7 = 0; var7 < 4; var7++) {
                int var8 = (var5 + var7) * 33;
                int var9 = (var5 + var7 + 1) * 33;
                int var10 = (var6 + var7) * 33;
                int var11 = (var6 + var7 + 1) * 33;

                for (int var12 = 0; var12 < 32; var12++) {
                    double var13 = 0.125;
                    double var15 = this.heightMap[var8 + var12];
                    double var17 = this.heightMap[var9 + var12];
                    double var19 = this.heightMap[var10 + var12];
                    double var21 = this.heightMap[var11 + var12];
                    double var23 = (this.heightMap[var8 + var12 + 1] - var15) * var13;
                    double var25 = (this.heightMap[var9 + var12 + 1] - var17) * var13;
                    double var27 = (this.heightMap[var10 + var12 + 1] - var19) * var13;
                    double var29 = (this.heightMap[var11 + var12 + 1] - var21) * var13;

                    for (int var31 = 0; var31 < 8; var31++) {
                        double var32 = 0.25;
                        double var34 = var15;
                        double var36 = var17;
                        double var38 = (var19 - var15) * var32;
                        double var40 = (var21 - var17) * var32;

                        for (int var42 = 0; var42 < 4; var42++) {
                            int var43 = var42 + var4 * 4 << 12 | 0 + var7 * 4 << 8 | var12 * 8 + var31;
                            short var44 = 256;
                            var43 -= var44;
                            double var45 = 0.25;
                            double var47 = var34;
                            double var49 = (var36 - var34) * var45;
                            var47 -= var49;

                            for (int var51 = 0; var51 < 4; var51++) {
                                if ((var47 += var49) > 0.0) {
                                    var3[var43 += var44] = Blocks.STONE;
                                } else if (var12 * 8 + var31 < this.options.seaLevel) {
                                    var3[var43 += var44] = this.defaultLiquid;
                                } else {
                                    var3[var43 += var44] = null;
                                }
                            }

                            var34 += var38;
                            var36 += var40;
                        }

                        var15 += var23;
                        var17 += var25;
                        var19 += var27;
                        var21 += var29;
                    }
                }
            }
        }
    }

    public void buildSurfaces(int var1, int var2, Block[] var3, byte[] var4, Biome[] var5) {
        double var6 = 0.03125;
        this.depthBuffer = this.perlinNoise3.getRegion(this.depthBuffer, var1 * 16, var2 * 16, 16, 16, var6 * 2.0, var6 * 2.0, 1.0);

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                Biome var10 = var5[var9 + var8 * 16];
                var10.prepareAndBuildSurfaces(this.world, this.random, var3, var4, var1 * 16 + var8, var2 * 16 + var9, this.depthBuffer[var9 + var8 * 16]);
            }
        }
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        Block[] var3 = new Block[65536];
        byte[] var4 = new byte[65536];
        this.buildTerrain(var1, var2, var3);
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, var1 * 16, var2 * 16, 16, 16);
        this.buildSurfaces(var1, var2, var3, var4, this.biomes);
        if (this.options.useCaves) {
            this.cave.place(this, this.world, var1, var2, var3);
        }

        if (this.options.useRavines) {
            this.ravine.place(this, this.world, var1, var2, var3);
        }

        if (this.options.useMineshafts && this.placeStructures) {
            this.mineshaft.place(this, this.world, var1, var2, var3);
        }

        if (this.options.useVillages && this.placeStructures) {
            this.village.place(this, this.world, var1, var2, var3);
        }

        if (this.options.useStrongholds && this.placeStructures) {
            this.stronghold.place(this, this.world, var1, var2, var3);
        }

        if (this.options.useTemples && this.placeStructures) {
            this.witchHut.place(this, this.world, var1, var2, var3);
        }

        if (this.options.useMonuments && this.placeStructures) {
            this.oceanMonument.place(this, this.world, var1, var2, var3);
        }

        WorldChunk var5 = new WorldChunk(this.world, var3, var4, var1, var2);
        byte[] var6 = var5.getBiomes();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)this.biomes[var7].id;
        }

        var5.populateHeightMap();
        return var5;
    }

    private void generateHeightMap(int var1, int var2, int var3) {
        this.depthNoiseBuffer = this.depthNoise
            .getRegion(
                this.depthNoiseBuffer, var1, var3, 5, 5, this.options.depthNoiseScaleX, this.options.depthNoiseScaleZ, this.options.depthNoiseScaleExponent
            );
        float var4 = this.options.coordinateScale;
        float var5 = this.options.heightScale;
        this.perlinNoiseBuffer = this.perlinNoise1
            .getRegion(
                this.perlinNoiseBuffer,
                var1,
                var2,
                var3,
                5,
                33,
                5,
                var4 / this.options.mainNoiseScaleX,
                var5 / this.options.mainNoiseScaleY,
                var4 / this.options.mainNoiseScaleZ
            );
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise.getRegion(this.minLimitPerlinNoiseBuffer, var1, var2, var3, 5, 33, 5, var4, var5, var4);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise.getRegion(this.maxLimitPerlinNoiseBuffer, var1, var2, var3, 5, 33, 5, var4, var5, var4);
        boolean var37 = false;
        boolean var36 = false;
        int var6 = 0;
        int var7 = 0;

        for (int var8 = 0; var8 < 5; var8++) {
            for (int var9 = 0; var9 < 5; var9++) {
                float var10 = 0.0F;
                float var11 = 0.0F;
                float var12 = 0.0F;
                byte var13 = 2;
                Biome var14 = this.biomes[var8 + 2 + (var9 + 2) * 10];

                for (int var15 = -var13; var15 <= var13; var15++) {
                    for (int var16 = -var13; var16 <= var13; var16++) {
                        Biome var17 = this.biomes[var8 + var15 + 2 + (var9 + var16 + 2) * 10];
                        float var18 = this.options.biomeDepthOffset + var17.baseHeight * this.options.biomeDepthWeight;
                        float var19 = this.options.biomeScaleOffset + var17.heightVariation * this.options.biomeScaleWeight;
                        if (this.type == WorldGeneratorType.AMPLIFIED && var18 > 0.0F) {
                            var18 = 1.0F + var18 * 2.0F;
                            var19 = 1.0F + var19 * 4.0F;
                        }

                        float var20 = this.biomeWeights[var15 + 2 + (var16 + 2) * 5] / (var18 + 2.0F);
                        if (var17.baseHeight > var14.baseHeight) {
                            var20 /= 2.0F;
                        }

                        var10 += var19 * var20;
                        var11 += var18 * var20;
                        var12 += var20;
                    }
                }

                var10 /= var12;
                var11 /= var12;
                var10 = var10 * 0.9F + 0.1F;
                var11 = (var11 * 4.0F - 1.0F) / 8.0F;
                double var42 = this.depthNoiseBuffer[var7] / 8000.0;
                if (var42 < 0.0) {
                    var42 = -var42 * 0.3;
                }

                var42 = var42 * 3.0 - 2.0;
                if (var42 < 0.0) {
                    var42 /= 2.0;
                    if (var42 < -1.0) {
                        var42 = -1.0;
                    }

                    var42 /= 1.4;
                    var42 /= 2.0;
                } else {
                    if (var42 > 1.0) {
                        var42 = 1.0;
                    }

                    var42 /= 8.0;
                }

                var7++;
                double var47 = var11;
                double var50 = var10;
                var47 += var42 * 0.2;
                var47 = var47 * this.options.baseSize / 8.0;
                double var21 = this.options.baseSize + var47 * 4.0;

                for (int var23 = 0; var23 < 33; var23++) {
                    double var24 = (var23 - var21) * this.options.stretchY * 128.0 / 256.0 / var50;
                    if (var24 < 0.0) {
                        var24 *= 4.0;
                    }

                    double var26 = this.minLimitPerlinNoiseBuffer[var6] / this.options.lowerLimitScale;
                    double var28 = this.maxLimitPerlinNoiseBuffer[var6] / this.options.upperLimitScale;
                    double var30 = (this.perlinNoiseBuffer[var6] / 10.0 + 1.0) / 2.0;
                    double var32 = MathHelper.clampedLerp(var26, var28, var30) - var24;
                    if (var23 > 29) {
                        double var34 = (var23 - 29) / 3.0F;
                        var32 = var32 * (1.0 - var34) + -10.0 * var34;
                    }

                    this.heightMap[var6] = var32;
                    var6++;
                }
            }
        }
    }

    @Override
    public boolean hasChunk(int var1, int var2) {
        return true;
    }

    @Override
    public void populateChunk(ChunkSource var1, int var2, int var3) {
        FallingBlock.fallImmediately = true;
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        BlockPos var6 = new BlockPos(var4, 0, var5);
        Biome var7 = this.world.getBiome(var6.add(16, 0, 16));
        this.random.setSeed(this.world.getSeed());
        long var8 = this.random.nextLong() / 2L * 2L + 1L;
        long var10 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var8 + var3 * var10 ^ this.world.getSeed());
        boolean var12 = false;
        ChunkPos var13 = new ChunkPos(var2, var3);
        if (this.options.useMineshafts && this.placeStructures) {
            this.mineshaft.place(this.world, this.random, var13);
        }

        if (this.options.useVillages && this.placeStructures) {
            var12 = this.village.place(this.world, this.random, var13);
        }

        if (this.options.useStrongholds && this.placeStructures) {
            this.stronghold.place(this.world, this.random, var13);
        }

        if (this.options.useTemples && this.placeStructures) {
            this.witchHut.place(this.world, this.random, var13);
        }

        if (this.options.useMonuments && this.placeStructures) {
            this.oceanMonument.place(this.world, this.random, var13);
        }

        if (var7 != Biome.DESERT
            && var7 != Biome.DESERT_HILLS
            && this.options.useWaterLakes
            && !var12
            && this.random.nextInt(this.options.waterLakeChance) == 0) {
            int var14 = this.random.nextInt(16) + 8;
            int var15 = this.random.nextInt(256);
            int var16 = this.random.nextInt(16) + 8;
            new LakeFeature(Blocks.WATER).place(this.world, this.random, var6.add(var14, var15, var16));
        }

        if (!var12 && this.random.nextInt(this.options.lavaLakeChance / 10) == 0 && this.options.useLavaLakes) {
            int var19 = this.random.nextInt(16) + 8;
            int var22 = this.random.nextInt(this.random.nextInt(248) + 8);
            int var25 = this.random.nextInt(16) + 8;
            if (var22 < 63 || this.random.nextInt(this.options.lavaLakeChance / 8) == 0) {
                new LakeFeature(Blocks.LAVA).place(this.world, this.random, var6.add(var19, var22, var25));
            }
        }

        if (this.options.useDungeons) {
            for (int var20 = 0; var20 < this.options.dungeonChance; var20++) {
                int var23 = this.random.nextInt(16) + 8;
                int var26 = this.random.nextInt(256);
                int var17 = this.random.nextInt(16) + 8;
                new DungeonFeature().place(this.world, this.random, var6.add(var23, var26, var17));
            }
        }

        var7.decorate(this.world, this.random, new BlockPos(var4, 0, var5));
        NaturalSpawner.populateChunk(this.world, var7, var4 + 8, var5 + 8, 16, 16, this.random);
        var6 = var6.add(8, 0, 8);

        for (int var21 = 0; var21 < 16; var21++) {
            for (int var24 = 0; var24 < 16; var24++) {
                BlockPos var27 = this.world.getPrecipitationHeight(var6.add(var21, 0, var24));
                BlockPos var28 = var27.down();
                if (this.world.canFreeze(var28)) {
                    this.world.setBlockState(var28, Blocks.ICE.defaultState(), 2);
                }

                if (this.world.canSnowFall(var27, true)) {
                    this.world.setBlockState(var27, Blocks.SNOW_LAYER.defaultState(), 2);
                }
            }
        }

        FallingBlock.fallImmediately = false;
    }

    @Override
    public boolean populateChunkAfterTerrain(ChunkSource var1, WorldChunk var2, int var3, int var4) {
        boolean var5 = false;
        if (this.options.useMonuments && this.placeStructures && var2.getInhabitedTime() < 3600L) {
            var5 |= this.oceanMonument.place(this.world, this.random, new ChunkPos(var3, var4));
        }

        return var5;
    }

    @Override
    public boolean save(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flush() {
    }

    @Override
    public boolean tick() {
        return false;
    }

    @Override
    public boolean shouldSave() {
        return true;
    }

    @Override
    public String getDebugInfo() {
        return "RandomLevelSource";
    }

    @Override
    public List getSpawnEntries(MobCategory var1, BlockPos var2) {
        Biome var3 = this.world.getBiome(var2);
        if (this.placeStructures) {
            if (var1 == MobCategory.MONSTER && this.witchHut.isWitchHut(var2)) {
                return this.witchHut.getSpawnEntries();
            }

            if (var1 == MobCategory.MONSTER && this.options.useMonuments && this.oceanMonument.isInsideBounds(var2)) {
                return this.oceanMonument.getSpawnEntries();
            }
        }

        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, BlockPos var3) {
        return "Stronghold".equals(var2) && this.stronghold != null ? this.stronghold.findNearestPosition(var1, var3) : null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(WorldChunk var1, int var2, int var3) {
        if (this.options.useMineshafts && this.placeStructures) {
            this.mineshaft.place(this, this.world, var2, var3, null);
        }

        if (this.options.useVillages && this.placeStructures) {
            this.village.place(this, this.world, var2, var3, null);
        }

        if (this.options.useStrongholds && this.placeStructures) {
            this.stronghold.place(this, this.world, var2, var3, null);
        }

        if (this.options.useTemples && this.placeStructures) {
            this.witchHut.place(this, this.world, var2, var3, null);
        }

        if (this.options.useMonuments && this.placeStructures) {
            this.oceanMonument.place(this, this.world, var2, var3, null);
        }
    }

    @Override
    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}


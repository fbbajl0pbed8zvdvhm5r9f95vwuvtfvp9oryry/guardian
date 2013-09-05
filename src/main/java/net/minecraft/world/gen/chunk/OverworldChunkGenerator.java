package net.minecraft.world.gen.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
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
    private double[] depthBuffer = new double[256];
    private Generator cave = new CaveWorldCarver();
    private StrongholdStructure stronghold = new StrongholdStructure();
    private VillageStructure village = new VillageStructure();
    private MineshaftStructure mineshaft = new MineshaftStructure();
    private TempleStructure witchHut = new TempleStructure();
    private Generator ravine = new RavineWorldCarver();
    private Biome[] biomes;
    double[] perlinNoiseBuffer;
    double[] minLimitPerlinNoiseBuffer;
    double[] maxLimitPerlinNoiseBuffer;
    double[] depthNoiseBuffer;
    int[][] waterDepths = new int[32][32];

    public OverworldChunkGenerator(World var1, long var2, boolean var4) {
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

        for (int var5 = -2; var5 <= 2; var5++) {
            for (int var6 = -2; var6 <= 2; var6++) {
                float var7 = 10.0F / MathHelper.sqrt(var5 * var5 + var6 * var6 + 0.2F);
                this.biomeWeights[var5 + 2 + (var6 + 2) * 5] = var7;
            }
        }
    }

    public void buildTerrain(int var1, int var2, byte[] var3) {
        byte var4 = 63;
        this.biomes = this.world.getBiomeSource().getNoiseBiomes(this.biomes, var1 * 4 - 2, var2 * 4 - 2, 10, 10);
        this.generateHeightMap(var1 * 4, 0, var2 * 4);

        for (int var5 = 0; var5 < 4; var5++) {
            int var6 = var5 * 5;
            int var7 = (var5 + 1) * 5;

            for (int var8 = 0; var8 < 4; var8++) {
                int var9 = (var6 + var8) * 33;
                int var10 = (var6 + var8 + 1) * 33;
                int var11 = (var7 + var8) * 33;
                int var12 = (var7 + var8 + 1) * 33;

                for (int var13 = 0; var13 < 32; var13++) {
                    double var14 = 0.125;
                    double var16 = this.heightMap[var9 + var13];
                    double var18 = this.heightMap[var10 + var13];
                    double var20 = this.heightMap[var11 + var13];
                    double var22 = this.heightMap[var12 + var13];
                    double var24 = (this.heightMap[var9 + var13 + 1] - var16) * var14;
                    double var26 = (this.heightMap[var10 + var13 + 1] - var18) * var14;
                    double var28 = (this.heightMap[var11 + var13 + 1] - var20) * var14;
                    double var30 = (this.heightMap[var12 + var13 + 1] - var22) * var14;

                    for (int var32 = 0; var32 < 8; var32++) {
                        double var33 = 0.25;
                        double var35 = var16;
                        double var37 = var18;
                        double var39 = (var20 - var16) * var33;
                        double var41 = (var22 - var18) * var33;

                        for (int var43 = 0; var43 < 4; var43++) {
                            int var44 = var43 + var5 * 4 << 12 | 0 + var8 * 4 << 8 | var13 * 8 + var32;
                            short var45 = 256;
                            var44 -= var45;
                            double var46 = 0.25;
                            double var48 = var35;
                            double var50 = (var37 - var35) * var46;
                            var48 -= var50;

                            for (int var52 = 0; var52 < 4; var52++) {
                                if ((var48 += var50) > 0.0) {
                                    var3[var44 += var45] = getBlockId(Blocks.STONE);
                                } else if (var13 * 8 + var32 < var4) {
                                    var3[var44 += var45] = getBlockId(Blocks.WATER);
                                } else {
                                    var3[var44 += var45] = 0;
                                }
                            }

                            var35 += var39;
                            var37 += var41;
                        }

                        var16 += var24;
                        var18 += var26;
                        var20 += var28;
                        var22 += var30;
                    }
                }
            }
        }
    }

    public void buildSurfaces(int var1, int var2, byte[] var3, byte[] var4, Biome[] var5) {
        double var6 = 0.03125;
        this.depthBuffer = this.perlinNoise3.getRegion(this.depthBuffer, var1 * 16, var2 * 16, 16, 16, var6 * 2.0, var6 * 2.0, 1.0);

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                Biome var10 = var5[var9 + var8 * 16];
                var10.prepareAndBuildSurfaces(this.world, this.random, var3, var4, var1 * 16 + var8, var2 * 16 + var9, this.depthBuffer[var9 + var8 * 16]);
            }
        }
    }

    public static byte getBlockId(Block var0) {
        return (byte)Block.getId(var0);
    }

    @Override
    public WorldChunk loadChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public WorldChunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        byte[] var3 = new byte[65536];
        byte[] var4 = new byte[65536];
        this.buildTerrain(var1, var2, var3);
        this.biomes = this.world.getBiomeSource().getBiomes(this.biomes, var1 * 16, var2 * 16, 16, 16);
        this.buildSurfaces(var1, var2, var3, var4, this.biomes);
        this.cave.place(this, this.world, var1, var2, var3);
        this.ravine.place(this, this.world, var1, var2, var3);
        if (this.placeStructures) {
            this.mineshaft.place(this, this.world, var1, var2, var3);
            this.village.place(this, this.world, var1, var2, var3);
            this.stronghold.place(this, this.world, var1, var2, var3);
            this.witchHut.place(this, this.world, var1, var2, var3);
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
        double var4 = 684.412;
        double var6 = 684.412;
        double var8 = 512.0;
        double var10 = 512.0;
        this.depthNoiseBuffer = this.depthNoise.getRegion(this.depthNoiseBuffer, var1, var3, 5, 5, 200.0, 200.0, 0.5);
        this.perlinNoiseBuffer = this.perlinNoise1
            .getRegion(this.perlinNoiseBuffer, var1, var2, var3, 5, 33, 5, 8.555150000000001, 4.277575000000001, 8.555150000000001);
        this.minLimitPerlinNoiseBuffer = this.minLimitPerlinNoise
            .getRegion(this.minLimitPerlinNoiseBuffer, var1, var2, var3, 5, 33, 5, 684.412, 684.412, 684.412);
        this.maxLimitPerlinNoiseBuffer = this.maxLimitPerlinNoise
            .getRegion(this.maxLimitPerlinNoiseBuffer, var1, var2, var3, 5, 33, 5, 684.412, 684.412, 684.412);
        boolean var45 = false;
        boolean var44 = false;
        int var12 = 0;
        int var13 = 0;
        double var14 = 8.5;

        for (int var16 = 0; var16 < 5; var16++) {
            for (int var17 = 0; var17 < 5; var17++) {
                float var18 = 0.0F;
                float var19 = 0.0F;
                float var20 = 0.0F;
                byte var21 = 2;
                Biome var22 = this.biomes[var16 + 2 + (var17 + 2) * 10];

                for (int var23 = -var21; var23 <= var21; var23++) {
                    for (int var24 = -var21; var24 <= var21; var24++) {
                        Biome var25 = this.biomes[var16 + var23 + 2 + (var17 + var24 + 2) * 10];
                        float var26 = var25.baseHeight;
                        float var27 = var25.heightVariation;
                        if (this.type == WorldGeneratorType.AMPLIFIED && var26 > 0.0F) {
                            var26 = 1.0F + var26 * 2.0F;
                            var27 = 1.0F + var27 * 4.0F;
                        }

                        float var28 = this.biomeWeights[var23 + 2 + (var24 + 2) * 5] / (var26 + 2.0F);
                        if (var25.baseHeight > var22.baseHeight) {
                            var28 /= 2.0F;
                        }

                        var18 += var27 * var28;
                        var19 += var26 * var28;
                        var20 += var28;
                    }
                }

                var18 /= var20;
                var19 /= var20;
                var18 = var18 * 0.9F + 0.1F;
                var19 = (var19 * 4.0F - 1.0F) / 8.0F;
                double var50 = this.depthNoiseBuffer[var13] / 8000.0;
                if (var50 < 0.0) {
                    var50 = -var50 * 0.3;
                }

                var50 = var50 * 3.0 - 2.0;
                if (var50 < 0.0) {
                    var50 /= 2.0;
                    if (var50 < -1.0) {
                        var50 = -1.0;
                    }

                    var50 /= 1.4;
                    var50 /= 2.0;
                } else {
                    if (var50 > 1.0) {
                        var50 = 1.0;
                    }

                    var50 /= 8.0;
                }

                var13++;
                double var55 = var19;
                double var58 = var18;
                var55 += var50 * 0.2;
                var55 = var55 * 8.5 / 8.0;
                double var29 = 8.5 + var55 * 4.0;

                for (int var31 = 0; var31 < 33; var31++) {
                    double var32 = (var31 - var29) * 12.0 * 128.0 / 256.0 / var58;
                    if (var32 < 0.0) {
                        var32 *= 4.0;
                    }

                    double var34 = this.minLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var36 = this.maxLimitPerlinNoiseBuffer[var12] / 512.0;
                    double var38 = (this.perlinNoiseBuffer[var12] / 10.0 + 1.0) / 2.0;
                    double var40 = MathHelper.clampedLerp(var34, var36, var38) - var32;
                    if (var31 > 29) {
                        double var42 = (var31 - 29) / 3.0F;
                        var40 = var40 * (1.0 - var42) + -10.0 * var42;
                    }

                    this.heightMap[var12] = var40;
                    var12++;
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
        Biome var6 = this.world.getBiome(var4 + 16, var5 + 16);
        this.random.setSeed(this.world.getSeed());
        long var7 = this.random.nextLong() / 2L * 2L + 1L;
        long var9 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var7 + var3 * var9 ^ this.world.getSeed());
        boolean var11 = false;
        if (this.placeStructures) {
            this.mineshaft.place(this.world, this.random, var2, var3);
            var11 = this.village.place(this.world, this.random, var2, var3);
            this.stronghold.place(this.world, this.random, var2, var3);
            this.witchHut.place(this.world, this.random, var2, var3);
        }

        if (var6 != Biome.DESERT && var6 != Biome.DESERT_HILLS && !var11 && this.random.nextInt(4) == 0) {
            int var12 = var4 + this.random.nextInt(16) + 8;
            int var13 = this.random.nextInt(256);
            int var14 = var5 + this.random.nextInt(16) + 8;
            new LakeFeature(Blocks.WATER).place(this.world, this.random, var12, var13, var14);
        }

        if (!var11 && this.random.nextInt(8) == 0) {
            int var18 = var4 + this.random.nextInt(16) + 8;
            int var21 = this.random.nextInt(this.random.nextInt(248) + 8);
            int var24 = var5 + this.random.nextInt(16) + 8;
            if (var21 < 63 || this.random.nextInt(10) == 0) {
                new LakeFeature(Blocks.LAVA).place(this.world, this.random, var18, var21, var24);
            }
        }

        for (int var19 = 0; var19 < 8; var19++) {
            int var22 = var4 + this.random.nextInt(16) + 8;
            int var25 = this.random.nextInt(256);
            int var15 = var5 + this.random.nextInt(16) + 8;
            new DungeonFeature().place(this.world, this.random, var22, var25, var15);
        }

        var6.decorate(this.world, this.random, var4, var5);
        NaturalSpawner.populateChunk(this.world, var6, var4 + 8, var5 + 8, 16, 16, this.random);
        var4 += 8;
        var5 += 8;

        for (int var20 = 0; var20 < 16; var20++) {
            for (int var23 = 0; var23 < 16; var23++) {
                int var26 = this.world.getPrecipitationHeight(var4 + var20, var5 + var23);
                if (this.world.canFreeze(var20 + var4, var26 - 1, var23 + var5)) {
                    this.world.setBlockWithMetadata(var20 + var4, var26 - 1, var23 + var5, Blocks.ICE, 0, 2);
                }

                if (this.world.canSnowFall(var20 + var4, var26, var23 + var5)) {
                    this.world.setBlockWithMetadata(var20 + var4, var26, var23 + var5, Blocks.SNOW_LAYER, 0, 2);
                }
            }
        }

        FallingBlock.fallImmediately = false;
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
    public List getSpawnEntries(MobCategory var1, int var2, int var3, int var4) {
        Biome var5 = this.world.getBiome(var2, var4);
        if (var5 == null) {
            return null;
        } else {
            return var5 == Biome.SWAMPLAND && var1 == MobCategory.MONSTER && this.witchHut.isInside(var2, var3, var4)
                ? this.witchHut.getSpawnEntries()
                : var5.getSpawnEntries(var1);
        }
    }

    @Override
    public BlockPos findNearestStructure(World var1, String var2, int var3, int var4, int var5) {
        return "Stronghold".equals(var2) && this.stronghold != null ? this.stronghold.findNearestPosition(var1, var3, var4, var5) : null;
    }

    @Override
    public int size() {
        return 0;
    }

    @Override
    public void placeStructures(int var1, int var2) {
        if (this.placeStructures) {
            this.mineshaft.place(this, this.world, var1, var2, null);
            this.village.place(this, this.world, var1, var2, null);
            this.stronghold.place(this, this.world, var1, var2, null);
            this.witchHut.place(this, this.world, var1, var2, null);
        }
    }
}


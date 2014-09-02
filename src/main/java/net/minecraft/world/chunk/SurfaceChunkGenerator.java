package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.class_2254;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.MobSpawnerHelper;
import net.minecraft.structure.MineshaftStructure;
import net.minecraft.structure.OceanMonumentStructure;
import net.minecraft.structure.StrongholdStructure;
import net.minecraft.structure.TempleStructure;
import net.minecraft.structure.VillageStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.PerlinNoiseGenerator;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.CustomizedWorldProperties;
import net.minecraft.world.gen.NoiseGenerator;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.carver.CaveCarver;
import net.minecraft.world.gen.carver.RavineCarver;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.feature.LakesFeature;
import net.minecraft.world.level.LevelGeneratorType;

public class SurfaceChunkGenerator implements ChunkProvider {
    private Random random;
    private NoiseGenerator field_4832;
    private NoiseGenerator field_4833;
    private NoiseGenerator field_4834;
    private PerlinNoiseGenerator field_7514;
    public NoiseGenerator field_4821;
    public NoiseGenerator field_4822;
    public NoiseGenerator field_4823;
    private World world;
    private final boolean hasStructures;
    private LevelGeneratorType type;
    private final double[] field_7516;
    private final float[] field_7517;
    private CustomizedWorldProperties properties;
    private Block underwaterBlock = Blocks.WATER;
    private double[] field_4839 = new double[256];
    private Carver caveCarver = new CaveCarver();
    private StrongholdStructure strongholdGenerator = new StrongholdStructure();
    private VillageStructure village = new VillageStructure();
    private MineshaftStructure mineshaft = new MineshaftStructure();
    private TempleStructure witchHut = new TempleStructure();
    private Carver ravineCarver = new RavineCarver();
    private OceanMonumentStructure oceanMonument = new OceanMonumentStructure();
    private Biome[] biomes;
    double[] field_7511;
    double[] field_7512;
    double[] field_7513;
    double[] field_4828;

    public SurfaceChunkGenerator(World var1, long var2, boolean var4, String var5) {
        this.world = var1;
        this.hasStructures = var4;
        this.type = var1.getLevelProperties().getGeneratorType();
        this.random = new Random(var2);
        this.field_4832 = new NoiseGenerator(this.random, 16);
        this.field_4833 = new NoiseGenerator(this.random, 16);
        this.field_4834 = new NoiseGenerator(this.random, 8);
        this.field_7514 = new PerlinNoiseGenerator(this.random, 4);
        this.field_4821 = new NoiseGenerator(this.random, 10);
        this.field_4822 = new NoiseGenerator(this.random, 16);
        this.field_4823 = new NoiseGenerator(this.random, 8);
        this.field_7516 = new double[825];
        this.field_7517 = new float[25];

        for (int var6 = -2; var6 <= 2; var6++) {
            for (int var7 = -2; var7 <= 2; var7++) {
                float var8 = 10.0F / MathHelper.sqrt(var6 * var6 + var7 * var7 + 0.2F);
                this.field_7517[var6 + 2 + (var7 + 2) * 5] = var8;
            }
        }

        if (var5 != null) {
            this.properties = class_2254.method_9186(var5).method_9187();
            this.underwaterBlock = this.properties.useLavaOceans ? Blocks.LAVA : Blocks.WATER;
        }
    }

    public void method_9194(int var1, int var2, ChunkBlockStateStorage var3) {
        this.biomes = this.world.getBiomeSource().method_3857(this.biomes, var1 * 4 - 2, var2 * 4 - 2, 10, 10);
        this.method_6544(var1 * 4, 0, var2 * 4);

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
                    double var15 = this.field_7516[var8 + var12];
                    double var17 = this.field_7516[var9 + var12];
                    double var19 = this.field_7516[var10 + var12];
                    double var21 = this.field_7516[var11 + var12];
                    double var23 = (this.field_7516[var8 + var12 + 1] - var15) * var13;
                    double var25 = (this.field_7516[var9 + var12 + 1] - var17) * var13;
                    double var27 = (this.field_7516[var10 + var12 + 1] - var19) * var13;
                    double var29 = (this.field_7516[var11 + var12 + 1] - var21) * var13;

                    for (int var31 = 0; var31 < 8; var31++) {
                        double var32 = 0.25;
                        double var34 = var15;
                        double var36 = var17;
                        double var38 = (var19 - var15) * var32;
                        double var40 = (var21 - var17) * var32;

                        for (int var42 = 0; var42 < 4; var42++) {
                            double var43 = 0.25;
                            double var45 = var34;
                            double var47 = (var36 - var34) * var43;
                            var45 -= var47;

                            for (int var49 = 0; var49 < 4; var49++) {
                                if ((var45 += var47) > 0.0) {
                                    var3.set(var4 * 4 + var42, var12 * 8 + var31, var7 * 4 + var49, Blocks.STONE.getDefaultState());
                                } else if (var12 * 8 + var31 < this.properties.seaLevel) {
                                    var3.set(var4 * 4 + var42, var12 * 8 + var31, var7 * 4 + var49, this.underwaterBlock.getDefaultState());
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

    public void method_6546(int var1, int var2, ChunkBlockStateStorage var3, Biome[] var4) {
        double var5 = 0.03125;
        this.field_4839 = this.field_7514.method_6580(this.field_4839, var1 * 16, var2 * 16, 16, 16, var5 * 2.0, var5 * 2.0, 1.0);

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                Biome var9 = var4[var8 + var7 * 16];
                var9.method_6420(this.world, this.random, var3, var1 * 16 + var7, var2 * 16 + var8, this.field_4839[var8 + var7 * 16]);
            }
        }
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        ChunkBlockStateStorage var3 = new ChunkBlockStateStorage();
        this.method_9194(var1, var2, var3);
        this.biomes = this.world.getBiomeSource().method_3861(this.biomes, var1 * 16, var2 * 16, 16, 16);
        this.method_6546(var1, var2, var3, this.biomes);
        if (this.properties.useCaves) {
            this.caveCarver.carveRegion(this, this.world, var1, var2, var3);
        }

        if (this.properties.useRavines) {
            this.ravineCarver.carveRegion(this, this.world, var1, var2, var3);
        }

        if (this.properties.useMineshafts && this.hasStructures) {
            this.mineshaft.carveRegion(this, this.world, var1, var2, var3);
        }

        if (this.properties.useVillages && this.hasStructures) {
            this.village.carveRegion(this, this.world, var1, var2, var3);
        }

        if (this.properties.useStrongholds && this.hasStructures) {
            this.strongholdGenerator.carveRegion(this, this.world, var1, var2, var3);
        }

        if (this.properties.useTemples && this.hasStructures) {
            this.witchHut.carveRegion(this, this.world, var1, var2, var3);
        }

        if (this.properties.useMonuments && this.hasStructures) {
            this.oceanMonument.carveRegion(this, this.world, var1, var2, var3);
        }

        Chunk var4 = new Chunk(this.world, var3, var1, var2);
        byte[] var5 = var4.getBiomeArray();

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = (byte)this.biomes[var6].id;
        }

        var4.calculateSkyLight();
        return var4;
    }

    private void method_6544(int var1, int var2, int var3) {
        this.field_4828 = this.field_4822
            .method_121(
                this.field_4828, var1, var3, 5, 5, this.properties.depthNoiseScaleX, this.properties.depthNoiseScaleZ, this.properties.depthNoiseScaleExponent
            );
        float var4 = this.properties.coordinateScale;
        float var5 = this.properties.heightScale;
        this.field_7511 = this.field_4834
            .method_122(
                this.field_7511,
                var1,
                var2,
                var3,
                5,
                33,
                5,
                var4 / this.properties.mainNoiseScaleX,
                var5 / this.properties.mainNoiseScaleY,
                var4 / this.properties.mainNoiseScaleZ
            );
        this.field_7512 = this.field_4832.method_122(this.field_7512, var1, var2, var3, 5, 33, 5, var4, var5, var4);
        this.field_7513 = this.field_4833.method_122(this.field_7513, var1, var2, var3, 5, 33, 5, var4, var5, var4);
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
                        float var18 = this.properties.biomeDepthOffset + var17.depth * this.properties.biomeDepthWeight;
                        float var19 = this.properties.biomeScaleOffset + var17.variationModifier * this.properties.biomeScaleWeight;
                        if (this.type == LevelGeneratorType.AMPLIFIED && var18 > 0.0F) {
                            var18 = 1.0F + var18 * 2.0F;
                            var19 = 1.0F + var19 * 4.0F;
                        }

                        float var20 = this.field_7517[var15 + 2 + (var16 + 2) * 5] / (var18 + 2.0F);
                        if (var17.depth > var14.depth) {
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
                double var42 = this.field_4828[var7] / 8000.0;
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
                var47 = var47 * this.properties.baseSize / 8.0;
                double var21 = this.properties.baseSize + var47 * 4.0;

                for (int var23 = 0; var23 < 33; var23++) {
                    double var24 = (var23 - var21) * this.properties.stretchY * 128.0 / 256.0 / var50;
                    if (var24 < 0.0) {
                        var24 *= 4.0;
                    }

                    double var26 = this.field_7512[var6] / this.properties.lowerLimitScale;
                    double var28 = this.field_7513[var6] / this.properties.upperLimitScale;
                    double var30 = (this.field_7511[var6] / 10.0 + 1.0) / 2.0;
                    double var32 = MathHelper.clampedLerp(var26, var28, var30) - var24;
                    if (var23 > 29) {
                        double var34 = (var23 - 29) / 3.0F;
                        var32 = var32 * (1.0 - var34) + -10.0 * var34;
                    }

                    this.field_7516[var6] = var32;
                    var6++;
                }
            }
        }
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        FallingBlock.instantFall = true;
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
        if (this.properties.useMineshafts && this.hasStructures) {
            this.mineshaft.populate(this.world, this.random, var13);
        }

        if (this.properties.useVillages && this.hasStructures) {
            var12 = this.village.populate(this.world, this.random, var13);
        }

        if (this.properties.useStrongholds && this.hasStructures) {
            this.strongholdGenerator.populate(this.world, this.random, var13);
        }

        if (this.properties.useTemples && this.hasStructures) {
            this.witchHut.populate(this.world, this.random, var13);
        }

        if (this.properties.useMonuments && this.hasStructures) {
            this.oceanMonument.populate(this.world, this.random, var13);
        }

        if (var7 != Biome.DESERT
            && var7 != Biome.DESERT_HILLS
            && this.properties.useWaterLakes
            && !var12
            && this.random.nextInt(this.properties.waterLakeChance) == 0) {
            int var14 = this.random.nextInt(16) + 8;
            int var15 = this.random.nextInt(256);
            int var16 = this.random.nextInt(16) + 8;
            new LakesFeature(Blocks.WATER).generate(this.world, this.random, var6.add(var14, var15, var16));
        }

        if (!var12 && this.random.nextInt(this.properties.lavaLakeChance / 10) == 0 && this.properties.useLavaLakes) {
            int var19 = this.random.nextInt(16) + 8;
            int var22 = this.random.nextInt(this.random.nextInt(248) + 8);
            int var25 = this.random.nextInt(16) + 8;
            if (var22 < 63 || this.random.nextInt(this.properties.lavaLakeChance / 8) == 0) {
                new LakesFeature(Blocks.LAVA).generate(this.world, this.random, var6.add(var19, var22, var25));
            }
        }

        if (this.properties.useDungeons) {
            for (int var20 = 0; var20 < this.properties.dungeonChance; var20++) {
                int var23 = this.random.nextInt(16) + 8;
                int var26 = this.random.nextInt(256);
                int var17 = this.random.nextInt(16) + 8;
                new DungeonFeature().generate(this.world, this.random, var6.add(var23, var26, var17));
            }
        }

        var7.decorate(this.world, this.random, new BlockPos(var4, 0, var5));
        MobSpawnerHelper.spawnMobs(this.world, var7, var4 + 8, var5 + 8, 16, 16, this.random);
        var6 = var6.add(8, 0, 8);

        for (int var21 = 0; var21 < 16; var21++) {
            for (int var24 = 0; var24 < 16; var24++) {
                BlockPos var27 = this.world.method_8562(var6.add(var21, 0, var24));
                BlockPos var28 = var27.down();
                if (this.world.canWaterFreezeAt(var28)) {
                    this.world.setBlockState(var28, Blocks.ICE.getDefaultState(), 2);
                }

                if (this.world.method_8552(var27, true)) {
                    this.world.setBlockState(var27, Blocks.SNOW_LAYER.getDefaultState(), 2);
                }
            }
        }

        FallingBlock.instantFall = false;
    }

    @Override
    public boolean isChunkModified(ChunkProvider var1, Chunk var2, int var3, int var4) {
        boolean var5 = false;
        if (this.properties.useMonuments && this.hasStructures && var2.getInhabitedTime() < 3600L) {
            var5 |= this.oceanMonument.populate(this.world, this.random, new ChunkPos(var3, var4));
        }

        return var5;
    }

    @Override
    public boolean saveChunks(boolean var1, ProgressListener var2) {
        return true;
    }

    @Override
    public void flushChunks() {
    }

    @Override
    public boolean tickChunks() {
        return false;
    }

    @Override
    public boolean isSavingEnabled() {
        return true;
    }

    @Override
    public String getChunkProviderName() {
        return "RandomLevelSource";
    }

    @Override
    public List getSpawnEntries(EntityCategory var1, BlockPos var2) {
        Biome var3 = this.world.getBiome(var2);
        if (this.hasStructures) {
            if (var1 == EntityCategory.MONSTER && this.witchHut.isSwampHut(var2)) {
                return this.witchHut.getMonsterSpawns();
            }

            if (var1 == EntityCategory.MONSTER && this.properties.useMonuments && this.oceanMonument.method_9267(this.world, var2)) {
                return this.oceanMonument.getSpawnableMobs();
            }
        }

        return var3.getSpawnEntries(var1);
    }

    @Override
    public BlockPos getNearestStructurePos(World var1, String var2, BlockPos var3) {
        return "Stronghold".equals(var2) && this.strongholdGenerator != null ? this.strongholdGenerator.method_9269(var1, var3) : null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void handleInitialLoad(Chunk var1, int var2, int var3) {
        if (this.properties.useMineshafts && this.hasStructures) {
            this.mineshaft.carveRegion(this, this.world, var2, var3, null);
        }

        if (this.properties.useVillages && this.hasStructures) {
            this.village.carveRegion(this, this.world, var2, var3, null);
        }

        if (this.properties.useStrongholds && this.hasStructures) {
            this.strongholdGenerator.carveRegion(this, this.world, var2, var3, null);
        }

        if (this.properties.useTemples && this.hasStructures) {
            this.witchHut.carveRegion(this, this.world, var2, var3, null);
        }

        if (this.properties.useMonuments && this.hasStructures) {
            this.oceanMonument.carveRegion(this, this.world, var2, var3, null);
        }
    }

    @Override
    public Chunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}


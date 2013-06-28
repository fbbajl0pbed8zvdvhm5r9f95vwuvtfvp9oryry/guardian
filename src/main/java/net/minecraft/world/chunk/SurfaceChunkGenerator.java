package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.SandBlock;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.MobSpawnerHelper;
import net.minecraft.structure.MineshaftStructure;
import net.minecraft.structure.StrongholdStructure;
import net.minecraft.structure.TempleStructure;
import net.minecraft.structure.VillageStructure;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.NoiseGenerator;
import net.minecraft.world.gen.carver.Carver;
import net.minecraft.world.gen.carver.CaveCarver;
import net.minecraft.world.gen.carver.RavineCarver;
import net.minecraft.world.gen.feature.DungeonFeature;
import net.minecraft.world.gen.feature.LakesFeature;

public class SurfaceChunkGenerator implements ChunkProvider {
    private Random random;
    private NoiseGenerator field_4832;
    private NoiseGenerator field_4833;
    private NoiseGenerator field_4834;
    private NoiseGenerator field_4835;
    public NoiseGenerator field_4821;
    public NoiseGenerator field_4822;
    public NoiseGenerator field_4823;
    private World world;
    private final boolean hasStructures;
    private double[] field_4838;
    private double[] field_4839 = new double[256];
    private Carver caveCarver = new CaveCarver();
    private StrongholdStructure strongholdGenerator = new StrongholdStructure();
    private VillageStructure village = new VillageStructure();
    private MineshaftStructure mineshaft = new MineshaftStructure();
    private TempleStructure witchHut = new TempleStructure();
    private Carver ravineCarver = new RavineCarver();
    private Biome[] biomes;
    double[] field_4824;
    double[] field_4825;
    double[] field_4826;
    double[] field_4827;
    double[] field_4828;
    float[] field_4829;
    int[][] field_4830 = new int[32][32];

    public SurfaceChunkGenerator(World var1, long var2, boolean var4) {
        this.world = var1;
        this.hasStructures = var4;
        this.random = new Random(var2);
        this.field_4832 = new NoiseGenerator(this.random, 16);
        this.field_4833 = new NoiseGenerator(this.random, 16);
        this.field_4834 = new NoiseGenerator(this.random, 8);
        this.field_4835 = new NoiseGenerator(this.random, 4);
        this.field_4821 = new NoiseGenerator(this.random, 10);
        this.field_4822 = new NoiseGenerator(this.random, 16);
        this.field_4823 = new NoiseGenerator(this.random, 8);
    }

    public void method_4007(int var1, int var2, byte[] var3) {
        byte var4 = 4;
        byte var5 = 16;
        byte var6 = 63;
        int var7 = var4 + 1;
        byte var8 = 17;
        int var9 = var4 + 1;
        this.biomes = this.world.getBiomeSource().method_3857(this.biomes, var1 * 4 - 2, var2 * 4 - 2, var7 + 5, var9 + 5);
        this.field_4838 = this.method_4009(this.field_4838, var1 * var4, 0, var2 * var4, var7, var8, var9);

        for (int var10 = 0; var10 < var4; var10++) {
            for (int var11 = 0; var11 < var4; var11++) {
                for (int var12 = 0; var12 < var5; var12++) {
                    double var13 = 0.125;
                    double var15 = this.field_4838[((var10 + 0) * var9 + var11 + 0) * var8 + var12 + 0];
                    double var17 = this.field_4838[((var10 + 0) * var9 + var11 + 1) * var8 + var12 + 0];
                    double var19 = this.field_4838[((var10 + 1) * var9 + var11 + 0) * var8 + var12 + 0];
                    double var21 = this.field_4838[((var10 + 1) * var9 + var11 + 1) * var8 + var12 + 0];
                    double var23 = (this.field_4838[((var10 + 0) * var9 + var11 + 0) * var8 + var12 + 1] - var15) * var13;
                    double var25 = (this.field_4838[((var10 + 0) * var9 + var11 + 1) * var8 + var12 + 1] - var17) * var13;
                    double var27 = (this.field_4838[((var10 + 1) * var9 + var11 + 0) * var8 + var12 + 1] - var19) * var13;
                    double var29 = (this.field_4838[((var10 + 1) * var9 + var11 + 1) * var8 + var12 + 1] - var21) * var13;

                    for (int var31 = 0; var31 < 8; var31++) {
                        double var32 = 0.25;
                        double var34 = var15;
                        double var36 = var17;
                        double var38 = (var19 - var15) * var32;
                        double var40 = (var21 - var17) * var32;

                        for (int var42 = 0; var42 < 4; var42++) {
                            int var43 = var42 + var10 * 4 << 11 | 0 + var11 * 4 << 7 | var12 * 8 + var31;
                            short var44 = 128;
                            var43 -= var44;
                            double var45 = 0.25;
                            double var47 = var34;
                            double var49 = (var36 - var34) * var45;
                            var47 -= var49;

                            for (int var51 = 0; var51 < 4; var51++) {
                                if ((var47 += var49) > 0.0) {
                                    var3[var43 += var44] = (byte)Block.STONE_BLOCK.id;
                                } else if (var12 * 8 + var31 < var6) {
                                    var3[var43 += var44] = (byte)Block.WATER.id;
                                } else {
                                    var3[var43 += var44] = 0;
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

    public void method_4008(int var1, int var2, byte[] var3, Biome[] var4) {
        byte var5 = 63;
        double var6 = 0.03125;
        this.field_4839 = this.field_4835.method_122(this.field_4839, var1 * 16, var2 * 16, 0, 16, 16, 1, var6 * 2.0, var6 * 2.0, var6 * 2.0);

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                Biome var10 = var4[var9 + var8 * 16];
                float var11 = var10.getTemperatureValue();
                int var12 = (int)(this.field_4839[var8 + var9 * 16] / 3.0 + 3.0 + this.random.nextDouble() * 0.25);
                int var13 = -1;
                byte var14 = var10.field_4617;
                byte var15 = var10.field_4618;

                for (int var16 = 127; var16 >= 0; var16--) {
                    int var17 = (var9 * 16 + var8) * 128 + var16;
                    if (var16 <= 0 + this.random.nextInt(5)) {
                        var3[var17] = (byte)Block.BEDROCK.id;
                    } else {
                        byte var18 = var3[var17];
                        if (var18 == 0) {
                            var13 = -1;
                        } else if (var18 == Block.STONE_BLOCK.id) {
                            if (var13 == -1) {
                                if (var12 <= 0) {
                                    var14 = 0;
                                    var15 = (byte)Block.STONE_BLOCK.id;
                                } else if (var16 >= var5 - 4 && var16 <= var5 + 1) {
                                    var14 = var10.field_4617;
                                    var15 = var10.field_4618;
                                }

                                if (var16 < var5 && var14 == 0) {
                                    if (var11 < 0.15F) {
                                        var14 = (byte)Block.ICE.id;
                                    } else {
                                        var14 = (byte)Block.WATER.id;
                                    }
                                }

                                var13 = var12;
                                if (var16 >= var5 - 1) {
                                    var3[var17] = var14;
                                } else {
                                    var3[var17] = var15;
                                }
                            } else if (var13 > 0) {
                                var13--;
                                var3[var17] = var15;
                                if (var13 == 0 && var15 == Block.SAND_BLOCK.id) {
                                    var13 = this.random.nextInt(4);
                                    var15 = (byte)Block.SANDSTONE.id;
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public Chunk getOrGenerateChunk(int var1, int var2) {
        return this.getChunk(var1, var2);
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        byte[] var3 = new byte[32768];
        this.method_4007(var1, var2, var3);
        this.biomes = this.world.getBiomeSource().method_3861(this.biomes, var1 * 16, var2 * 16, 16, 16);
        this.method_4008(var1, var2, var3, this.biomes);
        this.caveCarver.method_4004(this, this.world, var1, var2, var3);
        this.ravineCarver.method_4004(this, this.world, var1, var2, var3);
        if (this.hasStructures) {
            this.mineshaft.method_4004(this, this.world, var1, var2, var3);
            this.village.method_4004(this, this.world, var1, var2, var3);
            this.strongholdGenerator.method_4004(this, this.world, var1, var2, var3);
            this.witchHut.method_4004(this, this.world, var1, var2, var3);
        }

        Chunk var4 = new Chunk(this.world, var3, var1, var2);
        byte[] var5 = var4.getBiomeArray();

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = (byte)this.biomes[var6].id;
        }

        var4.calculateSkyLight();
        return var4;
    }

    private double[] method_4009(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        if (this.field_4829 == null) {
            this.field_4829 = new float[25];

            for (int var8 = -2; var8 <= 2; var8++) {
                for (int var9 = -2; var9 <= 2; var9++) {
                    float var10 = 10.0F / MathHelper.sqrt(var8 * var8 + var9 * var9 + 0.2F);
                    this.field_4829[var8 + 2 + (var9 + 2) * 5] = var10;
                }
            }
        }

        double var44 = 684.412;
        double var45 = 684.412;
        this.field_4827 = this.field_4821.method_121(this.field_4827, var2, var4, var5, var7, 1.121, 1.121, 0.5);
        this.field_4828 = this.field_4822.method_121(this.field_4828, var2, var4, var5, var7, 200.0, 200.0, 0.5);
        this.field_4824 = this.field_4834.method_122(this.field_4824, var2, var3, var4, var5, var6, var7, var44 / 80.0, var45 / 160.0, var44 / 80.0);
        this.field_4825 = this.field_4832.method_122(this.field_4825, var2, var3, var4, var5, var6, var7, var44, var45, var44);
        this.field_4826 = this.field_4833.method_122(this.field_4826, var2, var3, var4, var5, var6, var7, var44, var45, var44);
        boolean var43 = false;
        boolean var42 = false;
        int var12 = 0;
        int var13 = 0;

        for (int var14 = 0; var14 < var5; var14++) {
            for (int var15 = 0; var15 < var7; var15++) {
                float var16 = 0.0F;
                float var17 = 0.0F;
                float var18 = 0.0F;
                byte var19 = 2;
                Biome var20 = this.biomes[var14 + 2 + (var15 + 2) * (var5 + 5)];

                for (int var21 = -var19; var21 <= var19; var21++) {
                    for (int var22 = -var19; var22 <= var19; var22++) {
                        Biome var23 = this.biomes[var14 + var21 + 2 + (var15 + var22 + 2) * (var5 + 5)];
                        float var24 = this.field_4829[var21 + 2 + (var22 + 2) * 5] / (var23.depth + 2.0F);
                        if (var23.depth > var20.depth) {
                            var24 /= 2.0F;
                        }

                        var16 += var23.variationModifier * var24;
                        var17 += var23.depth * var24;
                        var18 += var24;
                    }
                }

                var16 /= var18;
                var17 /= var18;
                var16 = var16 * 0.9F + 0.1F;
                var17 = (var17 * 4.0F - 1.0F) / 8.0F;
                double var50 = this.field_4828[var13] / 8000.0;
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

                for (int var55 = 0; var55 < var6; var55++) {
                    double var56 = var17;
                    double var26 = var16;
                    var56 += var50 * 0.2;
                    var56 = var56 * var6 / 16.0;
                    double var28 = var6 / 2.0 + var56 * 4.0;
                    double var30 = 0.0;
                    double var32 = (var55 - var28) * 12.0 * 128.0 / 128.0 / var26;
                    if (var32 < 0.0) {
                        var32 *= 4.0;
                    }

                    double var34 = this.field_4825[var12] / 512.0;
                    double var36 = this.field_4826[var12] / 512.0;
                    double var38 = (this.field_4824[var12] / 10.0 + 1.0) / 2.0;
                    if (var38 < 0.0) {
                        var30 = var34;
                    } else if (var38 > 1.0) {
                        var30 = var36;
                    } else {
                        var30 = var34 + (var36 - var34) * var38;
                    }

                    var30 -= var32;
                    if (var55 > var6 - 4) {
                        double var40 = (var55 - (var6 - 4)) / 3.0F;
                        var30 = var30 * (1.0 - var40) + -10.0 * var40;
                    }

                    var1[var12] = var30;
                    var12++;
                }
            }
        }

        return var1;
    }

    @Override
    public boolean chunkExists(int var1, int var2) {
        return true;
    }

    @Override
    public void decorateChunk(ChunkProvider var1, int var2, int var3) {
        SandBlock.field_318 = true;
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        Biome var6 = this.world.getBiome(var4 + 16, var5 + 16);
        this.random.setSeed(this.world.getSeed());
        long var7 = this.random.nextLong() / 2L * 2L + 1L;
        long var9 = this.random.nextLong() / 2L * 2L + 1L;
        this.random.setSeed(var2 * var7 + var3 * var9 ^ this.world.getSeed());
        boolean var11 = false;
        if (this.hasStructures) {
            this.mineshaft.method_48(this.world, this.random, var2, var3);
            var11 = this.village.method_48(this.world, this.random, var2, var3);
            this.strongholdGenerator.method_48(this.world, this.random, var2, var3);
            this.witchHut.method_48(this.world, this.random, var2, var3);
        }

        if (var6 != Biome.DESERT && var6 != Biome.DESERT_HILLS && !var11 && this.random.nextInt(4) == 0) {
            int var12 = var4 + this.random.nextInt(16) + 8;
            int var13 = this.random.nextInt(128);
            int var14 = var5 + this.random.nextInt(16) + 8;
            new LakesFeature(Block.WATER.id).method_4028(this.world, this.random, var12, var13, var14);
        }

        if (!var11 && this.random.nextInt(8) == 0) {
            int var18 = var4 + this.random.nextInt(16) + 8;
            int var21 = this.random.nextInt(this.random.nextInt(120) + 8);
            int var24 = var5 + this.random.nextInt(16) + 8;
            if (var21 < 63 || this.random.nextInt(10) == 0) {
                new LakesFeature(Block.LAVA.id).method_4028(this.world, this.random, var18, var21, var24);
            }
        }

        for (int var19 = 0; var19 < 8; var19++) {
            int var22 = var4 + this.random.nextInt(16) + 8;
            int var25 = this.random.nextInt(128);
            int var15 = var5 + this.random.nextInt(16) + 8;
            new DungeonFeature().method_4028(this.world, this.random, var22, var25, var15);
        }

        var6.decorate(this.world, this.random, var4, var5);
        MobSpawnerHelper.spawnMobs(this.world, var6, var4 + 8, var5 + 8, 16, 16, this.random);
        var4 += 8;
        var5 += 8;

        for (int var20 = 0; var20 < 16; var20++) {
            for (int var23 = 0; var23 < 16; var23++) {
                int var26 = this.world.getSurfaceY(var4 + var20, var5 + var23);
                if (this.world.method_3730(var20 + var4, var26 - 1, var23 + var5)) {
                    this.world.method_4721(var20 + var4, var26 - 1, var23 + var5, Block.ICE.id, 0, 2);
                }

                if (this.world.canSnowLand(var20 + var4, var26, var23 + var5)) {
                    this.world.method_4721(var20 + var4, var26, var23 + var5, Block.SNOW_LAYER.id, 0, 2);
                }
            }
        }

        SandBlock.field_318 = false;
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
    public List method_3865(EntityCategory var1, int var2, int var3, int var4) {
        Biome var5 = this.world.getBiome(var2, var4);
        if (var5 == null) {
            return null;
        } else {
            return var5 == Biome.SWAMPLAND && var1 == EntityCategory.MONSTER && this.witchHut.method_46(var2, var3, var4)
                ? this.witchHut.getMonsterSpawns()
                : var5.getSpawnEntries(var1);
        }
    }

    @Override
    public Vec3i getFeatureLocation(World var1, String var2, int var3, int var4, int var5) {
        return "Stronghold".equals(var2) && this.strongholdGenerator != null ? this.strongholdGenerator.method_47(var1, var3, var4, var5) : null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void method_4702(int var1, int var2) {
        if (this.hasStructures) {
            this.mineshaft.method_4004(this, this.world, var1, var2, null);
            this.village.method_4004(this, this.world, var1, var2, null);
            this.strongholdGenerator.method_4004(this, this.world, var1, var2, null);
            this.witchHut.method_4004(this, this.world, var1, var2, null);
        }
    }
}


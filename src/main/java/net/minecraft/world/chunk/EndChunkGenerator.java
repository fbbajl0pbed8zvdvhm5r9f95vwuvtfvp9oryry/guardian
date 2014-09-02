package net.minecraft.world.chunk;

import java.util.List;
import java.util.Random;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.gen.NoiseGenerator;

public class EndChunkGenerator implements ChunkProvider {
    private Random random;
    private NoiseGenerator field_4856;
    private NoiseGenerator field_4857;
    private NoiseGenerator field_4858;
    public NoiseGenerator field_4847;
    public NoiseGenerator field_4848;
    private World world;
    private double[] field_4860;
    private Biome[] field_4861;
    double[] field_4849;
    double[] field_4850;
    double[] field_4851;
    double[] field_4852;
    double[] field_4853;

    public EndChunkGenerator(World var1, long var2) {
        this.world = var1;
        this.random = new Random(var2);
        this.field_4856 = new NoiseGenerator(this.random, 16);
        this.field_4857 = new NoiseGenerator(this.random, 16);
        this.field_4858 = new NoiseGenerator(this.random, 8);
        this.field_4847 = new NoiseGenerator(this.random, 10);
        this.field_4848 = new NoiseGenerator(this.random, 16);
    }

    public void method_9195(int var1, int var2, ChunkBlockStateStorage var3) {
        byte var4 = 2;
        int var5 = var4 + 1;
        byte var6 = 33;
        int var7 = var4 + 1;
        this.field_4860 = this.method_4011(this.field_4860, var1 * var4, 0, var2 * var4, var5, var6, var7);

        for (int var8 = 0; var8 < var4; var8++) {
            for (int var9 = 0; var9 < var4; var9++) {
                for (int var10 = 0; var10 < 32; var10++) {
                    double var11 = 0.25;
                    double var13 = this.field_4860[((var8 + 0) * var7 + var9 + 0) * var6 + var10 + 0];
                    double var15 = this.field_4860[((var8 + 0) * var7 + var9 + 1) * var6 + var10 + 0];
                    double var17 = this.field_4860[((var8 + 1) * var7 + var9 + 0) * var6 + var10 + 0];
                    double var19 = this.field_4860[((var8 + 1) * var7 + var9 + 1) * var6 + var10 + 0];
                    double var21 = (this.field_4860[((var8 + 0) * var7 + var9 + 0) * var6 + var10 + 1] - var13) * var11;
                    double var23 = (this.field_4860[((var8 + 0) * var7 + var9 + 1) * var6 + var10 + 1] - var15) * var11;
                    double var25 = (this.field_4860[((var8 + 1) * var7 + var9 + 0) * var6 + var10 + 1] - var17) * var11;
                    double var27 = (this.field_4860[((var8 + 1) * var7 + var9 + 1) * var6 + var10 + 1] - var19) * var11;

                    for (int var29 = 0; var29 < 4; var29++) {
                        double var30 = 0.125;
                        double var32 = var13;
                        double var34 = var15;
                        double var36 = (var17 - var13) * var30;
                        double var38 = (var19 - var15) * var30;

                        for (int var40 = 0; var40 < 8; var40++) {
                            double var41 = 0.125;
                            double var43 = var32;
                            double var45 = (var34 - var32) * var41;

                            for (int var47 = 0; var47 < 8; var47++) {
                                BlockState var48 = null;
                                if (var43 > 0.0) {
                                    var48 = Blocks.END_STONE.getDefaultState();
                                }

                                int var49 = var40 + var8 * 8;
                                int var50 = var29 + var10 * 4;
                                int var51 = var47 + var9 * 8;
                                var3.set(var49, var50, var51, var48);
                                var43 += var45;
                            }

                            var32 += var36;
                            var34 += var38;
                        }

                        var13 += var21;
                        var15 += var23;
                        var17 += var25;
                        var19 += var27;
                    }
                }
            }
        }
    }

    public void method_9196(ChunkBlockStateStorage var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                byte var4 = 1;
                int var5 = -1;
                BlockState var6 = Blocks.END_STONE.getDefaultState();
                BlockState var7 = Blocks.END_STONE.getDefaultState();

                for (int var8 = 127; var8 >= 0; var8--) {
                    BlockState var9 = var1.get(var2, var8, var3);
                    if (var9.getBlock().getMaterial() == Material.AIR) {
                        var5 = -1;
                    } else if (var9.getBlock() == Blocks.STONE) {
                        if (var5 == -1) {
                            if (var4 <= 0) {
                                var6 = Blocks.AIR.getDefaultState();
                                var7 = Blocks.END_STONE.getDefaultState();
                            }

                            var5 = var4;
                            if (var8 >= 0) {
                                var1.set(var2, var8, var3, var6);
                            } else {
                                var1.set(var2, var8, var3, var7);
                            }
                        } else if (var5 > 0) {
                            var5--;
                            var1.set(var2, var8, var3, var7);
                        }
                    }
                }
            }
        }
    }

    @Override
    public Chunk getChunk(int var1, int var2) {
        this.random.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        ChunkBlockStateStorage var3 = new ChunkBlockStateStorage();
        this.field_4861 = this.world.getBiomeSource().method_3861(this.field_4861, var1 * 16, var2 * 16, 16, 16);
        this.method_9195(var1, var2, var3);
        this.method_9196(var3);
        Chunk var4 = new Chunk(this.world, var3, var1, var2);
        byte[] var5 = var4.getBiomeArray();

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = (byte)this.field_4861[var6].id;
        }

        var4.calculateSkyLight();
        return var4;
    }

    private double[] method_4011(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        double var8 = 684.412;
        double var10 = 684.412;
        this.field_4852 = this.field_4847.method_121(this.field_4852, var2, var4, var5, var7, 1.121, 1.121, 0.5);
        this.field_4853 = this.field_4848.method_121(this.field_4853, var2, var4, var5, var7, 200.0, 200.0, 0.5);
        var8 *= 2.0;
        this.field_4849 = this.field_4858.method_122(this.field_4849, var2, var3, var4, var5, var6, var7, var8 / 80.0, var10 / 160.0, var8 / 80.0);
        this.field_4850 = this.field_4856.method_122(this.field_4850, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        this.field_4851 = this.field_4857.method_122(this.field_4851, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        int var12 = 0;

        for (int var13 = 0; var13 < var5; var13++) {
            for (int var14 = 0; var14 < var7; var14++) {
                float var15 = (var13 + var2) / 1.0F;
                float var16 = (var14 + var4) / 1.0F;
                float var17 = 100.0F - MathHelper.sqrt(var15 * var15 + var16 * var16) * 8.0F;
                if (var17 > 80.0F) {
                    var17 = 80.0F;
                }

                if (var17 < -100.0F) {
                    var17 = -100.0F;
                }

                for (int var18 = 0; var18 < var6; var18++) {
                    double var19 = 0.0;
                    double var21 = this.field_4850[var12] / 512.0;
                    double var23 = this.field_4851[var12] / 512.0;
                    double var25 = (this.field_4849[var12] / 10.0 + 1.0) / 2.0;
                    if (var25 < 0.0) {
                        var19 = var21;
                    } else if (var25 > 1.0) {
                        var19 = var23;
                    } else {
                        var19 = var21 + (var23 - var21) * var25;
                    }

                    var19 -= 8.0;
                    var19 += var17;
                    byte var27 = 2;
                    if (var18 > var6 / 2 - var27) {
                        double var28 = (var18 - (var6 / 2 - var27)) / 64.0F;
                        var28 = MathHelper.clamp(var28, 0.0, 1.0);
                        var19 = var19 * (1.0 - var28) + -3000.0 * var28;
                    }

                    var27 = 8;
                    if (var18 < var27) {
                        double var36 = (var27 - var18) / (var27 - 1.0F);
                        var19 = var19 * (1.0 - var36) + -30.0 * var36;
                    }

                    var1[var12] = var19;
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
        FallingBlock.instantFall = true;
        BlockPos var4 = new BlockPos(var2 * 16, 0, var3 * 16);
        this.world.getBiome(var4.add(16, 0, 16)).decorate(this.world, this.world.random, var4);
        FallingBlock.instantFall = false;
    }

    @Override
    public boolean isChunkModified(ChunkProvider var1, Chunk var2, int var3, int var4) {
        return false;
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
        return this.world.getBiome(var2).getSpawnEntries(var1);
    }

    @Override
    public BlockPos getNearestStructurePos(World var1, String var2, BlockPos var3) {
        return null;
    }

    @Override
    public int getLoadedChunksCount() {
        return 0;
    }

    @Override
    public void handleInitialLoad(Chunk var1, int var2, int var3) {
    }

    @Override
    public Chunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }
}


package net.minecraft.world.biome;

import java.util.Arrays;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2180;
import net.minecraft.class_2210;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.DirtBlock;
import net.minecraft.block.SandBlock;
import net.minecraft.block.WoolBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.noise.PerlinNoiseGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkBlockStateStorage;
import net.minecraft.world.gen.feature.FoliageFeature;

public class MesaBiome extends Biome {
    private BlockState[] layerBlocks;
    private long seed;
    private PerlinNoiseGenerator heightCutoffNoise;
    private PerlinNoiseGenerator heightNoise;
    private PerlinNoiseGenerator layerNoise;
    private boolean field_7249;
    private boolean field_7250;

    public MesaBiome(int var1, boolean var2, boolean var3) {
        super(var1);
        this.field_7249 = var2;
        this.field_7250 = var3;
        this.method_3839();
        this.setTemperatureAndDownfall(2.0F, 0.0F);
        this.passiveEntries.clear();
        this.topBlock = Blocks.SAND.getDefaultState().with(SandBlock.sandType, class_2210.RED_SAND);
        this.baseBlock = Blocks.STAINED_TERRACOTTA.getDefaultState();
        this.biomeDecorator.treesPerChunk = -999;
        this.biomeDecorator.deadBushesPerChunk = 20;
        this.biomeDecorator.sugarcanePerChunk = 3;
        this.biomeDecorator.cactusPerChunk = 5;
        this.biomeDecorator.flowersPerChunk = 0;
        this.passiveEntries.clear();
        if (var3) {
            this.biomeDecorator.treesPerChunk = 5;
        }
    }

    @Override
    public FoliageFeature method_3822(Random var1) {
        return this.JUNGLE_TREE_FEATURE;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getFoliageColor(BlockPos var1) {
        return 10387789;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getGrassColor(BlockPos var1) {
        return 9470285;
    }

    @Override
    public void decorate(World var1, Random var2, BlockPos var3) {
        super.decorate(var1, var2, var3);
    }

    @Override
    public void method_6420(World var1, Random var2, ChunkBlockStateStorage var3, int var4, int var5, double var6) {
        if (this.layerBlocks == null || this.seed != var1.getSeed()) {
            this.initLayerBlocks(var1.getSeed());
        }

        if (this.heightCutoffNoise == null || this.heightNoise == null || this.seed != var1.getSeed()) {
            Random var8 = new Random(this.seed);
            this.heightCutoffNoise = new PerlinNoiseGenerator(var8, 4);
            this.heightNoise = new PerlinNoiseGenerator(var8, 1);
        }

        this.seed = var1.getSeed();
        double var22 = 0.0;
        if (this.field_7249) {
            int var10 = (var4 & -16) + (var5 & 15);
            int var11 = (var5 & -16) + (var4 & 15);
            double var12 = Math.min(Math.abs(var6), this.heightCutoffNoise.noise(var10 * 0.25, var11 * 0.25));
            if (var12 > 0.0) {
                double var14 = 0.001953125;
                double var16 = Math.abs(this.heightNoise.noise(var10 * var14, var11 * var14));
                var22 = var12 * var12 * 2.5;
                double var18 = Math.ceil(var16 * 50.0) + 14.0;
                if (var22 > var18) {
                    var22 = var18;
                }

                var22 += 64.0;
            }
        }

        int var24 = var4 & 15;
        int var25 = var5 & 15;
        byte var26 = 63;
        BlockState var13 = Blocks.STAINED_TERRACOTTA.getDefaultState();
        BlockState var27 = this.baseBlock;
        int var15 = (int)(var6 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
        boolean var28 = Math.cos(var6 / 3.0 * Math.PI) > 0.0;
        int var17 = -1;
        boolean var29 = false;

        for (int var19 = 255; var19 >= 0; var19--) {
            if (var3.get(var25, var19, var24).getBlock().getMaterial() == Material.AIR && var19 < (int)var22) {
                var3.set(var25, var19, var24, Blocks.STONE.getDefaultState());
            }

            if (var19 <= var2.nextInt(5)) {
                var3.set(var25, var19, var24, Blocks.BEDROCK.getDefaultState());
            } else {
                BlockState var20 = var3.get(var25, var19, var24);
                if (var20.getBlock().getMaterial() == Material.AIR) {
                    var17 = -1;
                } else if (var20.getBlock() == Blocks.STONE) {
                    if (var17 == -1) {
                        var29 = false;
                        if (var15 <= 0) {
                            var13 = null;
                            var27 = Blocks.STONE.getDefaultState();
                        } else if (var19 >= 59 && var19 <= 64) {
                            var13 = Blocks.STAINED_TERRACOTTA.getDefaultState();
                            var27 = this.baseBlock;
                        }

                        if (var19 < 63 && (var13 == null || var13.getBlock().getMaterial() == Material.AIR)) {
                            var13 = Blocks.WATER.getDefaultState();
                        }

                        var17 = var15 + Math.max(0, var19 - 63);
                        if (var19 >= 62) {
                            if (this.field_7250 && var19 > 86 + var15 * 2) {
                                if (var28) {
                                    var3.set(var25, var19, var24, Blocks.DIRT.getDefaultState().with(DirtBlock.VARIANT, class_2180.COARSE_DIRT));
                                } else {
                                    var3.set(var25, var19, var24, Blocks.GRASS.getDefaultState());
                                }
                            } else if (var19 > 66 + var15) {
                                BlockState var21;
                                if (var19 < 64 || var19 > 127) {
                                    var21 = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.ORANGE);
                                } else if (var28) {
                                    var21 = Blocks.TERRACOTTA.getDefaultState();
                                } else {
                                    var21 = this.calculateLayerBlockState(var4, var19, var5);
                                }

                                var3.set(var25, var19, var24, var21);
                            } else {
                                var3.set(var25, var19, var24, this.topBlock);
                                var29 = true;
                            }
                        } else {
                            var3.set(var25, var19, var24, var27);
                            if (var27.getBlock() == Blocks.STAINED_TERRACOTTA) {
                                var3.set(var25, var19, var24, var27.getBlock().getDefaultState().with(WoolBlock.COLOR, DyeColor.ORANGE));
                            }
                        }
                    } else if (var17 > 0) {
                        var17--;
                        if (var29) {
                            var3.set(var25, var19, var24, Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.ORANGE));
                        } else {
                            BlockState var30 = this.calculateLayerBlockState(var4, var19, var5);
                            var3.set(var25, var19, var24, var30);
                        }
                    }
                }
            }
        }
    }

    private void initLayerBlocks(long var1) {
        this.layerBlocks = new BlockState[64];
        Arrays.fill(this.layerBlocks, Blocks.TERRACOTTA.getDefaultState());
        Random var3 = new Random(var1);
        this.layerNoise = new PerlinNoiseGenerator(var3, 1);

        for (int var12 = 0; var12 < 64; var12++) {
            var12 += var3.nextInt(5) + 1;
            if (var12 < 64) {
                this.layerBlocks[var12] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.ORANGE);
            }
        }

        int var13 = var3.nextInt(4) + 2;

        for (int var5 = 0; var5 < var13; var5++) {
            int var6 = var3.nextInt(3) + 1;
            int var7 = var3.nextInt(64);

            for (int var8 = 0; var7 + var8 < 64 && var8 < var6; var8++) {
                this.layerBlocks[var7 + var8] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.YELLOW);
            }
        }

        int var14 = var3.nextInt(4) + 2;

        for (int var15 = 0; var15 < var14; var15++) {
            int var17 = var3.nextInt(3) + 2;
            int var20 = var3.nextInt(64);

            for (int var9 = 0; var20 + var9 < 64 && var9 < var17; var9++) {
                this.layerBlocks[var20 + var9] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.BROWN);
            }
        }

        int var16 = var3.nextInt(4) + 2;

        for (int var18 = 0; var18 < var16; var18++) {
            int var21 = var3.nextInt(3) + 1;
            int var23 = var3.nextInt(64);

            for (int var10 = 0; var23 + var10 < 64 && var10 < var21; var10++) {
                this.layerBlocks[var23 + var10] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.RED);
            }
        }

        int var19 = var3.nextInt(3) + 3;
        int var22 = 0;

        for (int var24 = 0; var24 < var19; var24++) {
            byte var25 = 1;
            var22 += var3.nextInt(16) + 4;

            for (int var11 = 0; var22 + var11 < 64 && var11 < var25; var11++) {
                this.layerBlocks[var22 + var11] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.WHITE);
                if (var22 + var11 > 1 && var3.nextBoolean()) {
                    this.layerBlocks[var22 + var11 - 1] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.SILVER);
                }

                if (var22 + var11 < 63 && var3.nextBoolean()) {
                    this.layerBlocks[var22 + var11 + 1] = Blocks.STAINED_TERRACOTTA.getDefaultState().with(WoolBlock.COLOR, DyeColor.SILVER);
                }
            }
        }
    }

    private BlockState calculateLayerBlockState(int var1, int var2, int var3) {
        int var4 = (int)Math.round(this.layerNoise.noise(var1 * 1.0 / 512.0, var1 * 1.0 / 512.0) * 2.0);
        return this.layerBlocks[(var2 + var4 + 64) % 64];
    }

    @Override
    protected Biome getMutatedVariant(int var1) {
        boolean var2 = this.id == Biome.MESA.id;
        MesaBiome var3 = new MesaBiome(var1, var2, this.field_7250);
        if (!var2) {
            var3.method_6422(field_7212);
            var3.setName(this.name + " M");
        } else {
            var3.setName(this.name + " (Bryce)");
        }

        var3.seedModifier(this.field_4661, true);
        return var3;
    }
}


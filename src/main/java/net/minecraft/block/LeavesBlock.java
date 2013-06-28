package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.client.color.world.FoliageColors;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LeavesBlock extends BaseLeavesBlock {
    public static final String[] field_286 = new String[]{"oak", "spruce", "birch", "jungle"};
    public static final String[][] field_5567 = new String[][]{
        {"leaves_oak", "leaves_spruce", "leaves_birch", "leaves_jungle"},
        {"leaves_oak_opaque", "leaves_spruce_opaque", "leaves_birch_opaque", "leaves_jungle_opaque"}
    };
    @Environment(EnvType.CLIENT)
    private int field_5569;
    private Texture[][] field_5568 = new Texture[2][];
    int[] neighborBlockDecayInfo;

    protected LeavesBlock(int var1) {
        super(var1, Material.FOLIAGE, false);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return FoliageColors.getColor(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_459(int var1) {
        if ((var1 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 3) == 2 ? FoliageColors.getBirchColor() : FoliageColors.getDefaultColor();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        if ((var5 & 3) == 1) {
            return FoliageColors.getSpruceColor();
        }

        if ((var5 & 3) == 2) {
            return FoliageColors.getBirchColor();
        }

        int var6 = 0;
        int var7 = 0;
        int var8 = 0;

        for (int var9 = -1; var9 <= 1; var9++) {
            for (int var10 = -1; var10 <= 1; var10++) {
                int var11 = var1.getBiome(var2 + var10, var4 + var9).getFoliageColor();
                var6 += (var11 & 0xFF0000) >> 16;
                var7 += (var11 & 0xFF00) >> 8;
                var8 += var11 & 0xFF;
            }
        }

        return (var6 / 9 & 0xFF) << 16 | (var7 / 9 & 0xFF) << 8 | var8 / 9 & 0xFF;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        byte var7 = 1;
        int var8 = var7 + 1;
        if (var1.isRegionLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
            for (int var9 = -var7; var9 <= var7; var9++) {
                for (int var10 = -var7; var10 <= var7; var10++) {
                    for (int var11 = -var7; var11 <= var7; var11++) {
                        int var12 = var1.getBlock(var2 + var9, var3 + var10, var4 + var11);
                        if (var12 == Block.LEAVES.id) {
                            int var13 = var1.getBlockData(var2 + var9, var3 + var10, var4 + var11);
                            var1.method_4718(var2 + var9, var3 + var10, var4 + var11, var13 | 8, 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            if ((var6 & 8) != 0 && (var6 & 4) == 0) {
                byte var7 = 4;
                int var8 = var7 + 1;
                byte var9 = 32;
                int var10 = var9 * var9;
                int var11 = var9 / 2;
                if (this.neighborBlockDecayInfo == null) {
                    this.neighborBlockDecayInfo = new int[var9 * var9 * var9];
                }

                if (var1.isRegionLoaded(var2 - var8, var3 - var8, var4 - var8, var2 + var8, var3 + var8, var4 + var8)) {
                    for (int var12 = -var7; var12 <= var7; var12++) {
                        for (int var13 = -var7; var13 <= var7; var13++) {
                            for (int var14 = -var7; var14 <= var7; var14++) {
                                int var15 = var1.getBlock(var2 + var12, var3 + var13, var4 + var14);
                                if (var15 == Block.LOG.id) {
                                    this.neighborBlockDecayInfo[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = 0;
                                } else if (var15 == Block.LEAVES.id) {
                                    this.neighborBlockDecayInfo[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = -2;
                                } else {
                                    this.neighborBlockDecayInfo[(var12 + var11) * var10 + (var13 + var11) * var9 + var14 + var11] = -1;
                                }
                            }
                        }
                    }

                    for (int var16 = 1; var16 <= 4; var16++) {
                        for (int var18 = -var7; var18 <= var7; var18++) {
                            for (int var19 = -var7; var19 <= var7; var19++) {
                                for (int var20 = -var7; var20 <= var7; var20++) {
                                    if (this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11] == var16 - 1) {
                                        if (this.neighborBlockDecayInfo[(var18 + var11 - 1) * var10 + (var19 + var11) * var9 + var20 + var11] == -2) {
                                            this.neighborBlockDecayInfo[(var18 + var11 - 1) * var10 + (var19 + var11) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.neighborBlockDecayInfo[(var18 + var11 + 1) * var10 + (var19 + var11) * var9 + var20 + var11] == -2) {
                                            this.neighborBlockDecayInfo[(var18 + var11 + 1) * var10 + (var19 + var11) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11 - 1) * var9 + var20 + var11] == -2) {
                                            this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11 - 1) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11 + 1) * var9 + var20 + var11] == -2) {
                                            this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11 + 1) * var9 + var20 + var11] = var16;
                                        }

                                        if (this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11) * var9 + (var20 + var11 - 1)] == -2) {
                                            this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11) * var9 + (var20 + var11 - 1)] = var16;
                                        }

                                        if (this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11 + 1] == -2) {
                                            this.neighborBlockDecayInfo[(var18 + var11) * var10 + (var19 + var11) * var9 + var20 + var11 + 1] = var16;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                int var17 = this.neighborBlockDecayInfo[var11 * var10 + var11 * var9 + var11];
                if (var17 >= 0) {
                    var1.method_4718(var2, var3, var4, var6 & -9, 4);
                } else {
                    this.method_326(var1, var2, var3, var4);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.isBeingRainedOn(var2, var3 + 1, var4) && !var1.isTopSolid(var2, var3 - 1, var4) && var5.nextInt(15) == 1) {
            double var6 = var2 + var5.nextFloat();
            double var8 = var3 - 0.05;
            double var10 = var4 + var5.nextFloat();
            var1.spawnParticle("dripWater", var6, var8, var10, 0.0, 0.0, 0.0);
        }
    }

    private void method_326(World var1, int var2, int var3, int var4) {
        this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
        var1.method_4722(var2, var3, var4);
    }

    @Override
    public int getDropCount(Random var1) {
        return var1.nextInt(20) == 0 ? 1 : 0;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.SAPLING.id;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        if (!var1.isClient) {
            int var8 = 20;
            if ((var5 & 3) == 3) {
                var8 = 40;
            }

            if (var7 > 0) {
                var8 -= 2 << var7;
                if (var8 < 10) {
                    var8 = 10;
                }
            }

            if (var1.random.nextInt(var8) == 0) {
                int var9 = this.method_398(var5, var1.random, var7);
                this.method_422(var1, var2, var3, var4, new ItemStack(var9, 1, this.method_431(var5)));
            }

            var8 = 200;
            if (var7 > 0) {
                var8 -= 10 << var7;
                if (var8 < 40) {
                    var8 = 40;
                }
            }

            if ((var5 & 3) == 0 && var1.random.nextInt(var8) == 0) {
                this.method_422(var1, var2, var3, var4, new ItemStack(Item.APPLE, 1, 0));
            }
        }
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (!var1.isClient && var2.getMainHandStack() != null && var2.getMainHandStack().id == Item.SHEARS.id) {
            var2.incrementStat(Stats.BLOCK_STATS[this.id], 1);
            this.method_422(var1, var3, var4, var5, new ItemStack(Block.LEAVES.id, 1, var6 & 3));
        } else {
            super.method_424(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public int method_431(int var1) {
        return var1 & 3;
    }

    @Override
    public boolean hasTransparency() {
        return !this.fancyGraphics;
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(this.id, 1, var1 & 3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if ((var2 & 3) == 1) {
            return this.field_5568[this.field_5569][1];
        } else if ((var2 & 3) == 3) {
            return this.field_5568[this.field_5569][3];
        } else {
            return (var2 & 3) == 2 ? this.field_5568[this.field_5569][2] : this.field_5568[this.field_5569][0];
        }
    }

    @Environment(EnvType.CLIENT)
    public void setGraphics(boolean var1) {
        this.fancyGraphics = var1;
        this.field_5569 = var1 ? 0 : 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
        var3.add(new ItemStack(var1, 1, 3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        for (int var2 = 0; var2 < field_5567.length; var2++) {
            this.field_5568[var2] = new Texture[field_5567[var2].length];

            for (int var3 = 0; var3 < field_5567[var2].length; var3++) {
                this.field_5568[var2][var3] = var1.registerTexture(field_5567[var2][var3]);
            }
        }
    }
}


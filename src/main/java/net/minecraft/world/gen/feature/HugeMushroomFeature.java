package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class HugeMushroomFeature extends Feature {
    private int field_4887 = -1;

    public HugeMushroomFeature(int var1) {
        super(true);
        this.field_4887 = var1;
    }

    public HugeMushroomFeature() {
        super(false);
    }

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var2.nextInt(2);
        if (this.field_4887 >= 0) {
            var6 = this.field_4887;
        }

        int var7 = var2.nextInt(3) + 4;
        boolean var8 = true;
        if (var4 >= 1 && var4 + var7 + 1 < 256) {
            for (int var9 = var4; var9 <= var4 + 1 + var7; var9++) {
                byte var10 = 3;
                if (var9 <= var4 + 3) {
                    var10 = 0;
                }

                for (int var11 = var3 - var10; var11 <= var3 + var10 && var8; var11++) {
                    for (int var12 = var5 - var10; var12 <= var5 + var10 && var8; var12++) {
                        if (var9 >= 0 && var9 < 256) {
                            Block var13 = var1.getBlock(var11, var9, var12);
                            if (var13.getMaterial() != Material.AIR && var13.getMaterial() != Material.FOLIAGE) {
                                var8 = false;
                            }
                        } else {
                            var8 = false;
                        }
                    }
                }
            }

            if (!var8) {
                return false;
            }

            Block var16 = var1.getBlock(var3, var4 - 1, var5);
            if (var16 != Blocks.DIRT && var16 != Blocks.GRASS && var16 != Blocks.MYCELIUM) {
                return false;
            }

            int var17 = var4 + var7;
            if (var6 == 1) {
                var17 = var4 + var7 - 3;
            }

            for (int var18 = var17; var18 <= var4 + var7; var18++) {
                int var20 = 1;
                if (var18 < var4 + var7) {
                    var20++;
                }

                if (var6 == 0) {
                    var20 = 3;
                }

                for (int var22 = var3 - var20; var22 <= var3 + var20; var22++) {
                    for (int var14 = var5 - var20; var14 <= var5 + var20; var14++) {
                        int var15 = 5;
                        if (var22 == var3 - var20) {
                            var15--;
                        }

                        if (var22 == var3 + var20) {
                            var15++;
                        }

                        if (var14 == var5 - var20) {
                            var15 -= 3;
                        }

                        if (var14 == var5 + var20) {
                            var15 += 3;
                        }

                        if (var6 == 0 || var18 < var4 + var7) {
                            if ((var22 == var3 - var20 || var22 == var3 + var20) && (var14 == var5 - var20 || var14 == var5 + var20)) {
                                continue;
                            }

                            if (var22 == var3 - (var20 - 1) && var14 == var5 - var20) {
                                var15 = 1;
                            }

                            if (var22 == var3 - var20 && var14 == var5 - (var20 - 1)) {
                                var15 = 1;
                            }

                            if (var22 == var3 + (var20 - 1) && var14 == var5 - var20) {
                                var15 = 3;
                            }

                            if (var22 == var3 + var20 && var14 == var5 - (var20 - 1)) {
                                var15 = 3;
                            }

                            if (var22 == var3 - (var20 - 1) && var14 == var5 + var20) {
                                var15 = 7;
                            }

                            if (var22 == var3 - var20 && var14 == var5 + (var20 - 1)) {
                                var15 = 7;
                            }

                            if (var22 == var3 + (var20 - 1) && var14 == var5 + var20) {
                                var15 = 9;
                            }

                            if (var22 == var3 + var20 && var14 == var5 + (var20 - 1)) {
                                var15 = 9;
                            }
                        }

                        if (var15 == 5 && var18 < var4 + var7) {
                            var15 = 0;
                        }

                        if ((var15 != 0 || var4 >= var4 + var7 - 1) && !var1.getBlock(var22, var18, var14).isFullBlock()) {
                            this.method_4027(var1, var22, var18, var14, Block.getById(Block.getIdByBlock(Blocks.BROWN_MUSHROOM_BLOCK) + var6), var15);
                        }
                    }
                }
            }

            for (int var19 = 0; var19 < var7; var19++) {
                Block var21 = var1.getBlock(var3, var4 + var19, var5);
                if (!var21.isFullBlock()) {
                    this.method_4027(var1, var3, var4 + var19, var5, Block.getById(Block.getIdByBlock(Blocks.BROWN_MUSHROOM_BLOCK) + var6), 10);
                }
            }

            return true;
        } else {
            return false;
        }
    }
}


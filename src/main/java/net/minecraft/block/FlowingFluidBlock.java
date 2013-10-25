package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;

public class FlowingFluidBlock extends AbstractFluidBlock {
    int neighborSourceBlocks;
    boolean[] field_290 = new boolean[4];
    int[] field_291 = new int[4];

    protected FlowingFluidBlock(Material var1) {
        super(var1);
    }

    private void method_6479(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        var1.setBlock(var2, var3, var4, Block.getById(Block.getIdByBlock(this) + 1), var5, 2);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = this.method_332(var1, var2, var3, var4);
        byte var7 = 1;
        if (this.material == Material.LAVA && !var1.dimension.waterVaporizes) {
            var7 = 2;
        }

        boolean var8 = true;
        int var9 = this.getTickRate(var1);
        if (var6 > 0) {
            int var10 = -100;
            this.neighborSourceBlocks = 0;
            var10 = this.method_337(var1, var2 - 1, var3, var4, var10);
            var10 = this.method_337(var1, var2 + 1, var3, var4, var10);
            var10 = this.method_337(var1, var2, var3, var4 - 1, var10);
            var10 = this.method_337(var1, var2, var3, var4 + 1, var10);
            int var11 = var10 + var7;
            if (var11 >= 8 || var10 < 0) {
                var11 = -1;
            }

            if (this.method_332(var1, var2, var3 + 1, var4) >= 0) {
                int var12 = this.method_332(var1, var2, var3 + 1, var4);
                if (var12 >= 8) {
                    var11 = var12;
                } else {
                    var11 = var12 + 8;
                }
            }

            if (this.neighborSourceBlocks >= 2 && this.material == Material.WATER) {
                if (var1.getBlock(var2, var3 - 1, var4).getMaterial().isSolid()) {
                    var11 = 0;
                } else if (var1.getBlock(var2, var3 - 1, var4).getMaterial() == this.material && var1.getBlockData(var2, var3 - 1, var4) == 0) {
                    var11 = 0;
                }
            }

            if (this.material == Material.LAVA && var6 < 8 && var11 < 8 && var11 > var6 && var5.nextInt(4) != 0) {
                var9 *= 4;
            }

            if (var11 == var6) {
                if (var8) {
                    this.method_6479(var1, var2, var3, var4);
                }
            } else {
                var6 = var11;
                if (var6 < 0) {
                    var1.method_4722(var2, var3, var4);
                } else {
                    var1.method_4718(var2, var3, var4, var6, 2);
                    var1.method_3599(var2, var3, var4, this, var9);
                    var1.notifyOfNeighborChange(var2, var3, var4, this);
                }
            }
        } else {
            this.method_6479(var1, var2, var3, var4);
        }

        if (this.method_342(var1, var2, var3 - 1, var4)) {
            if (this.material == Material.LAVA && var1.getBlock(var2, var3 - 1, var4).getMaterial() == Material.WATER) {
                var1.method_4719(var2, var3 - 1, var4, Blocks.STONE);
                this.method_334(var1, var2, var3 - 1, var4);
                return;
            }

            if (var6 >= 8) {
                this.method_338(var1, var2, var3 - 1, var4, var6);
            } else {
                this.method_338(var1, var2, var3 - 1, var4, var6 + 8);
            }
        } else if (var6 >= 0 && (var6 == 0 || this.method_341(var1, var2, var3 - 1, var4))) {
            boolean[] var17 = this.method_340(var1, var2, var3, var4);
            int var18 = var6 + var7;
            if (var6 >= 8) {
                var18 = 1;
            }

            if (var18 >= 8) {
                return;
            }

            if (var17[0]) {
                this.method_338(var1, var2 - 1, var3, var4, var18);
            }

            if (var17[1]) {
                this.method_338(var1, var2 + 1, var3, var4, var18);
            }

            if (var17[2]) {
                this.method_338(var1, var2, var3, var4 - 1, var18);
            }

            if (var17[3]) {
                this.method_338(var1, var2, var3, var4 + 1, var18);
            }
        }
    }

    private void method_338(World var1, int var2, int var3, int var4, int var5) {
        if (this.method_342(var1, var2, var3, var4)) {
            Block var6 = var1.getBlock(var2, var3, var4);
            if (this.material == Material.LAVA) {
                this.method_334(var1, var2, var3, var4);
            } else {
                var6.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            }

            var1.setBlock(var2, var3, var4, this, var5, 3);
        }
    }

    private int method_336(World var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = 1000;

        for (int var8 = 0; var8 < 4; var8++) {
            if ((var8 != 0 || var6 != 1) && (var8 != 1 || var6 != 0) && (var8 != 2 || var6 != 3) && (var8 != 3 || var6 != 2)) {
                int var9 = var2;
                int var10 = var3;
                int var11 = var4;
                if (var8 == 0) {
                    var9--;
                }

                if (var8 == 1) {
                    var9++;
                }

                if (var8 == 2) {
                    var11--;
                }

                if (var8 == 3) {
                    var11++;
                }

                if (!this.method_341(var1, var9, var10, var11)
                    && (var1.getBlock(var9, var10, var11).getMaterial() != this.material || var1.getBlockData(var9, var10, var11) != 0)) {
                    if (!this.method_341(var1, var9, var10 - 1, var11)) {
                        return var5;
                    }

                    if (var5 < 4) {
                        int var12 = this.method_336(var1, var9, var10, var11, var5 + 1, var8);
                        if (var12 < var7) {
                            var7 = var12;
                        }
                    }
                }
            }
        }

        return var7;
    }

    private boolean[] method_340(World var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 4; var5++) {
            this.field_291[var5] = 1000;
            int var6 = var2;
            int var7 = var3;
            int var8 = var4;
            if (var5 == 0) {
                var6--;
            }

            if (var5 == 1) {
                var6++;
            }

            if (var5 == 2) {
                var8--;
            }

            if (var5 == 3) {
                var8++;
            }

            if (!this.method_341(var1, var6, var7, var8)
                && (var1.getBlock(var6, var7, var8).getMaterial() != this.material || var1.getBlockData(var6, var7, var8) != 0)) {
                if (this.method_341(var1, var6, var7 - 1, var8)) {
                    this.field_291[var5] = this.method_336(var1, var6, var7, var8, 1, var5);
                } else {
                    this.field_291[var5] = 0;
                }
            }
        }

        int var9 = this.field_291[0];

        for (int var10 = 1; var10 < 4; var10++) {
            if (this.field_291[var10] < var9) {
                var9 = this.field_291[var10];
            }
        }

        for (int var11 = 0; var11 < 4; var11++) {
            this.field_290[var11] = this.field_291[var11] == var9;
        }

        return this.field_290;
    }

    private boolean method_341(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        if (var5 == Blocks.WOODEN_DOOR || var5 == Blocks.IRON_DOOR || var5 == Blocks.STANDING_SIGN || var5 == Blocks.LADDER || var5 == Blocks.SUGARCANE) {
            return true;
        } else {
            return var5.material == Material.PORTAL ? true : var5.material.blocksMovement();
        }
    }

    protected int method_337(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.method_332(var1, var2, var3, var4);
        if (var6 < 0) {
            return var5;
        }

        if (var6 == 0) {
            this.neighborSourceBlocks++;
        }

        if (var6 >= 8) {
            var6 = 0;
        }

        return var5 >= 0 && var6 >= var5 ? var5 : var6;
    }

    private boolean method_342(World var1, int var2, int var3, int var4) {
        Material var5 = var1.getBlock(var2, var3, var4).getMaterial();
        if (var5 == this.material) {
            return false;
        } else {
            return var5 == Material.LAVA ? false : !this.method_341(var1, var2, var3, var4);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        if (var1.getBlock(var2, var3, var4) == this) {
            var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    @Override
    public boolean doImmediateUpdates() {
        return true;
    }
}


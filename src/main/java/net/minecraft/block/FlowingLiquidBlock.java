package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FlowingLiquidBlock extends LiquidBlock {
    int adjacentSources = 0;
    boolean[] spread = new boolean[4];
    int[] distanceToGap = new int[4];

    protected FlowingLiquidBlock(int var1, Material var2) {
        super(var1, var2);
    }

    private void convertToSource(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        var1.setBlockWithMetadataQuietly(var2, var3, var4, this.id + 1, var5);
        var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return this.material != Material.LAVA;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = this.getLiquidState(var1, var2, var3, var4);
        byte var7 = 1;
        if (this.material == Material.LAVA && !var1.dimension.yeetsWater) {
            var7 = 2;
        }

        boolean var8 = true;
        if (var6 > 0) {
            int var9 = -100;
            this.adjacentSources = 0;
            var9 = this.getLowestDepth(var1, var2 - 1, var3, var4, var9);
            var9 = this.getLowestDepth(var1, var2 + 1, var3, var4, var9);
            var9 = this.getLowestDepth(var1, var2, var3, var4 - 1, var9);
            var9 = this.getLowestDepth(var1, var2, var3, var4 + 1, var9);
            int var10 = var9 + var7;
            if (var10 >= 8 || var9 < 0) {
                var10 = -1;
            }

            if (this.getLiquidState(var1, var2, var3 + 1, var4) >= 0) {
                int var11 = this.getLiquidState(var1, var2, var3 + 1, var4);
                if (var11 >= 8) {
                    var10 = var11;
                } else {
                    var10 = var11 + 8;
                }
            }

            if (this.adjacentSources >= 2 && this.material == Material.WATER) {
                if (var1.getMaterial(var2, var3 - 1, var4).isSolid()) {
                    var10 = 0;
                } else if (var1.getMaterial(var2, var3 - 1, var4) == this.material && var1.getBlockMetadata(var2, var3, var4) == 0) {
                    var10 = 0;
                }
            }

            if (this.material == Material.LAVA && var6 < 8 && var10 < 8 && var10 > var6 && var5.nextInt(4) != 0) {
                var10 = var6;
                var8 = false;
            }

            if (var10 == var6) {
                if (var8) {
                    this.convertToSource(var1, var2, var3, var4);
                }
            } else {
                var6 = var10;
                if (var6 < 0) {
                    var1.setBlock(var2, var3, var4, 0);
                } else {
                    var1.setBlockMetadata(var2, var3, var4, var6);
                    var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate());
                    var1.updateNeighbors(var2, var3, var4, this.id);
                }
            }
        } else {
            this.convertToSource(var1, var2, var3, var4);
        }

        if (this.canSpreadTo(var1, var2, var3 - 1, var4)) {
            if (this.material == Material.LAVA && var1.getMaterial(var2, var3 - 1, var4) == Material.WATER) {
                var1.setBlock(var2, var3 - 1, var4, Block.STONE.id);
                this.fizz(var1, var2, var3 - 1, var4);
                return;
            }

            if (var6 >= 8) {
                this.spreadTo(var1, var2, var3 - 1, var4, var6);
            } else {
                this.spreadTo(var1, var2, var3 - 1, var4, var6 + 8);
            }
        } else if (var6 >= 0 && (var6 == 0 || this.isLiquidBlocking(var1, var2, var3 - 1, var4))) {
            boolean[] var16 = this.getSpread(var1, var2, var3, var4);
            int var17 = var6 + var7;
            if (var6 >= 8) {
                var17 = 1;
            }

            if (var17 >= 8) {
                return;
            }

            if (var16[0]) {
                this.spreadTo(var1, var2 - 1, var3, var4, var17);
            }

            if (var16[1]) {
                this.spreadTo(var1, var2 + 1, var3, var4, var17);
            }

            if (var16[2]) {
                this.spreadTo(var1, var2, var3, var4 - 1, var17);
            }

            if (var16[3]) {
                this.spreadTo(var1, var2, var3, var4 + 1, var17);
            }
        }
    }

    private void spreadTo(World var1, int var2, int var3, int var4, int var5) {
        if (this.canSpreadTo(var1, var2, var3, var4)) {
            int var6 = var1.getBlock(var2, var3, var4);
            if (var6 > 0) {
                if (this.material == Material.LAVA) {
                    this.fizz(var1, var2, var3, var4);
                } else {
                    Block.BY_ID[var6].dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
                }
            }

            var1.setBlockWithMetadata(var2, var3, var4, this.id, var5);
        }
    }

    private int getDistanceToGap(World var1, int var2, int var3, int var4, int var5, int var6) {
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

                if (!this.isLiquidBlocking(var1, var9, var10, var11)
                    && (var1.getMaterial(var9, var10, var11) != this.material || var1.getBlockMetadata(var9, var10, var11) != 0)) {
                    if (!this.isLiquidBlocking(var1, var9, var10 - 1, var11)) {
                        return var5;
                    }

                    if (var5 < 4) {
                        int var12 = this.getDistanceToGap(var1, var9, var10, var11, var5 + 1, var8);
                        if (var12 < var7) {
                            var7 = var12;
                        }
                    }
                }
            }
        }

        return var7;
    }

    private boolean[] getSpread(World var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 4; var5++) {
            this.distanceToGap[var5] = 1000;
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

            if (!this.isLiquidBlocking(var1, var6, var7, var8)
                && (var1.getMaterial(var6, var7, var8) != this.material || var1.getBlockMetadata(var6, var7, var8) != 0)) {
                if (this.isLiquidBlocking(var1, var6, var7 - 1, var8)) {
                    this.distanceToGap[var5] = this.getDistanceToGap(var1, var6, var7, var8, 1, var5);
                } else {
                    this.distanceToGap[var5] = 0;
                }
            }
        }

        int var9 = this.distanceToGap[0];

        for (int var10 = 1; var10 < 4; var10++) {
            if (this.distanceToGap[var10] < var9) {
                var9 = this.distanceToGap[var10];
            }
        }

        for (int var11 = 0; var11 < 4; var11++) {
            this.spread[var11] = this.distanceToGap[var11] == var9;
        }

        return this.spread;
    }

    private boolean isLiquidBlocking(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 == Block.WOODEN_DOOR.id || var5 == Block.IRON_DOOR.id || var5 == Block.STANDING_SIGN.id || var5 == Block.LADDER.id || var5 == Block.REEDS.id) {
            return true;
        }

        if (var5 == 0) {
            return false;
        }

        Material var6 = Block.BY_ID[var5].material;
        return var6 == Material.PORTAL ? true : var6.blocksMovement();
    }

    protected int getLowestDepth(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.getLiquidState(var1, var2, var3, var4);
        if (var6 < 0) {
            return var5;
        }

        if (var6 == 0) {
            this.adjacentSources++;
        }

        if (var6 >= 8) {
            var6 = 0;
        }

        return var5 >= 0 && var6 >= var5 ? var5 : var6;
    }

    private boolean canSpreadTo(World var1, int var2, int var3, int var4) {
        Material var5 = var1.getMaterial(var2, var3, var4);
        if (var5 == this.material) {
            return false;
        } else {
            return var5 == Material.LAVA ? false : !this.isLiquidBlocking(var1, var2, var3, var4);
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        if (var1.getBlock(var2, var3, var4) == this.id) {
            var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate());
        }
    }

    @Override
    public boolean acceptsImmediateTicks() {
        return false;
    }
}


package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class FlowingLiquidBlock extends LiquidBlock {
    int adjacentSources;
    boolean[] spread = new boolean[4];
    int[] distanceToGap = new int[4];

    protected FlowingLiquidBlock(Material var1) {
        super(var1);
    }

    private void convertToSource(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        var1.setBlockWithMetadata(var2, Block.byId(Block.getId(this) + 1), var3, 2);
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        int var4 = this.getLiquidState(var1, var2);
        byte var5 = 1;
        if (this.material == Material.LAVA && !var1.dimension.yeetsWater()) {
            var5 = 2;
        }

        boolean var6 = true;
        int var7 = this.getTickRate(var1);
        if (var4 > 0) {
            int var8 = -100;
            this.adjacentSources = 0;
            var8 = this.getLowestDepth(var1, var2.west(), var8);
            var8 = this.getLowestDepth(var1, var2.east(), var8);
            var8 = this.getLowestDepth(var1, var2.north(), var8);
            var8 = this.getLowestDepth(var1, var2.south(), var8);
            int var9 = var8 + var5;
            if (var9 >= 8 || var8 < 0) {
                var9 = -1;
            }

            if (this.getLiquidState(var1, var2.up()) >= 0) {
                int var10 = this.getLiquidState(var1, var2.up());
                if (var10 >= 8) {
                    var9 = var10;
                } else {
                    var9 = var10 + 8;
                }
            }

            if (this.adjacentSources >= 2 && this.material == Material.WATER) {
                if (var1.getBlock(var2.down()).getMaterial().isSolid()) {
                    var9 = 0;
                } else if (var1.getBlock(var2.down()).getMaterial() == this.material && var1.getBlockMetadata(var2.down()) == 0) {
                    var9 = 0;
                }
            }

            if (this.material == Material.LAVA && var4 < 8 && var9 < 8 && var9 > var4 && var3.nextInt(4) != 0) {
                var7 *= 4;
            }

            if (var9 == var4) {
                if (var6) {
                    this.convertToSource(var1, var2);
                }
            } else {
                var4 = var9;
                if (var4 < 0) {
                    var1.removeBlock(var2);
                } else {
                    var1.setBlockMetadata(var2, var4, 2);
                    var1.scheduleTick(var2, this, var7);
                    var1.updateNeighbors(var2, this);
                }
            }
        } else {
            this.convertToSource(var1, var2);
        }

        if (this.canSpreadTo(var1, var2.down())) {
            if (this.material == Material.LAVA && var1.getBlock(var2.down()).getMaterial() == Material.WATER) {
                var1.setBlock(var2.down(), Blocks.STONE);
                this.fizz(var1, var2.down());
                return;
            }

            if (var4 >= 8) {
                this.spreadTo(var1, var2.down(), var4);
            } else {
                this.spreadTo(var1, var2.down(), var4 + 8);
            }
        } else if (var4 >= 0 && (var4 == 0 || this.isLiquidBlocking(var1, var2.down()))) {
            boolean[] var15 = this.getSpread(var1, var2);
            int var16 = var4 + var5;
            if (var4 >= 8) {
                var16 = 1;
            }

            if (var16 >= 8) {
                return;
            }

            if (var15[0]) {
                this.spreadTo(var1, var2.west(), var16);
            }

            if (var15[1]) {
                this.spreadTo(var1, var2.east(), var16);
            }

            if (var15[2]) {
                this.spreadTo(var1, var2.north(), var16);
            }

            if (var15[3]) {
                this.spreadTo(var1, var2.south(), var16);
            }
        }
    }

    private void spreadTo(World var1, BlockPos var2, int var3) {
        if (this.canSpreadTo(var1, var2)) {
            Block var4 = var1.getBlock(var2);
            if (var4 != Blocks.AIR) {
                if (this.material == Material.LAVA) {
                    this.fizz(var1, var2);
                } else {
                    var4.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
                }
            }

            var1.setBlockWithMetadata(var2, this, var3, 3);
        }
    }

    private int getDistanceToGap(World var1, BlockPos var2, int var3, int var4) {
        int var5 = 1000;

        for (int var6 = 0; var6 < 4; var6++) {
            if ((var6 != 0 || var4 != 1) && (var6 != 1 || var4 != 0) && (var6 != 2 || var4 != 3) && (var6 != 3 || var4 != 2)) {
                BlockPos var7 = var2;
                if (var6 == 0) {
                    var7 = var7.west();
                }

                if (var6 == 1) {
                    var7 = var7.east();
                }

                if (var6 == 2) {
                    var7 = var7.north();
                }

                if (var6 == 3) {
                    var7 = var7.south();
                }

                if (!this.isLiquidBlocking(var1, var7) && (var1.getBlock(var7).getMaterial() != this.material || var1.getBlockMetadata(var7) != 0)) {
                    if (!this.isLiquidBlocking(var1, var7.down())) {
                        return var3;
                    }

                    if (var3 < 4) {
                        int var8 = this.getDistanceToGap(var1, var7, var3 + 1, var6);
                        if (var8 < var5) {
                            var5 = var8;
                        }
                    }
                }
            }
        }

        return var5;
    }

    private boolean[] getSpread(World var1, BlockPos var2) {
        for (int var3 = 0; var3 < 4; var3++) {
            this.distanceToGap[var3] = 1000;
            BlockPos var4 = var2;
            if (var3 == 0) {
                var4 = var4.west();
            }

            if (var3 == 1) {
                var4 = var4.east();
            }

            if (var3 == 2) {
                var4 = var4.north();
            }

            if (var3 == 3) {
                var4 = var4.south();
            }

            if (!this.isLiquidBlocking(var1, var4) && (var1.getBlock(var4).getMaterial() != this.material || var1.getBlockMetadata(var4) != 0)) {
                if (this.isLiquidBlocking(var1, var4.down())) {
                    this.distanceToGap[var3] = this.getDistanceToGap(var1, var4, 1, var3);
                } else {
                    this.distanceToGap[var3] = 0;
                }
            }
        }

        int var5 = this.distanceToGap[0];

        for (int var6 = 1; var6 < 4; var6++) {
            if (this.distanceToGap[var6] < var5) {
                var5 = this.distanceToGap[var6];
            }
        }

        for (int var7 = 0; var7 < 4; var7++) {
            this.spread[var7] = this.distanceToGap[var7] == var5;
        }

        return this.spread;
    }

    private boolean isLiquidBlocking(World var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        if (var3 == Blocks.WOODEN_DOOR || var3 == Blocks.IRON_DOOR || var3 == Blocks.STANDING_SIGN || var3 == Blocks.LADDER || var3 == Blocks.REEDS) {
            return true;
        } else {
            return var3.material == Material.PORTAL ? true : var3.material.blocksMovement();
        }
    }

    protected int getLowestDepth(World var1, BlockPos var2, int var3) {
        int var4 = this.getLiquidState(var1, var2);
        if (var4 < 0) {
            return var3;
        }

        if (var4 == 0) {
            this.adjacentSources++;
        }

        if (var4 >= 8) {
            var4 = 0;
        }

        return var3 >= 0 && var4 >= var3 ? var3 : var4;
    }

    private boolean canSpreadTo(World var1, BlockPos var2) {
        Material var3 = var1.getBlock(var2).getMaterial();
        if (var3 == this.material) {
            return false;
        } else {
            return var3 == Material.LAVA ? false : !this.isLiquidBlocking(var1, var2);
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        if (var1.getBlock(var2) == this) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }

    @Override
    public boolean acceptsImmediateTicks() {
        return true;
    }
}


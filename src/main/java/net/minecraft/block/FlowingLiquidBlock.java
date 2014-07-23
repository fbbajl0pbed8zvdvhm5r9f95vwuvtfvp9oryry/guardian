package net.minecraft.block;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class FlowingLiquidBlock extends LiquidBlock {
    int adjacentSources;

    protected FlowingLiquidBlock(Material var1) {
        super(var1);
    }

    private void convertToSource(World var1, BlockPos var2, BlockState var3) {
        var1.setBlockState(var2, getSource(this.material).defaultState().set(LEVEL, var3.get(LEVEL)), 2);
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(LEVEL);
        byte var6 = 1;
        if (this.material == Material.LAVA && !var1.dimension.yeetsWater()) {
            var6 = 2;
        }

        int var7 = this.getTickRate(var1);
        if (var5 > 0) {
            int var8 = -100;
            this.adjacentSources = 0;

            for (Direction var10 : Direction__Plane.HORIZONTAL) {
                var8 = this.getLowestDepth(var1, var2.offset(var10), var8);
            }

            int var15 = var8 + var6;
            if (var15 >= 8 || var8 < 0) {
                var15 = -1;
            }

            if (this.getLiquidState(var1, var2.up()) >= 0) {
                int var17 = this.getLiquidState(var1, var2.up());
                if (var17 >= 8) {
                    var15 = var17;
                } else {
                    var15 = var17 + 8;
                }
            }

            if (this.adjacentSources >= 2 && this.material == Material.WATER) {
                BlockState var18 = var1.getBlockState(var2.down());
                if (var18.getBlock().getMaterial().isSolid()) {
                    var15 = 0;
                } else if (var18.getBlock().getMaterial() == this.material && (Integer)var18.get(LEVEL) == 0) {
                    var15 = 0;
                }
            }

            if (this.material == Material.LAVA && var5 < 8 && var15 < 8 && var15 > var5 && var4.nextInt(4) != 0) {
                var7 *= 4;
            }

            if (var15 == var5) {
                this.convertToSource(var1, var2, var3);
            } else {
                var5 = var15;
                if (var5 < 0) {
                    var1.removeBlock(var2);
                } else {
                    var3 = var3.set(LEVEL, var5);
                    var1.setBlockState(var2, var3, 2);
                    var1.scheduleTick(var2, this, var7);
                    var1.updateNeighbors(var2, this);
                }
            }
        } else {
            this.convertToSource(var1, var2, var3);
        }

        BlockState var14 = var1.getBlockState(var2.down());
        if (this.canSpreadTo(var1, var2.down(), var14)) {
            if (this.material == Material.LAVA && var1.getBlockState(var2.down()).getBlock().getMaterial() == Material.WATER) {
                var1.setBlockState(var2.down(), Blocks.STONE.defaultState());
                this.fizz(var1, var2.down());
                return;
            }

            if (var5 >= 8) {
                this.spreadTo(var1, var2.down(), var14, var5);
            } else {
                this.spreadTo(var1, var2.down(), var14, var5 + 8);
            }
        } else if (var5 >= 0 && (var5 == 0 || this.isLiquidBlocking(var1, var2.down(), var14))) {
            Set var16 = this.getSpread(var1, var2);
            int var19 = var5 + var6;
            if (var5 >= 8) {
                var19 = 1;
            }

            if (var19 >= 8) {
                return;
            }

            for (Direction var12 : var16) {
                this.spreadTo(var1, var2.offset(var12), var1.getBlockState(var2.offset(var12)), var19);
            }
        }
    }

    private void spreadTo(World var1, BlockPos var2, BlockState var3, int var4) {
        if (this.canSpreadTo(var1, var2, var3)) {
            if (var3.getBlock() != Blocks.AIR) {
                if (this.material == Material.LAVA) {
                    this.fizz(var1, var2);
                } else {
                    var3.getBlock().dropItems(var1, var2, var3, 0);
                }
            }

            var1.setBlockState(var2, this.defaultState().set(LEVEL, var4), 3);
        }
    }

    private int getDistanceToGap(World var1, BlockPos var2, int var3, Direction var4) {
        int var5 = 1000;

        for (Direction var7 : Direction__Plane.HORIZONTAL) {
            if (var7 != var4) {
                BlockPos var8 = var2.offset(var7);
                BlockState var9 = var1.getBlockState(var8);
                if (!this.isLiquidBlocking(var1, var8, var9) && (var9.getBlock().getMaterial() != this.material || (Integer)var9.get(LEVEL) > 0)) {
                    if (!this.isLiquidBlocking(var1, var8.down(), var9)) {
                        return var3;
                    }

                    if (var3 < 4) {
                        int var10 = this.getDistanceToGap(var1, var8, var3 + 1, var7.getOpposite());
                        if (var10 < var5) {
                            var5 = var10;
                        }
                    }
                }
            }
        }

        return var5;
    }

    private Set getSpread(World var1, BlockPos var2) {
        int var3 = 1000;
        EnumSet var4 = EnumSet.noneOf(Direction.class);

        for (Direction var6 : Direction__Plane.HORIZONTAL) {
            BlockPos var7 = var2.offset(var6);
            BlockState var8 = var1.getBlockState(var7);
            if (!this.isLiquidBlocking(var1, var7, var8) && (var8.getBlock().getMaterial() != this.material || (Integer)var8.get(LEVEL) > 0)) {
                int var9;
                if (this.isLiquidBlocking(var1, var7.down(), var1.getBlockState(var7.down()))) {
                    var9 = this.getDistanceToGap(var1, var7, 1, var6.getOpposite());
                } else {
                    var9 = 0;
                }

                if (var9 < var3) {
                    var4.clear();
                }

                if (var9 <= var3) {
                    var4.add(var6);
                    var3 = var9;
                }
            }
        }

        return var4;
    }

    private boolean isLiquidBlocking(World var1, BlockPos var2, BlockState var3) {
        Block var4 = var1.getBlockState(var2).getBlock();
        if (var4 == Blocks.WOODEN_DOOR || var4 == Blocks.IRON_DOOR || var4 == Blocks.STANDING_SIGN || var4 == Blocks.LADDER || var4 == Blocks.REEDS) {
            return true;
        } else {
            return var4.material == Material.PORTAL ? true : var4.material.blocksMovement();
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

    private boolean canSpreadTo(World var1, BlockPos var2, BlockState var3) {
        Material var4 = var3.getBlock().getMaterial();
        return var4 != this.material && var4 != Material.LAVA && !this.isLiquidBlocking(var1, var2, var3);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (!this.checkSpreadCollisions(var1, var2, var3)) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
        }
    }
}


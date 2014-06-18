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

            for (Direction var12 : Direction__Plane.HORIZONTAL.get()) {
                var8 = this.getLowestDepth(var1, var2.offset(var12), var8);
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
                if (var1.getBlock(var2.down()).getMaterial().isSolid()) {
                    var15 = 0;
                } else if (var1.getBlock(var2.down()).getMaterial() == this.material && var1.getBlockMetadata(var2.down()) == 0) {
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
            if (this.material == Material.LAVA && var1.getBlock(var2.down()).getMaterial() == Material.WATER) {
                var1.setBlock(var2.down(), Blocks.STONE);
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
            int var18 = var5 + var6;
            if (var5 >= 8) {
                var18 = 1;
            }

            if (var18 >= 8) {
                return;
            }

            for (Direction var20 : var16) {
                this.spreadTo(var1, var2.offset(var20), var1.getBlockState(var2.offset(var20)), var18);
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

            var1.setBlockWithMetadata(var2, this, var4, 3);
        }
    }

    private int getDistanceToGap(World var1, BlockPos var2, int var3, Direction var4) {
        int var5 = 1000;

        for (Direction var9 : Direction__Plane.HORIZONTAL.get()) {
            if (var9 != var4) {
                BlockPos var10 = var2.offset(var9);
                BlockState var11 = var1.getBlockState(var10);
                if (!this.isLiquidBlocking(var1, var10, var11) && (var11.getBlock().getMaterial() != this.material || (Integer)var11.get(LEVEL) > 0)) {
                    if (!this.isLiquidBlocking(var1, var10.down(), var11)) {
                        return var3;
                    }

                    if (var3 < 4) {
                        int var12 = this.getDistanceToGap(var1, var10, var3 + 1, var9.getOpposite());
                        if (var12 < var5) {
                            var5 = var12;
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

        for (Direction var8 : Direction__Plane.HORIZONTAL.get()) {
            BlockPos var9 = var2.offset(var8);
            BlockState var10 = var1.getBlockState(var9);
            if (!this.isLiquidBlocking(var1, var9, var10) && (var10.getBlock().getMaterial() != this.material || (Integer)var10.get(LEVEL) > 0)) {
                int var11;
                if (this.isLiquidBlocking(var1, var9.down(), var1.getBlockState(var9.down()))) {
                    var11 = this.getDistanceToGap(var1, var9, 1, var8.getOpposite());
                } else {
                    var11 = 0;
                }

                if (var11 < var3) {
                    var4.clear();
                }

                if (var11 <= var3) {
                    var4.add(var8);
                    var3 = var11;
                }
            }
        }

        return var4;
    }

    private boolean isLiquidBlocking(World var1, BlockPos var2, BlockState var3) {
        Block var4 = var1.getBlock(var2);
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


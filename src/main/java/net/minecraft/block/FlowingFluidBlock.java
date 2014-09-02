package net.minecraft.block;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FlowingFluidBlock extends AbstractFluidBlock {
    int neighborSourceBlocks;

    protected FlowingFluidBlock(Material var1) {
        super(var1);
    }

    private void setFluidBlock(World var1, BlockPos var2, BlockState var3) {
        var1.setBlockState(var2, getFluidByMaterial(this.material).getDefaultState().with(LEVEL, var3.get(LEVEL)), 2);
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        int var5 = (Integer)var3.get(LEVEL);
        byte var6 = 1;
        if (this.material == Material.LAVA && !var1.dimension.doesWaterVaporize()) {
            var6 = 2;
        }

        int var7 = this.getTickRate(var1);
        if (var5 > 0) {
            int var8 = -100;
            this.neighborSourceBlocks = 0;

            for (Direction var10 : class_2560.HORIZONTAL) {
                var8 = this.getFluidLevelFromNeighbor(var1, var2.offset(var10), var8);
            }

            int var15 = var8 + var6;
            if (var15 >= 8 || var8 < 0) {
                var15 = -1;
            }

            if (this.getFluidLevel(var1, var2.up()) >= 0) {
                int var17 = this.getFluidLevel(var1, var2.up());
                if (var17 >= 8) {
                    var15 = var17;
                } else {
                    var15 = var17 + 8;
                }
            }

            if (this.neighborSourceBlocks >= 2 && this.material == Material.WATER) {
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
                this.setFluidBlock(var1, var2, var3);
            } else {
                var5 = var15;
                if (var5 < 0) {
                    var1.setAir(var2);
                } else {
                    var3 = var3.with(LEVEL, var5);
                    var1.setBlockState(var2, var3, 2);
                    var1.createAndScheduleBlockTick(var2, this, var7);
                    var1.updateNeighborsAlways(var2, this);
                }
            }
        } else {
            this.setFluidBlock(var1, var2, var3);
        }

        BlockState var14 = var1.getBlockState(var2.down());
        if (this.canFlowTo(var1, var2.down(), var14)) {
            if (this.material == Material.LAVA && var1.getBlockState(var2.down()).getBlock().getMaterial() == Material.WATER) {
                var1.setBlockState(var2.down(), Blocks.STONE.getDefaultState());
                this.playExtinguishEffects(var1, var2.down());
                return;
            }

            if (var5 >= 8) {
                this.flowTo(var1, var2.down(), var14, var5);
            } else {
                this.flowTo(var1, var2.down(), var14, var5 + 8);
            }
        } else if (var5 >= 0 && (var5 == 0 || this.blocksFluidFlow(var1, var2.down(), var14))) {
            Set var16 = this.getFlowDirections(var1, var2);
            int var19 = var5 + var6;
            if (var5 >= 8) {
                var19 = 1;
            }

            if (var19 >= 8) {
                return;
            }

            for (Direction var12 : var16) {
                this.flowTo(var1, var2.offset(var12), var1.getBlockState(var2.offset(var12)), var19);
            }
        }
    }

    private void flowTo(World var1, BlockPos var2, BlockState var3, int var4) {
        if (this.canFlowTo(var1, var2, var3)) {
            if (var3.getBlock() != Blocks.AIR) {
                if (this.material == Material.LAVA) {
                    this.playExtinguishEffects(var1, var2);
                } else {
                    var3.getBlock().dropAsItem(var1, var2, var3, 0);
                }
            }

            var1.setBlockState(var2, this.getDefaultState().with(LEVEL, var4), 3);
        }
    }

    private int getFlowDistance(World var1, BlockPos var2, int var3, Direction var4) {
        int var5 = 1000;

        for (Direction var7 : class_2560.HORIZONTAL) {
            if (var7 != var4) {
                BlockPos var8 = var2.offset(var7);
                BlockState var9 = var1.getBlockState(var8);
                if (!this.blocksFluidFlow(var1, var8, var9) && (var9.getBlock().getMaterial() != this.material || (Integer)var9.get(LEVEL) > 0)) {
                    if (!this.blocksFluidFlow(var1, var8.down(), var9)) {
                        return var3;
                    }

                    if (var3 < 4) {
                        int var10 = this.getFlowDistance(var1, var8, var3 + 1, var7.getOpposite());
                        if (var10 < var5) {
                            var5 = var10;
                        }
                    }
                }
            }
        }

        return var5;
    }

    private Set getFlowDirections(World var1, BlockPos var2) {
        int var3 = 1000;
        EnumSet var4 = EnumSet.noneOf(Direction.class);

        for (Direction var6 : class_2560.HORIZONTAL) {
            BlockPos var7 = var2.offset(var6);
            BlockState var8 = var1.getBlockState(var7);
            if (!this.blocksFluidFlow(var1, var7, var8) && (var8.getBlock().getMaterial() != this.material || (Integer)var8.get(LEVEL) > 0)) {
                int var9;
                if (this.blocksFluidFlow(var1, var7.down(), var1.getBlockState(var7.down()))) {
                    var9 = this.getFlowDistance(var1, var7, 1, var6.getOpposite());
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

    private boolean blocksFluidFlow(World var1, BlockPos var2, BlockState var3) {
        Block var4 = var1.getBlockState(var2).getBlock();
        if (var4 instanceof DoorBlock || var4 == Blocks.STANDING_SIGN || var4 == Blocks.LADDER || var4 == Blocks.SUGARCANE) {
            return true;
        } else {
            return var4.material == Material.PORTAL ? true : var4.material.blocksMovement();
        }
    }

    protected int getFluidLevelFromNeighbor(World var1, BlockPos var2, int var3) {
        int var4 = this.getFluidLevel(var1, var2);
        if (var4 < 0) {
            return var3;
        }

        if (var4 == 0) {
            this.neighborSourceBlocks++;
        }

        if (var4 >= 8) {
            var4 = 0;
        }

        return var3 >= 0 && var4 >= var3 ? var3 : var4;
    }

    private boolean canFlowTo(World var1, BlockPos var2, BlockState var3) {
        Material var4 = var3.getBlock().getMaterial();
        return var4 != this.material && var4 != Material.LAVA && !this.blocksFluidFlow(var1, var2, var3);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (!this.canChangeFromLava(var1, var2, var3)) {
            var1.createAndScheduleBlockTick(var2, this, this.getTickRate(var1));
        }
    }
}


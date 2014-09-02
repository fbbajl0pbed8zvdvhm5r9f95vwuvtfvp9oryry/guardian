package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class FluidBlock extends AbstractFluidBlock {
    protected FluidBlock(Material var1) {
        super(var1);
        this.setTickRandomly(false);
        if (var1 == Material.LAVA) {
            this.setTickRandomly(true);
        }
    }

    @Override
    public void neighborUpdate(World var1, BlockPos var2, BlockState var3, Block var4) {
        if (!this.canChangeFromLava(var1, var2, var3)) {
            this.updateLevel(var1, var2, var3);
        }
    }

    private void updateLevel(World var1, BlockPos var2, BlockState var3) {
        FlowingFluidBlock var4 = getFlowingFluidByMaterial(this.material);
        var1.setBlockState(var2, var4.getDefaultState().with(LEVEL, var3.get(LEVEL)), 2);
        var1.createAndScheduleBlockTick(var2, var4, this.getTickRate(var1));
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.material == Material.LAVA) {
            if (var1.getGameRules().getBoolean("doFireTick")) {
                int var5 = var4.nextInt(3);
                if (var5 > 0) {
                    BlockPos var6 = var2;

                    for (int var7 = 0; var7 < var5; var7++) {
                        var6 = var6.add(var4.nextInt(3) - 1, 1, var4.nextInt(3) - 1);
                        Block var8 = var1.getBlockState(var6).getBlock();
                        if (var8.material == Material.AIR) {
                            if (this.isAdjacentBurnable(var1, var6)) {
                                var1.setBlockState(var6, Blocks.FIRE.getDefaultState());
                                return;
                            }
                        } else if (var8.material.blocksMovement()) {
                            return;
                        }
                    }
                } else {
                    for (int var9 = 0; var9 < 3; var9++) {
                        BlockPos var10 = var2.add(var4.nextInt(3) - 1, 0, var4.nextInt(3) - 1);
                        if (var1.isAir(var10.up()) && this.isBurnable(var1, var10)) {
                            var1.setBlockState(var10.up(), Blocks.FIRE.getDefaultState());
                        }
                    }
                }
            }
        }
    }

    protected boolean isAdjacentBurnable(World var1, BlockPos var2) {
        for (Direction var6 : Direction.values()) {
            if (this.isBurnable(var1, var2.offset(var6))) {
                return true;
            }
        }

        return false;
    }

    private boolean isBurnable(World var1, BlockPos var2) {
        return var1.getBlockState(var2).getBlock().getMaterial().isBurnable();
    }
}


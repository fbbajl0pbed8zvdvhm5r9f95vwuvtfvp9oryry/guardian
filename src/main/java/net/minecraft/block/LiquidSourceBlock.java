package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class LiquidSourceBlock extends LiquidBlock {
    protected LiquidSourceBlock(Material var1) {
        super(var1);
        this.setTicksRandomly(false);
        if (var1 == Material.LAVA) {
            this.setTicksRandomly(true);
        }
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        super.neighborChanged(var1, var2, var3);
        if (var1.getBlock(var2) == this) {
            this.convertToFlowing(var1, var2);
        }
    }

    private void convertToFlowing(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        var1.setBlockWithMetadata(var2, Block.byId(Block.getId(this) - 1), var3, 2);
        var1.scheduleTick(var2, Block.byId(Block.getId(this) - 1), this.getTickRate(var1));
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (this.material == Material.LAVA) {
            if (!var1.getGameRules().getBoolean("doFireTick")) {
                return;
            }

            int var4 = var3.nextInt(3);
            if (var4 > 0) {
                BlockPos var5 = var2;

                for (int var6 = 0; var6 < var4; var6++) {
                    var5 = var5.add(var3.nextInt(3) - 1, 1, var3.nextInt(3) - 1);
                    Block var7 = var1.getBlock(var5);
                    if (var7.material == Material.AIR) {
                        if (this.hasFlammableNeighbor(var1, var5)) {
                            var1.setBlock(var5, Blocks.FIRE);
                            return;
                        }
                    } else if (var7.material.blocksMovement()) {
                        return;
                    }
                }
            } else {
                for (int var8 = 0; var8 < 3; var8++) {
                    BlockPos var9 = var2.add(var3.nextInt(3) - 1, 0, var3.nextInt(3) - 1);
                    if (var1.isAir(var9.up()) && this.isFlammable(var1, var9)) {
                        var1.setBlock(var9.up(), Blocks.FIRE);
                    }
                }
            }
        }
    }

    protected boolean hasFlammableNeighbor(World var1, BlockPos var2) {
        for (Direction var6 : Direction.values()) {
            if (this.isFlammable(var1, var2.offset(var6))) {
                return true;
            }
        }

        return false;
    }

    private boolean isFlammable(World var1, BlockPos var2) {
        return var1.getBlock(var2).getMaterial().isFlammable();
    }
}


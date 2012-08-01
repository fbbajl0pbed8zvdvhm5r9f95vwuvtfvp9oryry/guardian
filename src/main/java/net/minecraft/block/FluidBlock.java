package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FluidBlock extends AbstractFluidBlock {
    protected FluidBlock(int var1, Material var2) {
        super(var1, var2);
        this.setTickRandomly(false);
        if (var2 == Material.LAVA) {
            this.setTickRandomly(true);
        }
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return this.material != Material.LAVA;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        super.onNeighborUpdate(var1, var2, var3, var4, var5);
        if (var1.getBlock(var2, var3, var4) == this.id) {
            this.method_343(var1, var2, var3, var4);
        }
    }

    private void method_343(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        var1.field_4555 = true;
        var1.method_3673(var2, var3, var4, this.id - 1, var5);
        var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        var1.method_3599(var2, var3, var4, this.id - 1, this.method_473());
        var1.field_4555 = false;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.material == Material.LAVA) {
            int var6 = var5.nextInt(3);

            for (int var7 = 0; var7 < var6; var7++) {
                var2 += var5.nextInt(3) - 1;
                var3++;
                var4 += var5.nextInt(3) - 1;
                int var8 = var1.getBlock(var2, var3, var4);
                if (var8 == 0) {
                    if (this.method_344(var1, var2 - 1, var3, var4)
                        || this.method_344(var1, var2 + 1, var3, var4)
                        || this.method_344(var1, var2, var3, var4 - 1)
                        || this.method_344(var1, var2, var3, var4 + 1)
                        || this.method_344(var1, var2, var3 - 1, var4)
                        || this.method_344(var1, var2, var3 + 1, var4)) {
                        var1.method_3690(var2, var3, var4, Block.FIRE.id);
                        return;
                    }
                } else if (Block.BLOCKS[var8].material.blocksMovement()) {
                    return;
                }
            }

            if (var6 == 0) {
                int var12 = var2;
                int var13 = var4;

                for (int var9 = 0; var9 < 3; var9++) {
                    var2 = var12 + var5.nextInt(3) - 1;
                    var4 = var13 + var5.nextInt(3) - 1;
                    if (var1.isAir(var2, var3 + 1, var4) && this.method_344(var1, var2, var3, var4)) {
                        var1.method_3690(var2, var3 + 1, var4, Block.FIRE.id);
                    }
                }
            }
        }
    }

    private boolean method_344(World var1, int var2, int var3, int var4) {
        return var1.getMaterial(var2, var3, var4).isBurnable();
    }
}


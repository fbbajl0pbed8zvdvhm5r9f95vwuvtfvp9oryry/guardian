package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class LiquidSourceBlock extends LiquidBlock {
    protected LiquidSourceBlock(int var1, Material var2) {
        super(var1, var2);
        this.setTicksRandomly(false);
        if (var2 == Material.LAVA) {
            this.setTicksRandomly(true);
        }
    }

    @Override
    public boolean canWalkThrough(WorldView var1, int var2, int var3, int var4) {
        return this.material != Material.LAVA;
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        super.neighborChanged(var1, var2, var3, var4, var5);
        if (var1.getBlock(var2, var3, var4) == this.id) {
            this.convertToFlowing(var1, var2, var3, var4);
        }
    }

    private void convertToFlowing(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        var1.suppressNeighborChangedUpdates = true;
        var1.setBlockWithMetadataQuietly(var2, var3, var4, this.id - 1, var5);
        var1.notifyRegionChanged(var2, var3, var4, var2, var3, var4);
        var1.scheduleTick(var2, var3, var4, this.id - 1, this.getTickRate());
        var1.suppressNeighborChangedUpdates = false;
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.material == Material.LAVA) {
            int var6 = var5.nextInt(3);

            for (int var7 = 0; var7 < var6; var7++) {
                var2 += var5.nextInt(3) - 1;
                var3++;
                var4 += var5.nextInt(3) - 1;
                int var8 = var1.getBlock(var2, var3, var4);
                if (var8 == 0) {
                    if (this.isFlammable(var1, var2 - 1, var3, var4)
                        || this.isFlammable(var1, var2 + 1, var3, var4)
                        || this.isFlammable(var1, var2, var3, var4 - 1)
                        || this.isFlammable(var1, var2, var3, var4 + 1)
                        || this.isFlammable(var1, var2, var3 - 1, var4)
                        || this.isFlammable(var1, var2, var3 + 1, var4)) {
                        var1.setBlock(var2, var3, var4, Block.FIRE.id);
                        return;
                    }
                } else if (Block.BY_ID[var8].material.blocksMovement()) {
                    return;
                }
            }

            if (var6 == 0) {
                int var12 = var2;
                int var13 = var4;

                for (int var9 = 0; var9 < 3; var9++) {
                    var2 = var12 + var5.nextInt(3) - 1;
                    var4 = var13 + var5.nextInt(3) - 1;
                    if (var1.isAir(var2, var3 + 1, var4) && this.isFlammable(var1, var2, var3, var4)) {
                        var1.setBlock(var2, var3 + 1, var4, Block.FIRE.id);
                    }
                }
            }
        }
    }

    private boolean isFlammable(World var1, int var2, int var3, int var4) {
        return var1.getMaterial(var2, var3, var4).isFlammable();
    }
}


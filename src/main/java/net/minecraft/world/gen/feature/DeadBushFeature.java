package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DeadBushFeature extends Feature {
    private Block deadBush;

    public DeadBushFeature(Block var1) {
        this.deadBush = var1;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlock(var3)).getMaterial() == Material.AIR || var4.getMaterial() == Material.LEAVES) && var3.getY() > 0) {
            var3 = var3.down();
        }

        for (int var5 = 0; var5 < 4; var5++) {
            BlockPos var6 = new BlockPos(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var6) && this.deadBush.canSurvive(var1, var6)) {
                var1.setBlockWithMetadata(var6, this.deadBush, 0, 2);
            }
        }

        return true;
    }
}


package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockVeinFeature extends Feature {
    private final Block block;
    private final int size;

    public BlockVeinFeature(Block var1, int var2) {
        super(false);
        this.block = var1;
        this.size = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var3.getY() > 3) {
            if (!var1.isAir(var3.down())) {
                Block var4 = var1.getBlockState(var3.down()).getBlock();
                if (var4 == Blocks.GRASS || var4 == Blocks.DIRT || var4 == Blocks.STONE) {
                    break;
                }
            }

            var3 = var3.down();
        }

        if (var3.getY() <= 3) {
            return false;
        }

        int var12 = this.size;

        for (int var5 = 0; var12 >= 0 && var5 < 3; var5++) {
            int var6 = var12 + var2.nextInt(2);
            int var7 = var12 + var2.nextInt(2);
            int var8 = var12 + var2.nextInt(2);
            float var9 = (var6 + var7 + var8) * 0.333F + 0.5F;

            for (BlockPos var11 : BlockPos.iterateRegion(var3.add(-var6, -var7, -var8), var3.add(var6, var7, var8))) {
                if (var11.squaredDistanceTo(var3) <= var9 * var9) {
                    var1.setBlockState(var11, this.block.defaultState(), 4);
                }
            }

            var3 = var3.add(-(var12 + 1) + var2.nextInt(2 + var12 * 2), 0 - var2.nextInt(2), -(var12 + 1) + var2.nextInt(2 + var12 * 2));
        }

        return true;
    }
}


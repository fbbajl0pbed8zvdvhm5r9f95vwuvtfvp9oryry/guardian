package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class JungleBushFeature extends JungleTreeFeature {
    private final BlockState bushLeafState;
    private final BlockState bushLogState;

    public JungleBushFeature(BlockState var1, BlockState var2) {
        super(false);
        this.bushLogState = var1;
        this.bushLeafState = var2;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.AIR || var4.getMaterial() == Material.FOLIAGE) && var3.getY() > 0) {
            var3 = var3.down();
        }

        Block var5 = var1.getBlockState(var3).getBlock();
        if (var5 == Blocks.DIRT || var5 == Blocks.GRASS) {
            var3 = var3.up();
            this.setBlockStateWithoutUpdatingNeighbors(var1, var3, this.bushLogState);

            for (int var6 = var3.getY(); var6 <= var3.getY() + 2; var6++) {
                int var7 = var6 - var3.getY();
                int var8 = 2 - var7;

                for (int var9 = var3.getX() - var8; var9 <= var3.getX() + var8; var9++) {
                    int var10 = var9 - var3.getX();

                    for (int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8; var11++) {
                        int var12 = var11 - var3.getZ();
                        if (Math.abs(var10) != var8 || Math.abs(var12) != var8 || var2.nextInt(2) != 0) {
                            BlockPos var13 = new BlockPos(var9, var6, var11);
                            if (!var1.getBlockState(var13).getBlock().isFullBlock()) {
                                this.setBlockStateWithoutUpdatingNeighbors(var1, var13, this.bushLeafState);
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}


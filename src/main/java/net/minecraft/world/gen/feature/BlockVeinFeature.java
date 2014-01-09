package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockVeinFeature extends Feature {
    private Block block;
    private int size;

    public BlockVeinFeature(Block var1, int var2) {
        super(false);
        this.block = var1;
        this.size = var2;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var3.getY() > 3) {
            if (!var1.isAir(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()))) {
                Block var4 = var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ()));
                if (var4 == Blocks.GRASS || var4 == Blocks.DIRT || var4 == Blocks.STONE) {
                    break;
                }
            }

            var3 = var3.down();
        }

        if (var3.getY() <= 3) {
            return false;
        }

        int var16 = this.size;

        for (int var5 = 0; var16 >= 0 && var5 < 3; var5++) {
            int var6 = var16 + var2.nextInt(2);
            int var7 = var16 + var2.nextInt(2);
            int var8 = var16 + var2.nextInt(2);
            float var9 = (var6 + var7 + var8) * 0.333F + 0.5F;

            for (int var10 = var3.getX() - var6; var10 <= var3.getX() + var6; var10++) {
                for (int var11 = var3.getZ() - var8; var11 <= var3.getZ() + var8; var11++) {
                    for (int var12 = var3.getY() - var7; var12 <= var3.getY() + var7; var12++) {
                        float var13 = var10 - var3.getX();
                        float var14 = var11 - var3.getZ();
                        float var15 = var12 - var3.getY();
                        if (!(var13 * var13 + var14 * var14 + var15 * var15 > var9 * var9)) {
                            var1.setBlockWithMetadata(new BlockPos(var10, var12, var11), this.block, 0, 4);
                        }
                    }
                }
            }

            var3 = var3.add(-(var16 + 1) + var2.nextInt(2 + var16 * 2), 0 - var2.nextInt(2), -(var16 + 1) + var2.nextInt(2 + var16 * 2));
        }

        return true;
    }
}


package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EnderCrystalEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class EndPillarFeature extends Feature {
    private Block block;

    public EndPillarFeature(Block var1) {
        this.block = var1;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        if (var1.isAir(var3) && var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ())) == this.block) {
            int var4 = var2.nextInt(32) + 6;
            int var5 = var2.nextInt(4) + 1;

            for (int var6 = var3.getX() - var5; var6 <= var3.getX() + var5; var6++) {
                for (int var7 = var3.getZ() - var5; var7 <= var3.getZ() + var5; var7++) {
                    int var8 = var6 - var3.getX();
                    int var9 = var7 - var3.getZ();
                    if (var8 * var8 + var9 * var9 <= var5 * var5 + 1 && var1.getBlock(new BlockPos(var6, var3.getY() - 1, var7)) != this.block) {
                        return false;
                    }
                }
            }

            for (int var11 = var3.getY(); var11 < var3.getY() + var4 && var11 < 256; var11++) {
                for (int var13 = var3.getX() - var5; var13 <= var3.getX() + var5; var13++) {
                    for (int var14 = var3.getZ() - var5; var14 <= var3.getZ() + var5; var14++) {
                        int var15 = var13 - var3.getX();
                        int var10 = var14 - var3.getZ();
                        if (var15 * var15 + var10 * var10 <= var5 * var5 + 1) {
                            var1.setBlockWithMetadata(new BlockPos(var13, var11, var14), Blocks.OBSIDIAN, 0, 2);
                        }
                    }
                }
            }

            EnderCrystalEntity var12 = new EnderCrystalEntity(var1);
            var12.setPositionAndAngles(var3.getX() + 0.5F, var3.getY() + var4, var3.getZ() + 0.5F, var2.nextFloat() * 360.0F, 0.0F);
            var1.addEntity(var12);
            var1.setBlockWithMetadata(new BlockPos(var3.getX(), var3.getY() + var4, var3.getZ()), Blocks.BEDROCK, 0, 2);
            return true;
        } else {
            return false;
        }
    }
}


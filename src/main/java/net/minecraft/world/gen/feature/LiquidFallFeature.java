package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class LiquidFallFeature extends Feature {
    private Block liquid;

    public LiquidFallFeature(Block var1) {
        this.liquid = var1;
    }

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        if (var1.getBlock(new BlockPos(var3.getX(), var3.getY() + 1, var3.getZ())) != Blocks.STONE) {
            return false;
        }

        if (var1.getBlock(new BlockPos(var3.getX(), var3.getY() - 1, var3.getZ())) != Blocks.STONE) {
            return false;
        }

        if (var1.getBlock(var3).getMaterial() != Material.AIR && var1.getBlock(var3) != Blocks.STONE) {
            return false;
        }

        int var4 = 0;
        if (var1.getBlock(new BlockPos(var3.getX() - 1, var3.getY(), var3.getZ())) == Blocks.STONE) {
            var4++;
        }

        if (var1.getBlock(new BlockPos(var3.getX() + 1, var3.getY(), var3.getZ())) == Blocks.STONE) {
            var4++;
        }

        if (var1.getBlock(new BlockPos(var3.getX(), var3.getY(), var3.getZ() - 1)) == Blocks.STONE) {
            var4++;
        }

        if (var1.getBlock(new BlockPos(var3.getX(), var3.getY(), var3.getZ() + 1)) == Blocks.STONE) {
            var4++;
        }

        int var5 = 0;
        if (var1.isAir(new BlockPos(var3.getX() - 1, var3.getY(), var3.getZ()))) {
            var5++;
        }

        if (var1.isAir(new BlockPos(var3.getX() + 1, var3.getY(), var3.getZ()))) {
            var5++;
        }

        if (var1.isAir(new BlockPos(var3.getX(), var3.getY(), var3.getZ() - 1))) {
            var5++;
        }

        if (var1.isAir(new BlockPos(var3.getX(), var3.getY(), var3.getZ() + 1))) {
            var5++;
        }

        if (var4 == 3 && var5 == 1) {
            var1.setBlockWithMetadata(var3, this.liquid, 0, 2);
            var1.tickBlockNow(this.liquid, var3, var2);
        }

        return true;
    }
}


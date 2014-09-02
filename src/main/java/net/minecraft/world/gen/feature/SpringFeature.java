package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SpringFeature extends Feature {
    private Block block;

    public SpringFeature(Block var1) {
        this.block = var1;
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        if (var1.getBlockState(var3.up()).getBlock() != Blocks.STONE) {
            return false;
        }

        if (var1.getBlockState(var3.down()).getBlock() != Blocks.STONE) {
            return false;
        }

        if (var1.getBlockState(var3).getBlock().getMaterial() != Material.AIR && var1.getBlockState(var3).getBlock() != Blocks.STONE) {
            return false;
        }

        int var4 = 0;
        if (var1.getBlockState(var3.west()).getBlock() == Blocks.STONE) {
            var4++;
        }

        if (var1.getBlockState(var3.east()).getBlock() == Blocks.STONE) {
            var4++;
        }

        if (var1.getBlockState(var3.north()).getBlock() == Blocks.STONE) {
            var4++;
        }

        if (var1.getBlockState(var3.south()).getBlock() == Blocks.STONE) {
            var4++;
        }

        int var5 = 0;
        if (var1.isAir(var3.west())) {
            var5++;
        }

        if (var1.isAir(var3.east())) {
            var5++;
        }

        if (var1.isAir(var3.north())) {
            var5++;
        }

        if (var1.isAir(var3.south())) {
            var5++;
        }

        if (var4 == 3 && var5 == 1) {
            var1.setBlockState(var3, this.block.getDefaultState(), 2);
            var1.scheduleTick(this.block, var3, var2);
        }

        return true;
    }
}


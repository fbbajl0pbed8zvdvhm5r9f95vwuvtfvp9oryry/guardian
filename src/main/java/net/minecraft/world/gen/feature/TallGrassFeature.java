package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2220;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TallGrassFeature extends Feature {
    private final BlockState state;

    public TallGrassFeature(class_2220 var1) {
        this.state = Blocks.TALLGRASS.getDefaultState().with(TallPlantBlock.TYPE, var1);
    }

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        Block var4;
        while (((var4 = var1.getBlockState(var3).getBlock()).getMaterial() == Material.AIR || var4.getMaterial() == Material.FOLIAGE) && var3.getY() > 0) {
            var3 = var3.down();
        }

        for (int var5 = 0; var5 < 128; var5++) {
            BlockPos var6 = var3.add(var2.nextInt(8) - var2.nextInt(8), var2.nextInt(4) - var2.nextInt(4), var2.nextInt(8) - var2.nextInt(8));
            if (var1.isAir(var6) && Blocks.TALLGRASS.canPlantAt(var1, var6, this.state)) {
                var1.setBlockState(var6, this.state, 2);
            }
        }

        return true;
    }
}


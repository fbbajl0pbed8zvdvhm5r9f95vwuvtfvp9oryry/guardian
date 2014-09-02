package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.class_2560;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VineFeature extends Feature {
    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
        while (var3.getY() < 128) {
            if (var1.isAir(var3)) {
                for (Direction var7 : class_2560.HORIZONTAL.method_10549()) {
                    if (Blocks.VINE.canBePlacedAdjacent(var1, var3, var7)) {
                        BlockState var8 = Blocks.VINE
                            .getDefaultState()
                            .with(VineBlock.NORTH, var7 == Direction.NORTH)
                            .with(VineBlock.EAST, var7 == Direction.EAST)
                            .with(VineBlock.SOUTH, var7 == Direction.SOUTH)
                            .with(VineBlock.WEST, var7 == Direction.WEST);
                        var1.setBlockState(var3, var8, 2);
                        break;
                    }
                }
            } else {
                var3 = var3.add(var2.nextInt(4) - var2.nextInt(4), 0, var2.nextInt(4) - var2.nextInt(4));
            }

            var3 = var3.up();
        }

        return true;
    }
}


package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;

public class VineFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var3.getY() < 128) {
            if (var1.isAir(var3)) {
                for (Direction var7 : Direction__Plane.HORIZONTAL.get()) {
                    if (Blocks.VINE.canBePlaced(var1, var3, var7)) {
                        BlockState var8 = Blocks.VINE
                            .defaultState()
                            .set(VineBlock.NORTH, var7 == Direction.NORTH)
                            .set(VineBlock.EAST, var7 == Direction.EAST)
                            .set(VineBlock.SOUTH, var7 == Direction.SOUTH)
                            .set(VineBlock.WEST, var7 == Direction.WEST);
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


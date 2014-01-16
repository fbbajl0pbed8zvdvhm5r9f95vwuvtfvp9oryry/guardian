package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class VineFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        while (var3.getY() < 128) {
            if (var1.isAir(var3)) {
                for (int var4 = Direction.NORTH.getId(); var4 <= Direction.EAST.getId(); var4++) {
                    Direction var5 = Direction.byId(var4);
                    if (Blocks.VINE.canBePlaced(var1, var3, var5)) {
                        var1.setBlockWithMetadata(var3, Blocks.VINE, 1 << var5.getOpposite().getIdHorizontal(), 2);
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


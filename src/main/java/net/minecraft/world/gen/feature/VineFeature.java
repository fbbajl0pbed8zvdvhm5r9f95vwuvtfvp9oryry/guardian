package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class VineFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        int var4 = var3.getX();
        int var5 = var3.getZ();

        while (var3.getY() < 128) {
            if (var1.isAir(var3)) {
                for (int var6 = Direction.NORTH.getId(); var6 <= Direction.EAST.getId(); var6++) {
                    Direction var7 = Direction.byId(var6);
                    if (Blocks.VINE.canBePlaced(var1, var3, var7)) {
                        var1.setBlockWithMetadata(var3, Blocks.VINE, 1 << Facings.FROM_DIR[var7.getOpposite().getId()], 2);
                        break;
                    }
                }
            } else {
                var3 = new BlockPos(var4 + var2.nextInt(4) - var2.nextInt(4), var3.getY(), var5 + var2.nextInt(4) - var2.nextInt(4));
            }

            var3 = var3.up();
        }

        return true;
    }
}


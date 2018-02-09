package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;

public class PlainFlowerFeature extends FlowerFeature {
    @Override
    public BlockState pickFlower(Random random, BlockPos blockPos) {
        double d = Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / 200.0, blockPos.getZ() / 200.0);
        if (d < -0.8) {
            int i = random.nextInt(4);
            switch (i) {
                case 0:
                    return Blocks.ORANGE_TULIP.defaultState();
                case 1:
                    return Blocks.RED_TULIP.defaultState();
                case 2:
                    return Blocks.PINK_TULIP.defaultState();
                case 3:
                default:
                    return Blocks.WHITE_TULIP.defaultState();
            }
        } else if (random.nextInt(3) > 0) {
            int j = random.nextInt(3);
            if (j == 0) {
                return Blocks.POPPY.defaultState();
            } else {
                return j == 1 ? Blocks.AZURE_BLUET.defaultState() : Blocks.OXEYE_DAISY.defaultState();
            }
        } else {
            return Blocks.DANDELION.defaultState();
        }
    }
}


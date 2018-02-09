package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;

public class ForestFlowerFeature extends FlowerFeature {
    private static final Block[] FLOWERS = new Block[]{
        Blocks.DANDELION,
        Blocks.POPPY,
        Blocks.BLUE_ORCHID,
        Blocks.ALLIUM,
        Blocks.AZURE_BLUET,
        Blocks.RED_TULIP,
        Blocks.ORANGE_TULIP,
        Blocks.WHITE_TULIP,
        Blocks.PINK_TULIP,
        Blocks.OXEYE_DAISY
    };

    @Override
    public BlockState pickFlower(Random random, BlockPos blockPos) {
        double d = MathHelper.clamp((1.0 + Biome.FOLIAGE_NOISE.getValue(blockPos.getX() / 48.0, blockPos.getZ() / 48.0)) / 2.0, 0.0, 0.9999);
        Block block = FLOWERS[(int)(d * FLOWERS.length)];
        return block == Blocks.BLUE_ORCHID ? Blocks.POPPY.defaultState() : block.defaultState();
    }
}


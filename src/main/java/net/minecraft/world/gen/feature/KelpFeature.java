package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.KelpBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class KelpFeature extends Feature<FlowerConfiguration> {
    public KelpFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        int i = 0;
        int j = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR, blockPos.getX(), blockPos.getZ());
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), j, blockPos.getZ());
        if (worldAccess.getBlockState(blockPos2).getBlock() == Blocks.WATER) {
            BlockState blockState = Blocks.KELP.defaultState();
            BlockState blockState2 = Blocks.KELP_PLANT.defaultState();
            int k = 1 + random.nextInt(10);

            for (int l = 0; l <= k; l++) {
                if (worldAccess.getBlockState(blockPos2).getBlock() == Blocks.WATER
                    && worldAccess.getBlockState(blockPos2.up()).getBlock() == Blocks.WATER
                    && blockState2.canSurvive(worldAccess, blockPos2)) {
                    if (l == k) {
                        worldAccess.setBlockState(blockPos2, blockState.set(KelpBlock.AGE, random.nextInt(23)), 2);
                        i++;
                    } else {
                        worldAccess.setBlockState(blockPos2, blockState2, 2);
                    }
                } else if (l > 0) {
                    BlockPos blockPos3 = blockPos2.down();
                    if (blockState.canSurvive(worldAccess, blockPos3) && worldAccess.getBlockState(blockPos3.down()).getBlock() != Blocks.KELP) {
                        worldAccess.setBlockState(blockPos3, blockState.set(KelpBlock.AGE, random.nextInt(23)), 2);
                        i++;
                    }
                    break;
                }

                blockPos2 = blockPos2.up();
            }
        }

        return i > 0;
    }
}


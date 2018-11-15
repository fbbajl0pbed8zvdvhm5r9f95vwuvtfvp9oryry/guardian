package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.SeaPickleBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;

public class SeaPicleFeature extends Feature<SeaPicleConfiguration> {
    public SeaPicleFeature(Function<Dynamic<?>, ? extends SeaPicleConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<?> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        SeaPicleConfiguration seaPicleConfiguration
    ) {
        int i = 0;

        for (int j = 0; j < seaPicleConfiguration.count; j++) {
            int k = random.nextInt(8) - random.nextInt(8);
            int l = random.nextInt(8) - random.nextInt(8);
            int m = worldAccess.getHeight(HeightMap.Type.OCEAN_FLOOR, blockPos.getX() + k, blockPos.getZ() + l);
            BlockPos blockPos2 = new BlockPos(blockPos.getX() + k, m, blockPos.getZ() + l);
            BlockState blockState = Blocks.SEA_PICKLE.defaultState().set(SeaPickleBlock.PICKLES, random.nextInt(4) + 1);
            if (worldAccess.getBlockState(blockPos2).getBlock() == Blocks.WATER && blockState.canSurvive(worldAccess, blockPos2)) {
                worldAccess.setBlockState(blockPos2, blockState, 2);
                i++;
            }
        }

        return i > 0;
    }
}


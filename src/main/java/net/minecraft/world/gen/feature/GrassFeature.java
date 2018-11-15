package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class GrassFeature extends Feature<GrassConfiguration> {
    public GrassFeature(Function<Dynamic<?>, ? extends GrassConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        GrassConfiguration grassConfiguration
    ) {
        for (BlockState blockState = worldAccess.getBlockState(blockPos);
            (blockState.isAir() || blockState.is(BlockTags.LEAVES)) && blockPos.getY() > 0;
            blockState = worldAccess.getBlockState(blockPos)
        ) {
            blockPos = blockPos.down();
        }

        int i = 0;

        for (int j = 0; j < 128; j++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2) && grassConfiguration.state.canSurvive(worldAccess, blockPos2)) {
                worldAccess.setBlockState(blockPos2, grassConfiguration.state, 2);
                i++;
            }
        }

        return i > 0;
    }
}


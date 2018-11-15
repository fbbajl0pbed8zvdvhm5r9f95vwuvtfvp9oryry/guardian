package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class LilyPadFeature extends Feature<FlowerConfiguration> {
    public LilyPadFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        BlockPos blockPos2 = blockPos;

        while (blockPos2.getY() > 0) {
            BlockPos blockPos3 = blockPos2.down();
            if (!worldAccess.isAir(blockPos3)) {
                break;
            }

            blockPos2 = blockPos3;
        }

        for (int i = 0; i < 10; i++) {
            BlockPos blockPos4 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            BlockState blockState = Blocks.LILY_PAD.defaultState();
            if (worldAccess.isAir(blockPos4) && blockState.canSurvive(worldAccess, blockPos4)) {
                worldAccess.setBlockState(blockPos4, blockState, 2);
            }
        }

        return true;
    }
}


package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class BushFeature extends Feature<BushConfiguration> {
    public BushFeature(Function<Dynamic<?>, ? extends BushConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        BushConfiguration bushConfiguration
    ) {
        int i = 0;
        BlockState blockState = bushConfiguration.bush;

        for (int j = 0; j < 64; j++) {
            BlockPos blockPos2 = blockPos.add(
                random.nextInt(8) - random.nextInt(8), random.nextInt(4) - random.nextInt(4), random.nextInt(8) - random.nextInt(8)
            );
            if (worldAccess.isAir(blockPos2)
                && (!worldAccess.getDimension().hasCeiling() || blockPos2.getY() < 255)
                && blockState.canSurvive(worldAccess, blockPos2)) {
                worldAccess.setBlockState(blockPos2, blockState, 2);
                i++;
            }
        }

        return i > 0;
    }
}


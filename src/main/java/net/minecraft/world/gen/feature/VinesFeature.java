package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.gen.chunk.settings.ChunkGeneratorSettings;

public class VinesFeature extends Feature<FeatureConfiguration> {
    private static final Direction[] f_98095266 = Direction.Plane.HORIZONTAL.get();

    public boolean place(
        WorldAccess worldAccess,
        ChunkGenerator<? extends ChunkGeneratorSettings> chunkGenerator,
        Random random,
        BlockPos blockPos,
        FeatureConfiguration featureConfiguration
    ) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);

        for (int i = blockPos.getY(); i < 256; i++) {
            mutable.set(blockPos);
            mutable.move(random.nextInt(4) - random.nextInt(4), 0, random.nextInt(4) - random.nextInt(4));
            mutable.setY(i);
            if (worldAccess.isAir(mutable)) {
                for (Direction direction : Direction.Plane.HORIZONTAL.get()) {
                    BlockState blockState = Blocks.VINE.defaultState().set(VineBlock.getPropertyForDirection(direction), true);
                    if (blockState.canSurvive(worldAccess, blockPos)) {
                        worldAccess.setBlockState(blockPos, blockState, 2);
                        break;
                    }
                }
            }
        }

        return true;
    }
}


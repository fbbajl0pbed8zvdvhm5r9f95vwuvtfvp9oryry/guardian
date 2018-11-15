package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import java.util.Random;
import java.util.function.Function;
import net.minecraft.block.Blocks;
import net.minecraft.block.VineBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.gen.chunk.settings.BaseChunkGeneratorSettings;

public class VinesFeature extends Feature<FlowerConfiguration> {
    public VinesFeature(Function<Dynamic<?>, ? extends FlowerConfiguration> function) {
        super(function);
    }

    public boolean place(
        WorldAccess worldAccess,
        AbstractChunkGenerator<? extends BaseChunkGeneratorSettings> abstractChunkGenerator,
        Random random,
        BlockPos blockPos,
        FlowerConfiguration flowerConfiguration
    ) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos);

        for (int i = blockPos.getY(); i < 256; i++) {
            mutable.set(blockPos);
            mutable.move(random.nextInt(4) - random.nextInt(4), 0, random.nextInt(4) - random.nextInt(4));
            mutable.setY(i);
            if (worldAccess.isAir(mutable)) {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    BlockState blockState = Blocks.VINE.defaultState().set(VineBlock.getPropertyForDirection(direction), true);
                    if (blockState.canSurvive(worldAccess, mutable)) {
                        worldAccess.setBlockState(mutable, blockState, 2);
                        break;
                    }
                }
            }
        }

        return true;
    }
}


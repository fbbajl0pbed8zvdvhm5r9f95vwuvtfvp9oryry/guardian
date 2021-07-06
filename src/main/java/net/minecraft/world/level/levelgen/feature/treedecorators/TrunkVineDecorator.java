package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

public class TrunkVineDecorator extends TreeDecorator {
    public static final Codec<TrunkVineDecorator> CODEC = Codec.unit(() -> TrunkVineDecorator.INSTANCE);
    public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    @Override
    public void place(
        LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, Random random, List<BlockPos> logPositions, List<BlockPos> leafPositions
    ) {
        logPositions.forEach(pos -> {
            if (random.nextInt(3) > 0) {
                BlockPos blockPos = pos.west();
                if (Feature.isAir(level, blockPos)) {
                    placeVine(blockSetter, blockPos, VineBlock.EAST);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos2 = pos.east();
                if (Feature.isAir(level, blockPos2)) {
                    placeVine(blockSetter, blockPos2, VineBlock.WEST);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos3 = pos.north();
                if (Feature.isAir(level, blockPos3)) {
                    placeVine(blockSetter, blockPos3, VineBlock.SOUTH);
                }
            }

            if (random.nextInt(3) > 0) {
                BlockPos blockPos4 = pos.south();
                if (Feature.isAir(level, blockPos4)) {
                    placeVine(blockSetter, blockPos4, VineBlock.NORTH);
                }
            }
        });
    }
}


package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.Feature;

public class LeaveVineDecorator extends TreeDecorator {
    public static final Codec<LeaveVineDecorator> CODEC = Codec.unit(() -> LeaveVineDecorator.INSTANCE);
    public static final LeaveVineDecorator INSTANCE = new LeaveVineDecorator();

    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.LEAVE_VINE;
    }

    @Override
    public void place(
        LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, Random random, List<BlockPos> logPositions, List<BlockPos> leafPositions
    ) {
        leafPositions.forEach(pos -> {
            if (random.nextInt(4) == 0) {
                BlockPos blockPos = pos.west();
                if (Feature.isAir(level, blockPos)) {
                    addHangingVine(level, blockPos, VineBlock.EAST, blockSetter);
                }
            }

            if (random.nextInt(4) == 0) {
                BlockPos blockPos2 = pos.east();
                if (Feature.isAir(level, blockPos2)) {
                    addHangingVine(level, blockPos2, VineBlock.WEST, blockSetter);
                }
            }

            if (random.nextInt(4) == 0) {
                BlockPos blockPos3 = pos.north();
                if (Feature.isAir(level, blockPos3)) {
                    addHangingVine(level, blockPos3, VineBlock.SOUTH, blockSetter);
                }
            }

            if (random.nextInt(4) == 0) {
                BlockPos blockPos4 = pos.south();
                if (Feature.isAir(level, blockPos4)) {
                    addHangingVine(level, blockPos4, VineBlock.NORTH, blockSetter);
                }
            }
        });
    }

    private static void addHangingVine(LevelSimulatedReader level, BlockPos pos, BooleanProperty sideProperty, BiConsumer<BlockPos, BlockState> blockSetter) {
        placeVine(blockSetter, pos, sideProperty);
        int i = 4;

        for (BlockPos var5 = pos.below(); Feature.isAir(level, var5) && i > 0; i--) {
            placeVine(blockSetter, var5, sideProperty);
            var5 = var5.below();
        }
    }
}


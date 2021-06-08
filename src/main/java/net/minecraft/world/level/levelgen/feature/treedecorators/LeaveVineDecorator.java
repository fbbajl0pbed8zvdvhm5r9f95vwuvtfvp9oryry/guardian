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
    public void place(LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> biConsumer, Random random, List<BlockPos> list, List<BlockPos> list2) {
        list2.forEach(blockPos -> {
            if (random.nextInt(4) == 0) {
                BlockPos blockPos2 = blockPos.west();
                if (Feature.isAir(level, blockPos2)) {
                    addHangingVine(level, blockPos2, VineBlock.EAST, biConsumer);
                }
            }

            if (random.nextInt(4) == 0) {
                BlockPos blockPos3 = blockPos.east();
                if (Feature.isAir(level, blockPos3)) {
                    addHangingVine(level, blockPos3, VineBlock.WEST, biConsumer);
                }
            }

            if (random.nextInt(4) == 0) {
                BlockPos blockPos4 = blockPos.north();
                if (Feature.isAir(level, blockPos4)) {
                    addHangingVine(level, blockPos4, VineBlock.SOUTH, biConsumer);
                }
            }

            if (random.nextInt(4) == 0) {
                BlockPos blockPos5 = blockPos.south();
                if (Feature.isAir(level, blockPos5)) {
                    addHangingVine(level, blockPos5, VineBlock.NORTH, biConsumer);
                }
            }
        });
    }

    private static void addHangingVine(LevelSimulatedReader level, BlockPos pos, BooleanProperty booleanProperty, BiConsumer<BlockPos, BlockState> biConsumer) {
        placeVine(biConsumer, pos, booleanProperty);
        int i = 4;

        for (BlockPos var5 = pos.below(); Feature.isAir(level, var5) && i > 0; i--) {
            placeVine(biConsumer, var5, booleanProperty);
            var5 = var5.below();
        }
    }
}


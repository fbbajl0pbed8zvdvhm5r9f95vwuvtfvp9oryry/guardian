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
    public static final Codec<LeaveVineDecorator> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });
    public static final LeaveVineDecorator INSTANCE = new LeaveVineDecorator();

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.LEAVE_VINE;
    }

    public void place(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, Random random, List<BlockPos> list, List<BlockPos> list2) {
        list2.forEach((blockPos) -> {
            BlockPos blockPos5;
            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.west();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.EAST, biConsumer);
                }
            }

            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.east();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.WEST, biConsumer);
                }
            }

            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.north();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.SOUTH, biConsumer);
                }
            }

            if (random.nextInt(4) == 0) {
                blockPos5 = blockPos.south();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.NORTH, biConsumer);
                }
            }

        });
    }

    private static void addHangingVine(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos, BooleanProperty booleanProperty, BiConsumer<BlockPos, BlockState> biConsumer) {
        placeVine(biConsumer, blockPos, booleanProperty);
        int i = 4;

        for(blockPos = blockPos.below(); Feature.isAir(levelSimulatedReader, blockPos) && i > 0; --i) {
            placeVine(biConsumer, blockPos, booleanProperty);
            blockPos = blockPos.below();
        }

    }
}


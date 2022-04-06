package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.feature.Feature;

public class LeaveVineDecorator extends TreeDecorator {
    public static final Codec<LeaveVineDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability").xmap(LeaveVineDecorator::new, (leaveVineDecorator) -> {
        return leaveVineDecorator.probability;
    }).codec();
    private final float probability;

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.LEAVE_VINE;
    }

    public LeaveVineDecorator(float f) {
        this.probability = f;
    }

    public void place(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource randomSource, List<BlockPos> list, List<BlockPos> list2, List<BlockPos> list3) {
        list2.forEach((blockPos) -> {
            BlockPos blockPos5;
            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.west();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.EAST, biConsumer);
                }
            }

            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.east();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.WEST, biConsumer);
                }
            }

            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.north();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    addHangingVine(levelSimulatedReader, blockPos5, VineBlock.SOUTH, biConsumer);
                }
            }

            if (randomSource.nextFloat() < this.probability) {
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


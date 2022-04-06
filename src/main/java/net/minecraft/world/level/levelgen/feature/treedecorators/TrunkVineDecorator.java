package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

public class TrunkVineDecorator extends TreeDecorator {
    public static final Codec<TrunkVineDecorator> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });
    public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    public void place(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource randomSource, List<BlockPos> list, List<BlockPos> list2, List<BlockPos> list3) {
        list.forEach((blockPos) -> {
            BlockPos blockPos5;
            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.west();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    placeVine(biConsumer, blockPos5, VineBlock.EAST);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.east();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    placeVine(biConsumer, blockPos5, VineBlock.WEST);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.north();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    placeVine(biConsumer, blockPos5, VineBlock.SOUTH);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.south();
                if (Feature.isAir(levelSimulatedReader, blockPos5)) {
                    placeVine(biConsumer, blockPos5, VineBlock.NORTH);
                }
            }

        });
    }
}


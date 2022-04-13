package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.VineBlock;

public class TrunkVineDecorator extends TreeDecorator {
    public static final Codec<TrunkVineDecorator> CODEC = Codec.unit(() -> {
        return INSTANCE;
    });
    public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    public void place(TreeDecorator.Context context) {
        RandomSource randomSource = context.random();
        context.logs().forEach((blockPos) -> {
            BlockPos blockPos5;
            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.west();
                if (context.isAir(blockPos5)) {
                    context.placeVine(blockPos5, VineBlock.EAST);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.east();
                if (context.isAir(blockPos5)) {
                    context.placeVine(blockPos5, VineBlock.WEST);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.north();
                if (context.isAir(blockPos5)) {
                    context.placeVine(blockPos5, VineBlock.SOUTH);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                blockPos5 = blockPos.south();
                if (context.isAir(blockPos5)) {
                    context.placeVine(blockPos5, VineBlock.NORTH);
                }
            }

        });
    }
}


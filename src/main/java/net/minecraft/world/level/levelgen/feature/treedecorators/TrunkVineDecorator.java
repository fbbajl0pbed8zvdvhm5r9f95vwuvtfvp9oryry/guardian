package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.VineBlock;

public class TrunkVineDecorator extends TreeDecorator {
    public static final MapCodec<TrunkVineDecorator> CODEC = MapCodec.unit(() -> TrunkVineDecorator.INSTANCE);
    public static final TrunkVineDecorator INSTANCE = new TrunkVineDecorator();

    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.TRUNK_VINE;
    }

    @Override
    public void place(TreeDecorator.Context context) {
        RandomSource randomSource = context.random();
        context.logs().forEach(blockPos -> {
            if (randomSource.nextInt(3) > 0) {
                BlockPos blockPos2 = blockPos.west();
                if (context.isAir(blockPos2)) {
                    context.placeVine(blockPos2, VineBlock.EAST);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                BlockPos blockPos3 = blockPos.east();
                if (context.isAir(blockPos3)) {
                    context.placeVine(blockPos3, VineBlock.WEST);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                BlockPos blockPos4 = blockPos.north();
                if (context.isAir(blockPos4)) {
                    context.placeVine(blockPos4, VineBlock.SOUTH);
                }
            }

            if (randomSource.nextInt(3) > 0) {
                BlockPos blockPos5 = blockPos.south();
                if (context.isAir(blockPos5)) {
                    context.placeVine(blockPos5, VineBlock.NORTH);
                }
            }
        });
    }
}


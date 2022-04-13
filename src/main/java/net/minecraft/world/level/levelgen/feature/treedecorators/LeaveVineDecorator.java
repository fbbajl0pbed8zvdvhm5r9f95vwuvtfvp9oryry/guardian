package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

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

    public void place(TreeDecorator.Context context) {
        RandomSource randomSource = context.random();
        context.leaves().forEach((blockPos) -> {
            BlockPos blockPos5;
            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.west();
                if (context.isAir(blockPos5)) {
                    addHangingVine(blockPos5, VineBlock.EAST, context);
                }
            }

            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.east();
                if (context.isAir(blockPos5)) {
                    addHangingVine(blockPos5, VineBlock.WEST, context);
                }
            }

            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.north();
                if (context.isAir(blockPos5)) {
                    addHangingVine(blockPos5, VineBlock.SOUTH, context);
                }
            }

            if (randomSource.nextFloat() < this.probability) {
                blockPos5 = blockPos.south();
                if (context.isAir(blockPos5)) {
                    addHangingVine(blockPos5, VineBlock.NORTH, context);
                }
            }

        });
    }

    private static void addHangingVine(BlockPos blockPos, BooleanProperty booleanProperty, TreeDecorator.Context context) {
        context.placeVine(blockPos, booleanProperty);
        int i = 4;

        for(blockPos = blockPos.below(); context.isAir(blockPos) && i > 0; --i) {
            context.placeVine(blockPos, booleanProperty);
            blockPos = blockPos.below();
        }

    }
}


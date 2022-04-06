package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

public class CocoaDecorator extends TreeDecorator {
    public static final Codec<CocoaDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability").xmap(CocoaDecorator::new, (cocoaDecorator) -> {
        return cocoaDecorator.probability;
    }).codec();
    private final float probability;

    public CocoaDecorator(float f) {
        this.probability = f;
    }

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.COCOA;
    }

    public void place(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource randomSource, List<BlockPos> list, List<BlockPos> list2, List<BlockPos> list3) {
        if (!(randomSource.nextFloat() >= this.probability)) {
            int i = ((BlockPos)list.get(0)).getY();
            list.stream().filter((blockPos) -> {
                return blockPos.getY() - i <= 2;
            }).forEach((blockPos) -> {
                Iterator var4 = Direction.Plane.HORIZONTAL.iterator();

                while(var4.hasNext()) {
                    Direction direction = (Direction)var4.next();
                    if (randomSource.nextFloat() <= 0.25F) {
                        Direction direction2 = direction.getOpposite();
                        BlockPos blockPos2 = blockPos.offset(direction2.getStepX(), 0, direction2.getStepZ());
                        if (Feature.isAir(levelSimulatedReader, blockPos2)) {
                            biConsumer.accept(blockPos2, (BlockState)((BlockState)Blocks.COCOA.defaultBlockState().setValue(CocoaBlock.AGE, randomSource.nextInt(3))).setValue(CocoaBlock.FACING, direction));
                        }
                    }
                }

            });
        }
    }
}


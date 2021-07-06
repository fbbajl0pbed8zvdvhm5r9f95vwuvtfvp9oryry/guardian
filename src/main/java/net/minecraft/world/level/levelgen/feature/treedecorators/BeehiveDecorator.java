package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;

public class BeehiveDecorator extends TreeDecorator {
    public static final Codec<BeehiveDecorator> CODEC = Codec.floatRange(0.0F, 1.0F)
        .fieldOf("probability")
        .xmap(BeehiveDecorator::new, beehiveDecorator -> beehiveDecorator.probability)
        .codec();
    /**
     * Probability to generate a beehive
     */
    private final float probability;

    public BeehiveDecorator(float probability) {
        this.probability = probability;
    }

    @Override
    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.BEEHIVE;
    }

    @Override
    public void place(
        LevelSimulatedReader level, BiConsumer<BlockPos, BlockState> blockSetter, Random random, List<BlockPos> logPositions, List<BlockPos> leafPositions
    ) {
        if (!(random.nextFloat() >= this.probability)) {
            Direction direction = BeehiveBlock.getRandomOffset(random);
            int i = !leafPositions.isEmpty()
                ? Math.max(leafPositions.get(0).getY() - 1, logPositions.get(0).getY())
                : Math.min(logPositions.get(0).getY() + 1 + random.nextInt(3), logPositions.get(logPositions.size() - 1).getY());
            List<BlockPos> list = logPositions.stream().filter(pos -> pos.getY() == i).collect(Collectors.toList());
            if (!list.isEmpty()) {
                BlockPos blockPos = list.get(random.nextInt(list.size()));
                BlockPos blockPos2 = blockPos.relative(direction);
                if (Feature.isAir(level, blockPos2) && Feature.isAir(level, blockPos2.relative(Direction.SOUTH))) {
                    blockSetter.accept(blockPos2, Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, Direction.SOUTH));
                    level.getBlockEntity(blockPos2, BlockEntityType.BEEHIVE).ifPresent(beehive -> {
                        int ix = 2 + random.nextInt(2);

                        for (int j = 0; j < ix; j++) {
                            CompoundTag compoundTag = new CompoundTag();
                            compoundTag.putString("id", Registry.ENTITY_TYPE.getKey(EntityType.BEE).toString());
                            beehive.storeBee(compoundTag, random.nextInt(599), false);
                        }
                    });
                }
            }
        }
    }
}


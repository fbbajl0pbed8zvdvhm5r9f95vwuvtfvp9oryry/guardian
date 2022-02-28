package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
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
    private static final Direction WORLDGEN_FACING = Direction.SOUTH;
    private static final Direction[] SPAWN_DIRECTIONS = Direction.Plane.HORIZONTAL
        .stream()
        .filter(direction -> direction != WORLDGEN_FACING.getOpposite())
        .toArray(Direction[]::new);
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
            int i = !leafPositions.isEmpty()
                ? Math.max(leafPositions.get(0).getY() - 1, logPositions.get(0).getY() + 1)
                : Math.min(logPositions.get(0).getY() + 1 + random.nextInt(3), logPositions.get(logPositions.size() - 1).getY());
            List<BlockPos> list = logPositions.stream()
                .filter(blockPos -> blockPos.getY() == i)
                .flatMap(blockPos -> Stream.of(SPAWN_DIRECTIONS).map(blockPos::relative))
                .collect(Collectors.toList());
            if (!list.isEmpty()) {
                Collections.shuffle(list);
                Optional<BlockPos> optional = list.stream()
                    .filter(blockPos -> Feature.isAir(level, blockPos) && Feature.isAir(level, blockPos.relative(WORLDGEN_FACING)))
                    .findFirst();
                if (!optional.isEmpty()) {
                    blockSetter.accept(optional.get(), Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, WORLDGEN_FACING));
                    level.getBlockEntity(optional.get(), BlockEntityType.BEEHIVE).ifPresent(beehiveBlockEntity -> {
                        int ix = 2 + random.nextInt(2);

                        for (int j = 0; j < ix; j++) {
                            CompoundTag compoundTag = new CompoundTag();
                            compoundTag.putString("id", Registry.ENTITY_TYPE.getKey(EntityType.BEE).toString());
                            beehiveBlockEntity.storeBee(compoundTag, random.nextInt(599), false);
                        }
                    });
                }
            }
        }
    }
}


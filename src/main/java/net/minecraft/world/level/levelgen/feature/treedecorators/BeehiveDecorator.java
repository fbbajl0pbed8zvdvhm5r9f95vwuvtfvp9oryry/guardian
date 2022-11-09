package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.serialization.Codec;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class BeehiveDecorator extends TreeDecorator {
    public static final Codec<BeehiveDecorator> CODEC = Codec.floatRange(0.0F, 1.0F).fieldOf("probability").xmap(BeehiveDecorator::new, (beehiveDecorator) -> {
        return beehiveDecorator.probability;
    }).codec();
    private static final Direction WORLDGEN_FACING;
    private static final Direction[] SPAWN_DIRECTIONS;
    private final float probability;

    public BeehiveDecorator(float f) {
        this.probability = f;
    }

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.BEEHIVE;
    }

    public void place(TreeDecorator.Context context) {
        RandomSource randomSource = context.random();
        if (!(randomSource.nextFloat() >= this.probability)) {
            List<BlockPos> list = context.leaves();
            List<BlockPos> list2 = context.logs();
            int i = !list.isEmpty() ? Math.max(((BlockPos)list.get(0)).getY() - 1, ((BlockPos)list2.get(0)).getY() + 1) : Math.min(((BlockPos)list2.get(0)).getY() + 1 + randomSource.nextInt(3), ((BlockPos)list2.get(list2.size() - 1)).getY());
            List<BlockPos> list3 = (List)list2.stream().filter((blockPos) -> {
                return blockPos.getY() == i;
            }).flatMap((blockPos) -> {
                Stream var10000 = Stream.of(SPAWN_DIRECTIONS);
                Objects.requireNonNull(blockPos);
                return var10000.map(blockPos::relative);
            }).collect(Collectors.toList());
            if (!list3.isEmpty()) {
                Collections.shuffle(list3);
                Optional<BlockPos> optional = list3.stream().filter((blockPos) -> {
                    return context.isAir(blockPos) && context.isAir(blockPos.relative(WORLDGEN_FACING));
                }).findFirst();
                if (!optional.isEmpty()) {
                    context.setBlock((BlockPos)optional.get(), (BlockState)Blocks.BEE_NEST.defaultBlockState().setValue(BeehiveBlock.FACING, WORLDGEN_FACING));
                    context.level().getBlockEntity((BlockPos)optional.get(), BlockEntityType.BEEHIVE).ifPresent((beehiveBlockEntity) -> {
                        int i = 2 + randomSource.nextInt(2);

                        for(int j = 0; j < i; ++j) {
                            CompoundTag compoundTag = new CompoundTag();
                            compoundTag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(EntityType.BEE).toString());
                            beehiveBlockEntity.storeBee(compoundTag, randomSource.nextInt(599), false);
                        }

                    });
                }
            }
        }
    }

    static {
        WORLDGEN_FACING = Direction.SOUTH;
        SPAWN_DIRECTIONS = (Direction[])Direction.Plane.HORIZONTAL.stream().filter((direction) -> {
            return direction != WORLDGEN_FACING.getOpposite();
        }).toArray((i) -> {
            return new Direction[i];
        });
    }
}


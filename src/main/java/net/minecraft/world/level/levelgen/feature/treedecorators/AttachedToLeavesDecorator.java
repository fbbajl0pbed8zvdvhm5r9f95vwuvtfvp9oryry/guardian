package net.minecraft.world.level.levelgen.feature.treedecorators;

import com.mojang.datafixers.util.Function6;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelSimulatedReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;

public class AttachedToLeavesDecorator extends TreeDecorator {
    public static final Codec<AttachedToLeavesDecorator> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter((attachedToLeavesDecorator) -> {
            return attachedToLeavesDecorator.probability;
        }), Codec.intRange(0, 16).fieldOf("exclusion_radius_xz").forGetter((attachedToLeavesDecorator) -> {
            return attachedToLeavesDecorator.exclusionRadiusXZ;
        }), Codec.intRange(0, 16).fieldOf("exclusion_radius_y").forGetter((attachedToLeavesDecorator) -> {
            return attachedToLeavesDecorator.exclusionRadiusY;
        }), BlockStateProvider.CODEC.fieldOf("block_provider").forGetter((attachedToLeavesDecorator) -> {
            return attachedToLeavesDecorator.blockProvider;
        }), Codec.intRange(1, 16).fieldOf("required_empty_blocks").forGetter((attachedToLeavesDecorator) -> {
            return attachedToLeavesDecorator.requiredEmptyBlocks;
        }), ExtraCodecs.nonEmptyList(Direction.CODEC.listOf()).fieldOf("directions").forGetter((attachedToLeavesDecorator) -> {
            return attachedToLeavesDecorator.directions;
        })).apply(instance, (Function6)(AttachedToLeavesDecorator::new));
    });
    protected final float probability;
    protected final int exclusionRadiusXZ;
    protected final int exclusionRadiusY;
    protected final BlockStateProvider blockProvider;
    protected final int requiredEmptyBlocks;
    protected final List<Direction> directions;

    public AttachedToLeavesDecorator(float f, int i, int j, BlockStateProvider blockStateProvider, int k, List<Direction> list) {
        this.probability = f;
        this.exclusionRadiusXZ = i;
        this.exclusionRadiusY = j;
        this.blockProvider = blockStateProvider;
        this.requiredEmptyBlocks = k;
        this.directions = list;
    }

    public void place(LevelSimulatedReader levelSimulatedReader, BiConsumer<BlockPos, BlockState> biConsumer, RandomSource randomSource, List<BlockPos> list, List<BlockPos> list2, List<BlockPos> list3) {
        Set<BlockPos> set = new HashSet();
        List<BlockPos> list4 = new ArrayList(list2);
        Util.shuffle(list4, randomSource);
        Iterator var9 = list4.iterator();

        while(true) {
            BlockPos blockPos;
            Direction direction;
            BlockPos blockPos2;
            do {
                do {
                    do {
                        if (!var9.hasNext()) {
                            return;
                        }

                        blockPos = (BlockPos)var9.next();
                        direction = (Direction)Util.getRandom(this.directions, randomSource);
                        blockPos2 = blockPos.relative(direction);
                    } while(set.contains(blockPos2));
                } while(!(randomSource.nextFloat() < this.probability));
            } while(!this.hasRequiredEmptyBlocks(levelSimulatedReader, blockPos, direction));

            BlockPos blockPos3 = blockPos2.offset(-this.exclusionRadiusXZ, -this.exclusionRadiusY, -this.exclusionRadiusXZ);
            BlockPos blockPos4 = blockPos2.offset(this.exclusionRadiusXZ, this.exclusionRadiusY, this.exclusionRadiusXZ);
            Iterator var15 = BlockPos.betweenClosed(blockPos3, blockPos4).iterator();

            while(var15.hasNext()) {
                BlockPos blockPos5 = (BlockPos)var15.next();
                set.add(blockPos5.immutable());
            }

            biConsumer.accept(blockPos2, this.blockProvider.getState(randomSource, blockPos2));
        }
    }

    private boolean hasRequiredEmptyBlocks(LevelSimulatedReader levelSimulatedReader, BlockPos blockPos, Direction direction) {
        for(int i = 1; i <= this.requiredEmptyBlocks; ++i) {
            BlockPos blockPos2 = blockPos.relative(direction, i);
            if (!Feature.isAir(levelSimulatedReader, blockPos2)) {
                return false;
            }
        }

        return true;
    }

    protected TreeDecoratorType<?> type() {
        return TreeDecoratorType.ATTACHED_TO_LEAVES;
    }
}


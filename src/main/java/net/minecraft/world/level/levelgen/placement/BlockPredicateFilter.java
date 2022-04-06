package net.minecraft.world.level.levelgen.placement;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;

public class BlockPredicateFilter extends PlacementFilter {
    public static final Codec<BlockPredicateFilter> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockPredicate.CODEC.fieldOf("predicate").forGetter((blockPredicateFilter) -> {
            return blockPredicateFilter.predicate;
        })).apply(instance, (Function)(BlockPredicateFilter::new));
    });
    private final BlockPredicate predicate;

    private BlockPredicateFilter(BlockPredicate blockPredicate) {
        this.predicate = blockPredicate;
    }

    public static BlockPredicateFilter forPredicate(BlockPredicate blockPredicate) {
        return new BlockPredicateFilter(blockPredicate);
    }

    protected boolean shouldPlace(PlacementContext placementContext, RandomSource randomSource, BlockPos blockPos) {
        return this.predicate.test(placementContext.getLevel(), blockPos);
    }

    public PlacementModifierType<?> type() {
        return PlacementModifierType.BLOCK_PREDICATE_FILTER;
    }
}


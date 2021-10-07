package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

class ReplaceablePredicate extends StateTestingPredicate {
    public static final Codec<ReplaceablePredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return stateTestingCodec(instance).apply(instance, (Function)(ReplaceablePredicate::new));
    });

    public ReplaceablePredicate(BlockPos blockPos) {
        super(blockPos);
    }

    protected boolean test(BlockState blockState) {
        return blockState.getMaterial().isReplaceable();
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.REPLACEABLE;
    }
}


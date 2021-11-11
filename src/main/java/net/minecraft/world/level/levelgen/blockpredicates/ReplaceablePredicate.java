package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.Function;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.block.state.BlockState;

class ReplaceablePredicate extends StateTestingPredicate {
    public static final Codec<ReplaceablePredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return stateTestingCodec(instance).apply(instance, (Function)(ReplaceablePredicate::new));
    });

    public ReplaceablePredicate(Vec3i vec3i) {
        super(vec3i);
    }

    protected boolean test(BlockState blockState) {
        return blockState.getMaterial().isReplaceable();
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.REPLACEABLE;
    }
}


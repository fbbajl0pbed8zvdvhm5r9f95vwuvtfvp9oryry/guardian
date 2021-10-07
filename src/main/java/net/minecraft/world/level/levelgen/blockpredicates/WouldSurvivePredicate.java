package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

public class WouldSurvivePredicate implements BlockPredicate {
    public static final Codec<WouldSurvivePredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(BlockPos.CODEC.optionalFieldOf("offset", BlockPos.ZERO).forGetter((wouldSurvivePredicate) -> {
            return wouldSurvivePredicate.offset;
        }), BlockState.CODEC.fieldOf("state").forGetter((wouldSurvivePredicate) -> {
            return wouldSurvivePredicate.state;
        })).apply(instance, (BiFunction)(WouldSurvivePredicate::new));
    });
    private final BlockPos offset;
    private final BlockState state;

    protected WouldSurvivePredicate(BlockPos blockPos, BlockState blockState) {
        this.offset = blockPos;
        this.state = blockState;
    }

    public boolean test(WorldGenLevel worldGenLevel, BlockPos blockPos) {
        return this.state.canSurvive(worldGenLevel, blockPos.offset(this.offset));
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.WOULD_SURVIVE;
    }
}


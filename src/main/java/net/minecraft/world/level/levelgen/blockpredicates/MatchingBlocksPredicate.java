package net.minecraft.world.level.levelgen.blockpredicates;

import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

class MatchingBlocksPredicate extends StateTestingPredicate {
    private final List<Block> blocks;
    public static final Codec<MatchingBlocksPredicate> CODEC = RecordCodecBuilder.create((instance) -> {
        return stateTestingCodec(instance).and((App)Registry.BLOCK.listOf().fieldOf("blocks").forGetter((matchingBlocksPredicate) -> {
            return matchingBlocksPredicate.blocks;
        })).apply(instance, (BiFunction)(MatchingBlocksPredicate::new));
    });

    public MatchingBlocksPredicate(BlockPos blockPos, List<Block> list) {
        super(blockPos);
        this.blocks = list;
    }

    protected boolean test(BlockState blockState) {
        return this.blocks.contains(blockState.getBlock());
    }

    public BlockPredicateType<?> type() {
        return BlockPredicateType.MATCHING_BLOCKS;
    }
}


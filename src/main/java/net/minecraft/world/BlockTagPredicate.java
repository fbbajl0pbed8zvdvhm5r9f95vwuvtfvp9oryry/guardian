package net.minecraft.world;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.tag.Tag;
import net.minecraft.util.math.BlockPos;

public class BlockTagPredicate implements Predicate<BlockState> {
    private final Tag<Block> tag;

    public BlockTagPredicate(Tag<Block> tag) {
        this.tag = tag;
    }

    public static BlockTagPredicate of(Tag<Block> tag) {
        return new BlockTagPredicate(tag);
    }

    public boolean test(@Nullable BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return blockState != null && blockState.is(this.tag);
    }
}


package net.minecraft.world.level.block.state.predicate;

import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BlockPredicate implements Predicate<BlockState> {
    private final Block block;

    public BlockPredicate(Block block) {
        this.block = block;
    }

    public static BlockPredicate forBlock(Block blockType) {
        return new BlockPredicate(blockType);
    }

    public boolean test(@Nullable BlockState blockState) {
        return blockState != null && blockState.is(this.block);
    }
}


package net.minecraft.block.state.predicate;

import com.google.common.base.Predicate;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;

public class BlockPredicate implements Predicate {
    private final Block block;

    private BlockPredicate(Block var1) {
        this.block = var1;
    }

    public static BlockPredicate of(Block var0) {
        return new BlockPredicate(var0);
    }

    public boolean apply(BlockState var1) {
        return var1 != null && var1.getBlock() == this.block;
    }
}


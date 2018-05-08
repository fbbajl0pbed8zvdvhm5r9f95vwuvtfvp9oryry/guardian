package net.minecraft.block.state;

import com.google.common.collect.ImmutableMap;
import net.minecraft.block.Block;
import net.minecraft.state.AbstractState;
import net.minecraft.state.property.Property;

public class BlockStateImpl extends AbstractState<Block, BlockState> implements BlockState {
    public BlockStateImpl(Block block, ImmutableMap<Property<?>, Comparable<?>> immutableMap) {
        super(block, immutableMap);
    }

    @Override
    public Block getBlock() {
        return this.owner;
    }
}


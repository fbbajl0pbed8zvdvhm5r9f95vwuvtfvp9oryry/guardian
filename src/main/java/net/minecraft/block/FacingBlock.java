package net.minecraft.block;

import net.minecraft.state.property.DirectionProperty;

public abstract class FacingBlock extends Block {
    public static final DirectionProperty FACING = net.minecraft.state.property.Properties.FACING;

    protected FacingBlock(Block.Properties properties) {
        super(properties);
    }
}


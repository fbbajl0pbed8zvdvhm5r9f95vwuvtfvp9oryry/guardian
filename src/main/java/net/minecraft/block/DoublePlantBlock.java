package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.state.property.EnumProperty;

public class DoublePlantBlock extends BushBlock {
    public static final EnumProperty<Half> HALF = BushBlock.HALF;

    public DoublePlantBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        boolean bl = super.canBeReplaced(blockState, blockPlaceContext);
        return bl && blockPlaceContext.getItem().getItem() == this.asItem() ? false : bl;
    }
}


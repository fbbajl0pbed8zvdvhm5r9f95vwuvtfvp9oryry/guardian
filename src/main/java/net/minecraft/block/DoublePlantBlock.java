package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.Half;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class DoublePlantBlock extends BushBlock {
    public static final EnumProperty<Half> HALF = BushBlock.HALF;
    private final Block base;

    public DoublePlantBlock(Block block, Block.Properties properties) {
        super(properties);
        this.base = block;
    }

    @Override
    public boolean canBeReplaced(BlockState blockState, BlockPlaceContext blockPlaceContext) {
        boolean bl = super.canBeReplaced(blockState, blockPlaceContext);
        return bl && blockPlaceContext.getItem().getItem() == this.asItem() ? false : bl;
    }

    @Override
    protected void dropItems(BlockState blockState, World world, BlockPos blockPos, ItemStack itemStack) {
        if (itemStack.getItem() == Items.SHEARS) {
            dropItem(world, blockPos, new ItemStack(this.base, 2));
        } else {
            super.dropItems(blockState, world, blockPos, itemStack);
        }
    }

    @Override
    public ItemLike getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return blockState.get(HALF) == Half.LOWER && this == Blocks.TALL_GRASS && world.random.nextInt(8) == 0 ? Items.WHEAT_SEEDS : Items.AIR;
    }
}


package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class PodzolBlock extends Block {
    public static final BooleanProperty SNOWY = BooleanProperty.of("snowy");

    protected PodzolBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(this.stateDefinition.any().set(SNOWY, false));
    }

    @Override
    public BlockState updateShape(BlockState blockState, Direction direction, BlockState blockState2, World world, BlockPos blockPos, BlockPos blockPos2) {
        if (direction != Direction.UP) {
            return blockState;
        }

        Block block = blockState2.getBlock();
        return blockState.set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        Block block = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos().up()).getBlock();
        return this.defaultState().set(SNOWY, block == Blocks.SNOW || block == Blocks.SNOW_LAYER);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, SNOWY);
    }

    @Override
    public Item getDropItem(BlockState blockState, World world, BlockPos blockPos, int i) {
        return Item.byBlock(Blocks.DIRT);
    }
}


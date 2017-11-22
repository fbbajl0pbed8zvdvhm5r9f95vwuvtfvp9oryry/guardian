package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.piston.PistonMoveBehavior;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.DyeColor;

public class GlazedTerracottaBlock extends HorizontalFacingBlock {
    public GlazedTerracottaBlock(DyeColor dyeColor) {
        super(Material.STONE, dyeColor.getMapColor());
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(FACING, blockPlaceContext.getFacing().getOpposite());
    }

    @Override
    public PistonMoveBehavior getPistonMoveBehavior(BlockState blockState) {
        return PistonMoveBehavior.PUSH_ONLY;
    }
}


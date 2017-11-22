package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.util.math.Direction;

public class AxisBlock extends Block {
    public static final EnumProperty<Direction.Axis> AXIS = EnumProperty.of("axis", Direction.Axis.class);

    public AxisBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
        this.setDefaultState(this.defaultState().set(AXIS, Direction.Axis.Y));
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        switch (blockRotation) {
            case COUNTERCLOCKWISE_90:
            case CLOCKWISE_90:
                switch ((Direction.Axis)blockState.get(AXIS)) {
                    case X:
                        return blockState.set(AXIS, Direction.Axis.Z);
                    case Z:
                        return blockState.set(AXIS, Direction.Axis.X);
                    default:
                        return blockState;
                }
            default:
                return blockState;
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AXIS);
    }

    @Override
    public BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        return this.defaultState().set(AXIS, blockPlaceContext.getFace().getAxis());
    }
}


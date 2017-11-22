package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.Direction;

public abstract class HorizontalFacingBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction.Plane.HORIZONTAL.get());

    protected HorizontalFacingBlock(Material material) {
        super(material);
    }

    protected HorizontalFacingBlock(Material material, MapColor mapColor) {
        super(material, mapColor);
    }

    protected HorizontalFacingBlock(Material material, MapColor mapColor, boolean bl) {
        super(material, mapColor, bl);
    }

    @Override
    public BlockState rotate(BlockState blockState, BlockRotation blockRotation) {
        return blockState.set(FACING, blockRotation.apply(blockState.get(FACING)));
    }

    @Override
    public BlockState mirror(BlockState blockState, BlockMirror blockMirror) {
        return blockState.rotate(blockMirror.rotation(blockState.get(FACING)));
    }
}


package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.Direction;

public abstract class FacingBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of(
        "facing", Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN
    );

    protected FacingBlock(Material material) {
        super(material);
    }
}


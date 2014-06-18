package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;

public abstract class HorizontalFacingBlock extends Block {
    protected static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    protected HorizontalFacingBlock(Material var1) {
        super(var1);
    }

    public static Direction getFacing(int var0) {
        return Direction.byIdHorizontal(var0 & 3);
    }
}


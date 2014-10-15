package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.util.math.Direction__Plane;

public abstract class HorizontalFacingBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);

    protected HorizontalFacingBlock(Material var1) {
        super(var1);
    }

    protected HorizontalFacingBlock(Material var1, MapColor var2) {
        super(var1, var2);
    }
}


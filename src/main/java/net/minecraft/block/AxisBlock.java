package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.util.math.Direction__Axis;

public abstract class AxisBlock extends Block {
    public static final EnumProperty AXIS = EnumProperty.of("axis", Direction__Axis.class);

    protected AxisBlock(Material var1) {
        super(var1);
    }
}


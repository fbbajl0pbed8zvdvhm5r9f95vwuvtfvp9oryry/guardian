package net.minecraft.block;

import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.state.property.DirectionProperty;

public abstract class FacingBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);

    protected FacingBlock(Material var1) {
        super(var1);
    }
}


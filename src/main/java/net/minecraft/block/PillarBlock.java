package net.minecraft.block;

import net.minecraft.class_2558;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.state.property.EnumProperty;

public abstract class PillarBlock extends Block {
    public static final EnumProperty AXIS = EnumProperty.of("axis", class_2558.class);

    protected PillarBlock(Material var1) {
        super(var1, var1.getColor());
    }

    protected PillarBlock(Material var1, MaterialColor var2) {
        super(var1, var2);
    }
}


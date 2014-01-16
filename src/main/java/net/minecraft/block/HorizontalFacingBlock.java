package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.util.math.Direction;

public abstract class HorizontalFacingBlock extends Block {
    protected HorizontalFacingBlock(Material var1) {
        super(var1);
    }

    public static Direction getFacing(int var0) {
        return Direction.byIdHorizontal(var0 & 3);
    }
}


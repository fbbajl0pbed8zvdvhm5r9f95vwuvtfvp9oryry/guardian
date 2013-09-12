package net.minecraft.block;

import net.minecraft.block.material.Material;

public abstract class HorizontalFacingBlock extends Block {
    protected HorizontalFacingBlock(Material var1) {
        super(var1);
    }

    public static int getFacing(int var0) {
        return var0 & 3;
    }
}


package net.minecraft.block;

import net.minecraft.block.material.Material;

public abstract class FacingBlock extends Block {
    protected FacingBlock(Material var1) {
        super(var1);
    }

    public static int getRotation(int var0) {
        return var0 & 3;
    }
}


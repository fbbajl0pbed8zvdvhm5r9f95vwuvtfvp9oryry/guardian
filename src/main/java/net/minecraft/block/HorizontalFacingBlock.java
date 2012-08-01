package net.minecraft.block;

import net.minecraft.block.material.Material;

public abstract class HorizontalFacingBlock extends Block {
    protected HorizontalFacingBlock(int var1, int var2, Material var3) {
        super(var1, var2, var3);
    }

    protected HorizontalFacingBlock(int var1, Material var2) {
        super(var1, var2);
    }

    public static int getFacing(int var0) {
        return var0 & 3;
    }
}


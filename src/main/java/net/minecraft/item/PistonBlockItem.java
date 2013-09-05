package net.minecraft.item;

import net.minecraft.block.Block;

public class PistonBlockItem extends BlockItem {
    public PistonBlockItem(Block var1) {
        super(var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return 7;
    }
}


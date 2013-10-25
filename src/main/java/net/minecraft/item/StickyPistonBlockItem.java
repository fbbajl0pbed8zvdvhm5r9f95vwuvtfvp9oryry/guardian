package net.minecraft.item;

import net.minecraft.block.Block;

public class StickyPistonBlockItem extends BlockItem {
    public StickyPistonBlockItem(Block var1) {
        super(var1);
    }

    @Override
    public int getMeta(int var1) {
        return 7;
    }
}


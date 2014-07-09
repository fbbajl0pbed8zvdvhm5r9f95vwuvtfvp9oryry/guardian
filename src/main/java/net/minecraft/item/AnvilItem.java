package net.minecraft.item;

import net.minecraft.block.Block;

public class AnvilItem extends VariantBlockItem {
    public AnvilItem(Block var1) {
        super(var1, var1, new String[]{"intact", "slightlyDamaged", "veryDamaged"});
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1 << 2;
    }
}


package net.minecraft.item;

import net.minecraft.block.AnvilBlock;
import net.minecraft.block.Block;

public class AnvilItem extends VariantBlockItem {
    public AnvilItem(Block var1) {
        super(var1.id - 256, var1, AnvilBlock.VARIANTS);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1 << 2;
    }
}


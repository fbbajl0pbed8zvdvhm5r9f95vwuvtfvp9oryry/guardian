package net.minecraft.item;

import net.minecraft.block.Blocks;

public class ItemNameBlockItem extends BlockItem {
    public ItemNameBlockItem() {
        super(Blocks.TRIPWIRE);
    }

    @Override
    public String getTranslationKey() {
        return this.makeTranslationKey();
    }
}


package net.minecraft.item;

import net.minecraft.block.Blocks;

public class ItemNameBlockItem extends BlockItem {
    public ItemNameBlockItem(Item.Properties properties) {
        super(Blocks.TRIPWIRE, properties);
    }

    @Override
    public String getTranslationKey() {
        return this.makeTranslationKey();
    }
}


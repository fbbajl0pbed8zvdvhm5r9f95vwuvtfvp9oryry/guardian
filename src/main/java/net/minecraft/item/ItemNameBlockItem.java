package net.minecraft.item;

import net.minecraft.block.Block;

public class ItemNameBlockItem extends BlockItem {
    public ItemNameBlockItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public String getTranslationKey() {
        return this.makeTranslationKey();
    }
}


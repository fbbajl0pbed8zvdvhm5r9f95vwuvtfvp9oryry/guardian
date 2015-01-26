package net.minecraft.item;

import net.minecraft.block.Block;

public class ColoredBlockItem extends BlockItem {
    public ColoredBlockItem(Block block) {
        super(block);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int i) {
        return i;
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return super.getTranslationKey() + "." + DyeColor.byId(itemStack.getMetadata()).getName();
    }
}


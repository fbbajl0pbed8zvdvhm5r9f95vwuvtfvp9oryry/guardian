package net.minecraft.item;

import net.minecraft.block.Block;

public class ColoredBlockItem extends BlockItem {
    public ColoredBlockItem(Block var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + DyeColor.byId(var1.getMetadata()).getName();
    }
}


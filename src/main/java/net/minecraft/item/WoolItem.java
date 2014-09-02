package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.util.DyeColor;

public class WoolItem extends BlockItem {
    public WoolItem(Block var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + DyeColor.byId(var1.getData()).getTranslationKey();
    }
}


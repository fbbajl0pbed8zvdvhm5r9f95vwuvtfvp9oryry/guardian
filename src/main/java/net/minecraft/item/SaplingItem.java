package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.SaplingBlock;

public class SaplingItem extends BlockItem {
    public SaplingItem(int var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSprite(int var1) {
        return Block.SAPLING.getSprite(0, var1);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= SaplingBlock.VARIANTS.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + SaplingBlock.VARIANTS[var2];
    }
}


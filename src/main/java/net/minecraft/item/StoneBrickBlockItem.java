package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StonebrickBlock;

public class StoneBrickBlockItem extends BlockItem {
    private Block block;

    public StoneBrickBlockItem(int var1, Block var2) {
        super(var1);
        this.block = var2;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSprite(int var1) {
        return this.block.getSprite(2, var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= StonebrickBlock.VARIANTS.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + StonebrickBlock.VARIANTS[var2];
    }
}


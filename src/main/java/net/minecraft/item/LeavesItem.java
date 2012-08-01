package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LeavesBlock;
import net.minecraft.client.world.color.FoliageColors;

public class LeavesItem extends BlockItem {
    public LeavesItem(int var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1 | 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getSprite(int var1) {
        return Block.LEAVES.getSprite(0, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(int var1, int var2) {
        if ((var1 & 1) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 2) == 2 ? FoliageColors.getBirchColor() : FoliageColors.getDefaultColor();
        }
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= LeavesBlock.VARIANTS.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + LeavesBlock.VARIANTS[var2];
    }
}


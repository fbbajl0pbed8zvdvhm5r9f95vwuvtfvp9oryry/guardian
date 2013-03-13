package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LeavesBlock;
import net.minecraft.client.Texture;
import net.minecraft.client.color.world.FoliageColors;

public class LeavesItem extends BlockItem {
    public LeavesItem(int var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Override
    public int getMeta(int var1) {
        return var1 | 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return Block.LEAVES.getTexture(0, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        int var3 = var1.getData();
        if ((var3 & 1) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var3 & 2) == 2 ? FoliageColors.getBirchColor() : FoliageColors.getDefaultColor();
        }
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= LeavesBlock.field_286.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + LeavesBlock.field_286[var2];
    }
}


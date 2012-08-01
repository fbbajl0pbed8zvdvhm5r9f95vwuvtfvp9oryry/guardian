package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.LeavesBlock;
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
    public int method_3343(int var1) {
        return Block.LEAVES.method_396(0, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_3344(int var1, int var2) {
        if ((var1 & 1) == 1) {
            return FoliageColors.getSpruceColor();
        } else {
            return (var1 & 2) == 2 ? FoliageColors.getBirchColor() : FoliageColors.getDefaultColor();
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


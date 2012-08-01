package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.PlanksBlock;

public class VariantBlockItem extends BlockItem {
    private Block field_4412;

    public VariantBlockItem(int var1, Block var2) {
        super(var1);
        this.field_4412 = var2;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_3343(int var1) {
        return this.field_4412.method_396(2, var1);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= PlanksBlock.field_512.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + PlanksBlock.field_512[var2];
    }
}


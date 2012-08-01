package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.StoneBrickBlock;

public class class_1092 extends BlockItem {
    private Block field_4397;

    public class_1092(int var1, Block var2) {
        super(var1);
        this.field_4397 = var2;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_3343(int var1) {
        return this.field_4397.method_396(2, var1);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= StoneBrickBlock.field_322.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + StoneBrickBlock.field_322[var2];
    }
}


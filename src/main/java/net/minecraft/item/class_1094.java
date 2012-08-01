package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.InfestedBlock;

public class class_1094 extends BlockItem {
    public class_1094(int var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_3343(int var1) {
        return Block.MONSTER_EGG.method_396(0, var1);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= InfestedBlock.field_329.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + InfestedBlock.field_329[var2];
    }
}


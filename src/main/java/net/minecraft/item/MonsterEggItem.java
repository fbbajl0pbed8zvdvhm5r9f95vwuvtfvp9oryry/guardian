package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.InfestedBlock;

public class MonsterEggItem extends BlockItem {
    public MonsterEggItem(int var1) {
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
        return Block.MONSTER_EGG.getSprite(0, var1);
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= InfestedBlock.VARIANTS.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + InfestedBlock.VARIANTS[var2];
    }
}


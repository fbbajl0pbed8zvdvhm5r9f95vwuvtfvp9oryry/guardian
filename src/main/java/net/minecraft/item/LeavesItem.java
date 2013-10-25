package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.LeavesBlock;
import net.minecraft.client.Texture;

public class LeavesItem extends BlockItem {
    private final LeavesBlock leavesBlock;

    public LeavesItem(LeavesBlock var1) {
        super(var1);
        this.leavesBlock = var1;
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
        return this.leavesBlock.getTexture(0, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return this.leavesBlock.method_459(var1.getData());
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= this.leavesBlock.method_6493().length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + this.leavesBlock.method_6493()[var2];
    }
}


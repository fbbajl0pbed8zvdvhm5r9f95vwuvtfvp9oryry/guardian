package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractLeavesBlock;

public class LeavesItem extends BlockItem {
    private final AbstractLeavesBlock block;

    public LeavesItem(AbstractLeavesBlock var1) {
        super(var1);
        this.block = var1;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1 | 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return this.block.getColor(this.block.getStateFromMetadata(var1.getMetadata()));
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + this.block.getVariant(var1.getMetadata()).getName();
    }
}


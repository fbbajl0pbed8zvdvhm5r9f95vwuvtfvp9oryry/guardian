package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractLeavesBlock;

public class LeavesItem extends BlockItem {
    private final AbstractLeavesBlock block;

    public LeavesItem(AbstractLeavesBlock abstractLeavesBlock) {
        super(abstractLeavesBlock);
        this.block = abstractLeavesBlock;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Override
    public int getBlockMetadata(int i) {
        return i | 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack itemStack, int i) {
        return this.block.getColor(this.block.getStateFromMetadata(itemStack.getMetadata()));
    }

    @Override
    public String getTranslationKey(ItemStack itemStack) {
        return super.getTranslationKey() + "." + this.block.getVariant(itemStack.getMetadata()).getName();
    }
}


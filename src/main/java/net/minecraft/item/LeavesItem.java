package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.LeavesBlock;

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
    public int getDisplayColor(ItemStack var1, int var2) {
        return this.leavesBlock.getColor(this.leavesBlock.stateFromData(var1.getData()));
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + this.leavesBlock.method_8805(var1.getData()).method_8845();
    }
}


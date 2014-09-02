package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;

public class GrassBlockItem extends BlockItem {
    private final Block coloredBlock;
    private String[] names;

    public GrassBlockItem(Block var1, boolean var2) {
        super(var1);
        this.coloredBlock = var1;
        if (var2) {
            this.setMaxDamage(0);
            this.setUnbreakable(true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return this.coloredBlock.getColor(this.coloredBlock.stateFromData(var1.getData()));
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    public GrassBlockItem setNamed(String[] var1) {
        this.names = var1;
        return this;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        if (this.names == null) {
            return super.getTranslationKey(var1);
        }

        int var2 = var1.getData();
        return var2 >= 0 && var2 < this.names.length ? super.getTranslationKey(var1) + "." + this.names[var2] : super.getTranslationKey(var1);
    }
}


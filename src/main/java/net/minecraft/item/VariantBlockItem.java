package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Texture;

public class VariantBlockItem extends BlockItem {
    protected final Block field_5447;
    protected final String[] field_5448;

    public VariantBlockItem(Block var1, Block var2, String[] var3) {
        super(var1);
        this.field_5447 = var2;
        this.field_5448 = var3;
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return this.field_5447.getTexture(2, var1);
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getData();
        if (var2 < 0 || var2 >= this.field_5448.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + this.field_5448[var2];
    }
}


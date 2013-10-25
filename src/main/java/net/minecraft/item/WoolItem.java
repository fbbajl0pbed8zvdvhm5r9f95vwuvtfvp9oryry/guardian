package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.WoolBlock;
import net.minecraft.client.Texture;

public class WoolItem extends BlockItem {
    public WoolItem(Block var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return this.block.method_6444(2, WoolBlock.method_6467(var1));
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + DyeItem.field_4196[WoolBlock.method_6467(var1.getData())];
    }
}


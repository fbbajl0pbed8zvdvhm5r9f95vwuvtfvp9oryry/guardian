package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.WoolBlockOld;
import net.minecraft.client.Texture;

public class WoolItem extends BlockItem {
    public WoolItem(int var1) {
        super(var1);
        this.setMaxDamage(0);
        this.setUnbreakable(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        return Block.WOOL.getTexture(2, WoolBlockOld.method_291(var1));
    }

    @Override
    public int getMeta(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        return super.getTranslationKey() + "." + DyeItem.field_4196[WoolBlockOld.method_291(var1.getData())];
    }
}


package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.Direction;

public class VariantBlockItem extends BlockItem {
    protected final Block spriteProvider;
    protected final String[] variants;

    public VariantBlockItem(Block var1, Block var2, String[] var3) {
        super(var1);
        this.spriteProvider = var2;
        this.variants = var3;
        this.setMaxDamage(0);
        this.setHasCustomData(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.spriteProvider.getSprite(Direction.NORTH, var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= this.variants.length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + this.variants[var2];
    }
}


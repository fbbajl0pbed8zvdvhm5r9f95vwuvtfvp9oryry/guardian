package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.AbstractLeavesBlock;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.Direction;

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
    public Sprite getSprite(int var1) {
        return this.block.getSprite(Direction.DOWN, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return this.block.getColor(var1.getMetadata());
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = var1.getMetadata();
        if (var2 < 0 || var2 >= this.block.getVariants().length) {
            var2 = 0;
        }

        return super.getTranslationKey() + "." + this.block.getVariants()[var2];
    }
}


package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.util.math.Direction;

public class PlantBlockItem extends BlockItem {
    private final Block block;
    private String[] names;

    public PlantBlockItem(Block var1, boolean var2) {
        super(var1);
        this.block = var1;
        if (var2) {
            this.setMaxDamage(0);
            this.setHasCustomData(true);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        return this.block.getColor(var1.getMetadata());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1) {
        return this.block.getSprite(Direction.DOWN, var1);
    }

    @Override
    public int getBlockMetadata(int var1) {
        return var1;
    }

    public PlantBlockItem setNames(String[] var1) {
        this.names = var1;
        return this;
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        if (this.names == null) {
            return super.getTranslationKey(var1);
        }

        int var2 = var1.getMetadata();
        return var2 >= 0 && var2 < this.names.length ? super.getTranslationKey(var1) + "." + this.names[var2] : super.getTranslationKey(var1);
    }
}


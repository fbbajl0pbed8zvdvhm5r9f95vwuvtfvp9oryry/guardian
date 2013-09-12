package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public abstract class AxisBlock extends Block {
    @Environment(EnvType.CLIENT)
    protected Sprite topSprite;

    protected AxisBlock(Material var1) {
        super(var1);
    }

    @Override
    public int getRenderType() {
        return 31;
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var9 & 3;
        byte var11 = 0;
        switch (var5) {
            case 0:
            case 1:
                var11 = 0;
                break;
            case 2:
            case 3:
                var11 = 8;
                break;
            case 4:
            case 5:
                var11 = 4;
        }

        return var10 | var11;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        int var3 = var2 & 12;
        int var4 = var2 & 3;
        if (var3 != 0 || var1 != 1 && var1 != 0) {
            if (var3 != 4 || var1 != 5 && var1 != 4) {
                return var3 != 8 || var1 != 2 && var1 != 3 ? this.getSideSprite(var4) : this.getTopSprite(var4);
            } else {
                return this.getTopSprite(var4);
            }
        } else {
            return this.getTopSprite(var4);
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract Sprite getSideSprite(int i);

    @Environment(EnvType.CLIENT)
    protected Sprite getTopSprite(int var1) {
        return this.topSprite;
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1 & 3;
    }

    public int getAxis(int var1) {
        return var1 & 3;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(this), 1, this.getAxis(var1));
    }
}


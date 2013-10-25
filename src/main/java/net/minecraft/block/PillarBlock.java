package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public abstract class PillarBlock extends Block {
    @Environment(EnvType.CLIENT)
    protected Texture field_6253;

    protected PillarBlock(Material var1) {
        super(var1);
    }

    @Override
    public int getBlockType() {
        return 31;
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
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
    public Texture getTexture(int var1, int var2) {
        int var3 = var2 & 12;
        int var4 = var2 & 3;
        if (var3 != 0 || var1 != 1 && var1 != 0) {
            if (var3 != 4 || var1 != 5 && var1 != 4) {
                return var3 != 8 || var1 != 2 && var1 != 3 ? this.method_5542(var4) : this.method_5543(var4);
            } else {
                return this.method_5543(var4);
            }
        } else {
            return this.method_5543(var4);
        }
    }

    @Environment(EnvType.CLIENT)
    protected abstract Texture method_5542(int i);

    @Environment(EnvType.CLIENT)
    protected Texture method_5543(int var1) {
        return this.field_6253;
    }

    @Override
    public int method_431(int var1) {
        return var1 & 3;
    }

    public int method_5544(int var1) {
        return var1 & 3;
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Item.fromBlock(this), 1, this.method_5544(var1));
    }
}


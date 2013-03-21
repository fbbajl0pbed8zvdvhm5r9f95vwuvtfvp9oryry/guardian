package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class WoolBlockOld extends Block {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5533;

    public WoolBlockOld() {
        super(35, Material.WOOL);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.field_5533[var2 % this.field_5533.length];
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    public static int method_291(int var0) {
        return ~var0 & 15;
    }

    public static int method_290(int var0) {
        return ~var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5533 = new Texture[16];

        for (int var2 = 0; var2 < this.field_5533.length; var2++) {
            this.field_5533[var2] = var1.registerTexture("cloth_" + var2);
        }
    }
}


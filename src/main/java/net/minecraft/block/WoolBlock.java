package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class WoolBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture[] textures;

    public WoolBlock(Material var1) {
        super(var1);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.textures[var2 % this.textures.length];
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    public static int method_6467(int var0) {
        return method_5540(var0);
    }

    public static int method_5540(int var0) {
        return ~var0 & 15;
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return MaterialColor.method_6587(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.textures = new Texture[16];

        for (int var2 = 0; var2 < this.textures.length; var2++) {
            this.textures[var2] = var1.registerTexture(this.getTextureName() + "_" + DyeItem.field_6171[method_5540(var2)]);
        }
    }
}


package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class StainedGlassBlock extends TransparentBlock {
    private static final Texture[] field_7488 = new Texture[16];

    public StainedGlassBlock(Material var1) {
        super("glass", var1, false);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return field_7488[var2 % field_7488.length];
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public static int method_6510(int var0) {
        return ~var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < field_7488.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_479() {
        return 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        for (int var2 = 0; var2 < field_7488.length; var2++) {
            field_7488[var2] = var1.registerTexture(this.getTextureName() + "_" + DyeItem.field_6171[method_6510(var2)]);
        }
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }
}


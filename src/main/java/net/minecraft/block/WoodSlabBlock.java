package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class WoodSlabBlock extends SlabBlock {
    public static final String[] field_511 = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};

    public WoodSlabBlock(boolean var1) {
        super(var1, Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Blocks.PLANKS.getTexture(var1, var2 & 7);
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.WOODEN_SLAB);
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Item.fromBlock(Blocks.WOODEN_SLAB), 2, var1 & 7);
    }

    @Override
    public String getVariantTranslationKey(int var1) {
        if (var1 < 0 || var1 >= field_511.length) {
            var1 = 0;
        }

        return super.getTranslationKey() + "." + field_511[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        if (var1 != Item.fromBlock(Blocks.DOUBLE_WOODEN_SLAB)) {
            for (int var4 = 0; var4 < field_511.length; var4++) {
                var3.add(new ItemStack(var1, 1, var4));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}


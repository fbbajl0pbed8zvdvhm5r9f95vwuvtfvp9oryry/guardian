package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public class WoodenSlabBlock extends SlabBlock {
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle"};

    public WoodenSlabBlock(int var1, boolean var2) {
        super(var1, var2, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Block.PLANKS.getSprite(var1, var2 & 7);
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.WOODEN_SLAB.id;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Block.WOODEN_SLAB.id, 2, var1 & 7);
    }

    @Override
    public String getName(int var1) {
        if (var1 < 0 || var1 >= VARIANTS.length) {
            var1 = 0;
        }

        return super.getTranslationKey() + "." + VARIANTS[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List<ItemStack> var3) {
        if (var1 != Block.DOUBLE_WOODEN_SLAB.id) {
            for (int var4 = 0; var4 < 4; var4++) {
                var3.add(new ItemStack(var1, 1, var4));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}


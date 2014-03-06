package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Direction;

public class WoodenSlabBlock extends SlabBlock {
    private static final List SINGLE_MODEL_VARIANTS = Lists.newArrayList(
        "oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "oak_upper", "spruce_upper", "birch_upper", "jungle_upper", "acacia_upper", "dark_oak_upper"
    );
    private static final List DOUBLE_MODEL_VARIANTS = Lists.newArrayList("oak", "spruce", "birch", "jungle", "acacia", "dark_oak");
    public static final String[] VARIANTS = new String[]{"oak", "spruce", "birch", "jungle", "acacia", "big_oak"};

    public WoodenSlabBlock(boolean var1) {
        super(var1, Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return Blocks.PLANKS.getSprite(var1, var2 & 7);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return this.doubleSlab ? DOUBLE_MODEL_VARIANTS : SINGLE_MODEL_VARIANTS;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.WOODEN_SLAB);
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(Blocks.WOODEN_SLAB), 2, var1 & 7);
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
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        if (var1 != Item.byBlock(Blocks.DOUBLE_WOODEN_SLAB)) {
            for (int var4 = 0; var4 < VARIANTS.length; var4++) {
                var3.add(new ItemStack(var1, 1, var4));
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}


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

public class StoneSlabBlock extends SlabBlock {
    private static final List DOUBLE_MODEL_VARIANTS = Lists.newArrayList(
        "stone",
        "sandstone",
        "wood_old",
        "cobble",
        "brick",
        "stone_brick",
        "nether_brick",
        "quartz",
        "stone_upper",
        "sandstone_upper",
        "wood_old_upper",
        "cobble_upper",
        "brick_upper",
        "stone_brick_upper",
        "nether_brick_upper",
        "quartz_upper"
    );
    private static final List SINGLE_MODEL_VARIANTS = Lists.newArrayList(
        "stone",
        "sandstone",
        "wood_old",
        "cobble",
        "brick",
        "stone_brick",
        "nether_brick",
        "quartz",
        "top_stone",
        "top_sandstone",
        "top_wood_old",
        "top_cobble",
        "top_brick",
        "top_stone_brick",
        "top_nether_brick",
        "top_quartz"
    );
    public static final String[] VARIANTS = new String[]{"stone", "sand", "wood", "cobble", "brick", "smoothStoneBrick", "netherBrick", "quartz"};
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    public StoneSlabBlock(boolean var1) {
        super(var1, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        int var3 = var2 & 7;
        if (this.doubleSlab && (var2 & 8) != 0) {
            var1 = Direction.UP;
        }

        if (var3 == 0) {
            return var1 != Direction.UP && var1 != Direction.DOWN ? this.topSprite : this.sprite;
        } else if (var3 == 1) {
            return Blocks.SANDSTONE.getSprite(var1);
        } else if (var3 == 2) {
            return Blocks.PLANKS.getSprite(var1);
        } else if (var3 == 3) {
            return Blocks.COBBLESTONE.getSprite(var1);
        } else if (var3 == 4) {
            return Blocks.BRICKS.getSprite(var1);
        } else if (var3 == 5) {
            return Blocks.STONE_BRICKS.getSprite(var1, 0);
        } else if (var3 == 6) {
            return Blocks.NETHER_BRICKS.getSprite(Direction.UP);
        } else {
            return var3 == 7 ? Blocks.QUARTZ_BLOCK.getSprite(var1) : this.sprite;
        }
    }

    @Override
    public List getModelVariants() {
        return this.doubleSlab ? SINGLE_MODEL_VARIANTS : DOUBLE_MODEL_VARIANTS;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.STONE_SLAB);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("stone_slab_top");
        this.topSprite = var1.registerSprite("stone_slab_side");
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(Blocks.STONE_SLAB), 2, var1 & 7);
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
        if (var1 != Item.byBlock(Blocks.DOUBLE_STONE_SLAB)) {
            for (int var4 = 0; var4 <= 7; var4++) {
                if (var4 != 2) {
                    var3.add(new ItemStack(var1, 1, var4));
                }
            }
        }
    }
}


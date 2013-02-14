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

public class StoneSlabBlock extends SlabBlock {
    public static final String[] VARIANTS = new String[]{"stone", "sand", "wood", "cobble", "brick", "smoothStoneBrick", "netherBrick", "quartz"};
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    public StoneSlabBlock(int var1, boolean var2) {
        super(var1, var2, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        int var3 = var2 & 7;
        if (this.doubleSlab && (var2 & 8) != 0) {
            var1 = 1;
        }

        if (var3 == 0) {
            return var1 != 1 && var1 != 0 ? this.topSprite : this.sprite;
        } else if (var3 == 1) {
            return Block.SANDSTONE.getSprite(var1);
        } else if (var3 == 2) {
            return Block.PLANKS.getSprite(var1);
        } else if (var3 == 3) {
            return Block.COBBLESTONE.getSprite(var1);
        } else if (var3 == 4) {
            return Block.BRICKS.getSprite(var1);
        } else if (var3 == 5) {
            return Block.STONE_BRICKS.getSprite(var1, 0);
        } else if (var3 == 6) {
            return Block.NETHER_BRICKS.getSprite(1);
        } else {
            return var3 == 7 ? Block.QUARTZ_BLOCK.getSprite(1) : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("stoneslab_top");
        this.topSprite = var1.registerSprite("stoneslab_side");
    }

    @Override
    public int getDropItem(int var1, Random var2, int var3) {
        return Block.STONE_SLAB.id;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Block.STONE_SLAB.id, 2, var1 & 7);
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
        if (var1 != Block.DOUBLE_STONE_SLAB.id) {
            for (int var4 = 0; var4 <= 7; var4++) {
                if (var4 != 2) {
                    var3.add(new ItemStack(var1, 1, var4));
                }
            }
        }
    }
}


package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

public class StoneSlabBlock extends SlabBlock {
    public static final String[] VARIANTS = new String[]{"stone", "sand", "wood", "cobble", "brick", "smoothStoneBrick", "netherBrick"};

    public StoneSlabBlock(int var1, boolean var2) {
        super(var1, var2, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1, int var2) {
        int var3 = var2 & 7;
        if (var3 == 0) {
            return var1 <= 1 ? 6 : 5;
        }

        if (var3 == 1) {
            if (var1 == 0) {
                return 208;
            } else {
                return var1 == 1 ? 176 : 192;
            }
        } else if (var3 == 2) {
            return 4;
        } else if (var3 == 3) {
            return 16;
        } else if (var3 == 4) {
            return Block.BRICKS.sprite;
        } else if (var3 == 5) {
            return Block.STONE_BRICKS.sprite;
        } else {
            return var3 == 6 ? Block.NETHER_BRICKS.sprite : 6;
        }
    }

    @Override
    public int getSprite(int var1) {
        return this.getSprite(var1, 0);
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
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        if (var1 != Block.DOUBLE_STONE_SLAB.id) {
            for (int var4 = 0; var4 < 7; var4++) {
                if (var4 != 2) {
                    var3.add(new ItemStack(var1, 1, var4));
                }
            }
        }
    }
}


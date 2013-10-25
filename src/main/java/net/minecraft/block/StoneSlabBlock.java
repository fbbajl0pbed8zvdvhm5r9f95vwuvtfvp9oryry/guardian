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

public class StoneSlabBlock extends SlabBlock {
    public static final String[] field_330 = new String[]{"stone", "sand", "wood", "cobble", "brick", "smoothStoneBrick", "netherBrick", "quartz"};
    @Environment(EnvType.CLIENT)
    private Texture field_5603;

    public StoneSlabBlock(boolean var1) {
        super(var1, Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        int var3 = var2 & 7;
        if (this.field_283 && (var2 & 8) != 0) {
            var1 = 1;
        }

        if (var3 == 0) {
            return var1 != 1 && var1 != 0 ? this.field_5603 : this.side;
        } else if (var3 == 1) {
            return Blocks.SANDSTONE.getSideTexture(var1);
        } else if (var3 == 2) {
            return Blocks.PLANKS.getSideTexture(var1);
        } else if (var3 == 3) {
            return Blocks.COBBLESTONE.getSideTexture(var1);
        } else if (var3 == 4) {
            return Blocks.BRICKS.getSideTexture(var1);
        } else if (var3 == 5) {
            return Blocks.STONE_BRICKS.getTexture(var1, 0);
        } else if (var3 == 6) {
            return Blocks.NETHER_BRICKS.getSideTexture(1);
        } else {
            return var3 == 7 ? Blocks.QUARTZ_BLOCK.getSideTexture(var1) : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("stone_slab_top");
        this.field_5603 = var1.registerTexture("stone_slab_side");
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.STONE_SLAB);
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Item.fromBlock(Blocks.STONE_SLAB), 2, var1 & 7);
    }

    @Override
    public String getVariantTranslationKey(int var1) {
        if (var1 < 0 || var1 >= field_330.length) {
            var1 = 0;
        }

        return super.getTranslationKey() + "." + field_330[var1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        if (var1 != Item.fromBlock(Blocks.DOUBLE_STONE_SLAB)) {
            for (int var4 = 0; var4 <= 7; var4++) {
                if (var4 != 2) {
                    var3.add(new ItemStack(var1, 1, var4));
                }
            }
        }
    }
}


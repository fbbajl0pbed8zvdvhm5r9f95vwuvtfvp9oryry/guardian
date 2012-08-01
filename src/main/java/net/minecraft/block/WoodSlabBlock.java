package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class WoodSlabBlock extends SlabBlock {
    public static final String[] field_511 = new String[]{"oak", "spruce", "birch", "jungle"};

    public WoodSlabBlock(int var1, boolean var2) {
        super(var1, var2, Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        switch (var2 & 7) {
            case 1:
                return 198;
            case 2:
                return 214;
            case 3:
                return 199;
            default:
                return 4;
        }
    }

    @Override
    public int method_395(int var1) {
        return this.method_396(var1, 0);
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.WOODEN_SLAB.id;
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Block.WOODEN_SLAB.id, 2, var1 & 7);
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
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        if (var1 != Block.DOUBLE_WOODEN_SLAB.id) {
            for (int var4 = 0; var4 < 4; var4++) {
                var3.add(new ItemStack(var1, 1, var4));
            }
        }
    }
}


package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class StoneBrickBlock extends Block {
    public static final String[] field_322 = new String[]{"default", "mossy", "cracked", "chiseled"};

    public StoneBrickBlock(int var1) {
        super(var1, 54, Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        switch (var2) {
            case 1:
                return 100;
            case 2:
                return 101;
            case 3:
                return 213;
            default:
                return 54;
        }
    }

    @Override
    protected int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 4; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}


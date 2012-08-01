package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class SandstoneBlock extends Block {
    public static final String[] field_317 = new String[]{"default", "chiseled", "smooth"};

    public SandstoneBlock(int var1) {
        super(var1, 192, Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var1 != 1 && (var1 != 0 || var2 != 1 && var2 != 2)) {
            if (var1 == 0) {
                return 208;
            } else if (var2 == 1) {
                return 229;
            } else {
                return var2 == 2 ? 230 : 192;
            }
        } else {
            return 176;
        }
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 1) {
            return this.field_439 - 16;
        } else {
            return var1 == 0 ? this.field_439 + 16 : this.field_439;
        }
    }

    @Override
    protected int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }
}


package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;

public class WoolBlockOld extends Block {
    public WoolBlockOld() {
        super(35, 64, Material.WOOL);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        if (var2 == 0) {
            return this.field_439;
        }

        var2 = ~(var2 & 15);
        return 113 + ((var2 & 8) >> 3) + (var2 & 7) * 16;
    }

    @Override
    protected int method_431(int var1) {
        return var1;
    }

    public static int method_291(int var0) {
        return ~var0 & 15;
    }

    public static int method_290(int var0) {
        return ~var0 & 15;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}


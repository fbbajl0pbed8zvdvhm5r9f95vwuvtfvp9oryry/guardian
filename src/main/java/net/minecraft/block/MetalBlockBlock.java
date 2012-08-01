package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class MetalBlockBlock extends Block {
    public MetalBlockBlock(int var1, int var2) {
        super(var1, Material.IRON);
        this.field_439 = var2;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_395(int var1) {
        return this.field_439;
    }
}


package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class MetalBlockBlock extends Block {
    public MetalBlockBlock(int var1) {
        super(var1, Material.IRON);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }
}


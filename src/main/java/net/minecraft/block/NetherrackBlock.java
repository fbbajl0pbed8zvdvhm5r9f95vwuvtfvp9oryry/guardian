package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class NetherrackBlock extends Block {
    public NetherrackBlock(int var1, int var2) {
        super(var1, var2, Material.STONE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }
}


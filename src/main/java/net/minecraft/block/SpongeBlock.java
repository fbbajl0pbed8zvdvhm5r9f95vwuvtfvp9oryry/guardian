package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class SpongeBlock extends Block {
    protected SpongeBlock(int var1) {
        super(var1, Material.SPONGE);
        this.field_439 = 48;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }
}


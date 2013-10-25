package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;

public class SpongeBlock extends Block {
    protected SpongeBlock() {
        super(Material.SPONGE);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }
}


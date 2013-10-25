package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.itemgroup.ItemGroup;

public class MetalBlockBlock extends Block {
    private final MaterialColor field_7464;

    public MetalBlockBlock(MaterialColor var1) {
        super(Material.IRON);
        this.field_7464 = var1;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public MaterialColor getMapColor(int var1) {
        return this.field_7464;
    }
}


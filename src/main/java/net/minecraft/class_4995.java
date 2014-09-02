package net.minecraft;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.item.itemgroup.ItemGroup;

public class class_4995 extends Block {
    private final MaterialColor field_22430;

    public class_4995(MaterialColor var1) {
        super(Material.IRON);
        this.field_22430 = var1;
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return this.field_22430;
    }
}


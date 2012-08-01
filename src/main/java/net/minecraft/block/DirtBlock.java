package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class DirtBlock extends Block {
    protected DirtBlock(int var1, int var2) {
        super(var1, var2, Material.DIRT);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }
}


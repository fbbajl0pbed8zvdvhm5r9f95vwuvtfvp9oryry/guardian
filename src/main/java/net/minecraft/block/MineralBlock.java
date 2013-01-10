package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class MineralBlock extends Block {
    public MineralBlock(int var1) {
        super(var1, Material.IRON);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }
}


package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class MineralBlock extends Block {
    public MineralBlock() {
        super(Material.IRON);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }
}


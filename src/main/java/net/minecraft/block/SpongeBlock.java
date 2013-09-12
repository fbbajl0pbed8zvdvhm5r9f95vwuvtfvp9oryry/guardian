package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class SpongeBlock extends Block {
    protected SpongeBlock() {
        super(Material.SPONGE);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }
}


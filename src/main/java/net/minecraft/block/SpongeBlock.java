package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class SpongeBlock extends Block {
    protected SpongeBlock(int var1) {
        super(var1, Material.SPONGE);
        this.sprite = 48;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }
}


package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class MineralBlock extends Block {
    public MineralBlock(int var1, int var2) {
        super(var1, Material.IRON);
        this.sprite = var2;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getSprite(int var1) {
        return this.sprite;
    }
}


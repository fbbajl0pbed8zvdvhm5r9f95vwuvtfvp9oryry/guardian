package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;

public class MineralBlock extends Block {
    private final MapColor color;

    public MineralBlock(MapColor var1) {
        super(Material.IRON);
        this.color = var1;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public MapColor getMapColor(int var1) {
        return this.color;
    }

    @Override
    public int getRenderType() {
        return 43;
    }
}


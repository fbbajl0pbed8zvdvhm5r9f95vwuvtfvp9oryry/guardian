package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Direction;

public class HayBlock extends AxisBlock {
    public HayBlock() {
        super(Material.GRASS, MapColor.YELLOW);
        this.setDefaultState(this.stateDefinition.any().set(AXIS, Direction.Axis.Y));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }
}


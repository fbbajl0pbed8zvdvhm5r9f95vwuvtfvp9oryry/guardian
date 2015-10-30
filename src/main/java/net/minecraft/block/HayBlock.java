package net.minecraft.block;

import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HayBlock extends AxisBlock {
    public HayBlock() {
        super(Material.GRASS, MapColor.YELLOW);
        this.setDefaultState(this.stateDefinition.any().set(AXIS, Direction.Axis.Y));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public void onFallenOn(World world, BlockPos blockPos, Entity entity, float f) {
        entity.takeFallDamage(f, 0.2F);
    }
}


package net.minecraft.world.level.block.entity;

import net.minecraft.world.Container;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface Hopper extends Container {
    VoxelShape INSIDE = Block.box(2.0, 11.0, 2.0, 14.0, 16.0, 14.0);
    VoxelShape ABOVE = Block.box(0.0, 16.0, 0.0, 16.0, 32.0, 16.0);
    VoxelShape SUCK = Shapes.or(INSIDE, ABOVE);

    default VoxelShape getSuckShape() {
        return SUCK;
    }

    /**
     * Gets the world X position for this hopper entity.
     */
    double getLevelX();

    /**
     * Gets the world Y position for this hopper entity.
     */
    double getLevelY();

    /**
     * Gets the world Z position for this hopper entity.
     */
    double getLevelZ();
}


package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.world.World;

public interface Hopper extends Inventory {
    VoxelShape INSIDE = VoxelShapes.block(0.125, 0.6875, 0.125, 0.875, 1.0, 0.875);
    VoxelShape ABOVE = VoxelShapes.block(0.0, 1.0, 0.0, 1.0, 2.0, 1.0);
    VoxelShape SUCK = VoxelShapes.or(INSIDE, ABOVE);

    default VoxelShape getSuckArea() {
        return SUCK;
    }

    @Nullable
    World getWorld();

    double getX();

    double getY();

    double getZ();
}


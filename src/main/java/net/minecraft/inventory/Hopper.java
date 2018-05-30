package net.minecraft.inventory;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.world.World;

public interface Hopper extends Inventory {
    VoxelShape INSIDE = Block.block(2.0, 11.0, 2.0, 14.0, 16.0, 14.0);
    VoxelShape ABOVE = Block.block(0.0, 16.0, 0.0, 16.0, 32.0, 16.0);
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


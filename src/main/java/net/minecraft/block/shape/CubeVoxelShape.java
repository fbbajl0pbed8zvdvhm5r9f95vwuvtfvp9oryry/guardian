package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.util.math.Direction;

final class CubeVoxelShape extends VoxelShape {
    CubeVoxelShape(VoxelSet voxelSet) {
        super(voxelSet);
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        return new CubePointRange(this.voxels.size(axis));
    }
}


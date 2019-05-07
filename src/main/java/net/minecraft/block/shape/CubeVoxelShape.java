package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public final class CubeVoxelShape extends VoxelShape {
    protected CubeVoxelShape(VoxelSet voxelSet) {
        super(voxelSet);
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        return new CubePointRange(this.voxels.size(axis));
    }

    @Override
    protected int getCoordIndex(Direction.Axis axis, double d) {
        int i = this.voxels.size(axis);
        return MathHelper.clamp(MathHelper.floor(d * i), -1, i);
    }
}


package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.util.math.Direction;

public final class IntVoxelShape extends VoxelShape {
    private final int x;
    private final int y;
    private final int z;

    public IntVoxelShape(VoxelSet voxelSet, int i, int j, int k) {
        super(voxelSet);
        this.x = i;
        this.y = j;
        this.z = k;
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        return new IntRangeDoubleList(this.voxels.size(axis), axis.choose(this.x, this.y, this.z));
    }
}


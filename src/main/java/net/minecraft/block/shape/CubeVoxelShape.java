package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.util.math.Direction;

final class CubeVoxelShape extends VoxelShape {
    final int f_44318486;
    final int f_53168621;
    final int f_70385785;
    final int f_94697230;
    final int f_45808475;
    final int f_59073318;

    CubeVoxelShape(VoxelSet voxelSet, int i, int j, int k, int l, int m, int n) {
        super(voxelSet);
        this.f_44318486 = i;
        this.f_53168621 = j;
        this.f_70385785 = k;
        this.f_94697230 = l;
        this.f_45808475 = m;
        this.f_59073318 = n;
    }

    @Override
    public double min(Direction.Axis axis) {
        return (double)axis.choose(this.f_44318486, this.f_53168621, this.f_70385785) / this.voxels.size(axis);
    }

    @Override
    public double max(Direction.Axis axis) {
        return (double)axis.choose(this.f_94697230, this.f_45808475, this.f_59073318) / this.voxels.size(axis);
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        return new CubePointRange(this.voxels.size(axis));
    }
}


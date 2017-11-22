package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.minecraft.util.math.Direction;

final class CubeVoxelShape extends VoxelShape {
    final int f_4101435;
    final int f_1824423;
    final int f_5664820;
    final int f_8334629;
    final int f_7904249;
    final int f_6910720;

    CubeVoxelShape(VoxelSet voxelSet, int i, int j, int k, int l, int m, int n) {
        super(voxelSet);
        this.f_4101435 = i;
        this.f_1824423 = j;
        this.f_5664820 = k;
        this.f_8334629 = l;
        this.f_7904249 = m;
        this.f_6910720 = n;
    }

    @Override
    public double min(Direction.Axis axis) {
        return (double)axis.choose(this.f_4101435, this.f_1824423, this.f_5664820) / this.voxels.size(axis);
    }

    @Override
    public double max(Direction.Axis axis) {
        return (double)axis.choose(this.f_8334629, this.f_7904249, this.f_6910720) / this.voxels.size(axis);
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        return new CubePointRange(this.voxels.size(axis));
    }
}


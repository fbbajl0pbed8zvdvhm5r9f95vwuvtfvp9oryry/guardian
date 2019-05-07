package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import net.minecraft.util.math.Direction;

public final class ArrayVoxelShape extends VoxelShape {
    private final DoubleList x;
    private final DoubleList y;
    private final DoubleList z;

    protected ArrayVoxelShape(VoxelSet voxelSet, double[] ds, double[] es, double[] fs) {
        this(
            voxelSet,
            DoubleArrayList.wrap(Arrays.copyOf(ds, voxelSet.sizeX() + 1)),
            DoubleArrayList.wrap(Arrays.copyOf(es, voxelSet.sizeY() + 1)),
            DoubleArrayList.wrap(Arrays.copyOf(fs, voxelSet.sizeZ() + 1))
        );
    }

    ArrayVoxelShape(VoxelSet voxelSet, DoubleList doubleList, DoubleList doubleList2, DoubleList doubleList3) {
        super(voxelSet);
        int i = voxelSet.sizeX() + 1;
        int j = voxelSet.sizeY() + 1;
        int k = voxelSet.sizeZ() + 1;
        if (i == doubleList.size() && j == doubleList2.size() && k == doubleList3.size()) {
            this.x = doubleList;
            this.y = doubleList2;
            this.z = doubleList3;
        } else {
            throw new IllegalArgumentException("Lengths of point arrays must be consistent with the size of the VoxelShape.");
        }
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        switch (axis) {
            case X:
                return this.x;
            case Y:
                return this.y;
            case Z:
                return this.z;
            default:
                throw new IllegalArgumentException();
        }
    }
}


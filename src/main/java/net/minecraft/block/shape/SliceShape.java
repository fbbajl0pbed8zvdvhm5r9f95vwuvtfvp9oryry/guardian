package net.minecraft.block.shape;

import it.unimi.dsi.fastutil.doubles.DoubleList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class SliceShape extends VoxelShape {
    private final VoxelShape delegate;
    private final Direction.Axis axis;
    private final DoubleList sliceCoords = new CubePointRange(1);

    public SliceShape(VoxelShape voxelShape, Direction.Axis axis, int i) {
        super(makeSlice(voxelShape.voxels, axis, i));
        this.delegate = voxelShape;
        this.axis = axis;
    }

    private static VoxelSet makeSlice(VoxelSet voxelSet, Direction.Axis axis, int i) {
        return new CroppedVoxelSet(
            voxelSet,
            axis.choose(i, 0, 0),
            axis.choose(0, i, 0),
            axis.choose(0, 0, i),
            axis.choose(i + 1, voxelSet.sizeX, voxelSet.sizeX),
            axis.choose(voxelSet.sizeY, i + 1, voxelSet.sizeY),
            axis.choose(voxelSet.sizeZ, voxelSet.sizeZ, i + 1)
        );
    }

    @Override
    protected DoubleList getCoordinates(Direction.Axis axis) {
        return axis == this.axis ? this.sliceCoords : this.delegate.getCoordinates(axis);
    }
}


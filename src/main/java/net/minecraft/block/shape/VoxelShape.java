package net.minecraft.block.shape;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.AxisCycle;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;

public abstract class VoxelShape {
    protected final VoxelSet voxels;

    VoxelShape(VoxelSet voxelSet) {
        this.voxels = voxelSet;
    }

    public double min(Direction.Axis axis) {
        return this.m_74844992(axis, this.voxels.min(axis));
    }

    public double max(Direction.Axis axis) {
        return this.m_74844992(axis, this.voxels.max(axis));
    }

    public Box bounds() {
        if (this.isEmpty()) {
            throw new UnsupportedOperationException("No bounds for empty shape.");
        } else {
            return new Box(
                this.min(Direction.Axis.X),
                this.min(Direction.Axis.Y),
                this.min(Direction.Axis.Z),
                this.max(Direction.Axis.X),
                this.max(Direction.Axis.Y),
                this.max(Direction.Axis.Z)
            );
        }
    }

    protected double m_74844992(Direction.Axis axis, int i) {
        if (i < 0) {
            return -Double.MAX_VALUE;
        } else {
            return i > this.voxels.size(axis) ? Double.MAX_VALUE : this.get(axis, i);
        }
    }

    protected double get(Direction.Axis axis, int i) {
        return this.getCoordinates(axis).getDouble(i);
    }

    protected abstract DoubleList getCoordinates(Direction.Axis axis);

    public boolean isEmpty() {
        return this.voxels.isEmpty();
    }

    public VoxelShape move(double d, double e, double f) {
        return this.isEmpty()
            ? VoxelShapes.empty()
            : new ArrayVoxelShape(
                this.voxels,
                new OffsetDoubleList(this.getCoordinates(Direction.Axis.X), d),
                new OffsetDoubleList(this.getCoordinates(Direction.Axis.Y), e),
                new OffsetDoubleList(this.getCoordinates(Direction.Axis.Z), f)
            );
    }

    public VoxelShape optimize() {
        VoxelShape[] voxelShapes = new VoxelShape[]{VoxelShapes.empty()};
        this.forEachBox((d, e, f, g, h, i) -> voxelShapes[0] = VoxelShapes.joinUnoptimized(voxelShapes[0], VoxelShapes.block(d, e, f, g, h, i), BooleanOp.OR));
        return voxelShapes[0];
    }

    @Environment(EnvType.CLIENT)
    public void forEachEdge(VoxelShapes.EdgeConsumer edgeConsumer) {
        this.voxels
            .forEachEdge(
                (i, j, k, l, m, n) -> edgeConsumer.accept(
                    this.get(Direction.Axis.X, i),
                    this.get(Direction.Axis.Y, j),
                    this.get(Direction.Axis.Z, k),
                    this.get(Direction.Axis.X, l),
                    this.get(Direction.Axis.Y, m),
                    this.get(Direction.Axis.Z, n)
                ),
                true
            );
    }

    public void forEachBox(VoxelShapes.EdgeConsumer edgeConsumer) {
        this.voxels
            .forEachBox(
                (i, j, k, l, m, n) -> edgeConsumer.accept(
                    this.get(Direction.Axis.X, i),
                    this.get(Direction.Axis.Y, j),
                    this.get(Direction.Axis.Z, k),
                    this.get(Direction.Axis.X, l),
                    this.get(Direction.Axis.Y, m),
                    this.get(Direction.Axis.Z, n)
                ),
                true
            );
    }

    public List<Box> getBoundingBoxes() {
        List<Box> list = Lists.newArrayList();
        this.forEachBox((d, e, f, g, h, i) -> list.add(new Box(d, e, f, g, h, i)));
        return list;
    }

    @Environment(EnvType.CLIENT)
    public double getStartingCoord(Direction.Axis axis, double d, double e) {
        Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        int i = this.getCoordIndex(axis2, d);
        int j = this.getCoordIndex(axis3, e);
        return this.m_74844992(axis, this.voxels.getStartingAxisCoord(axis, i, j));
    }

    @Environment(EnvType.CLIENT)
    public double getEndingCoord(Direction.Axis axis, double d, double e) {
        Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        int i = this.getCoordIndex(axis2, d);
        int j = this.getCoordIndex(axis3, e);
        return this.m_74844992(axis, this.voxels.getEndingAxisCoord(axis, i, j));
    }

    public int getCoordIndex(Direction.Axis axis, double d) {
        return MathHelper.binarySearch(0, this.voxels.size(axis) + 1, i -> d < this.m_74844992(axis, i)) - 1;
    }

    public boolean inBoundsAndContains(double d, double e, double f) {
        return this.voxels
            .containsWithinBounds(this.getCoordIndex(Direction.Axis.X, d), this.getCoordIndex(Direction.Axis.Y, e), this.getCoordIndex(Direction.Axis.Z, f));
    }

    @Override
    public String toString() {
        return this.isEmpty() ? "EMPTY" : "VoxelShape[" + this.bounds() + "]";
    }
}


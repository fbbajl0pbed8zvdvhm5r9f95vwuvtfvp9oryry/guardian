package net.minecraft.block.shape;

import com.google.common.collect.Lists;
import com.google.common.math.DoubleMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.AxisCycle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockHitResult;

public abstract class VoxelShape {
    protected final VoxelSet voxels;
    @Nullable
    private VoxelShape[] f_09753110;

    VoxelShape(VoxelSet voxelSet) {
        this.voxels = voxelSet;
    }

    public double min(Direction.Axis axis) {
        int i = this.voxels.min(axis);
        return i >= this.voxels.size(axis) ? Double.POSITIVE_INFINITY : this.get(axis, i);
    }

    public double max(Direction.Axis axis) {
        int i = this.voxels.max(axis);
        return i <= 0 ? Double.NEGATIVE_INFINITY : this.get(axis, i);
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
        DoubleList doubleList = this.getCoordinates(Direction.Axis.X);
        DoubleList doubleList2 = this.getCoordinates(Direction.Axis.Y);
        DoubleList doubleList3 = this.getCoordinates(Direction.Axis.Z);
        this.voxels
            .forEachBox(
                (i, j, k, l, m, n) -> edgeConsumer.accept(
                    doubleList.getDouble(i),
                    doubleList2.getDouble(j),
                    doubleList3.getDouble(k),
                    doubleList.getDouble(l),
                    doubleList2.getDouble(m),
                    doubleList3.getDouble(n)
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
        int k = this.voxels.getStartingAxisCoord(axis, i, j);
        return k >= this.voxels.size(axis) ? Double.POSITIVE_INFINITY : this.get(axis, k);
    }

    @Environment(EnvType.CLIENT)
    public double getEndingCoord(Direction.Axis axis, double d, double e) {
        Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
        Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
        int i = this.getCoordIndex(axis2, d);
        int j = this.getCoordIndex(axis3, e);
        int k = this.voxels.getEndingAxisCoord(axis, i, j);
        return k <= 0 ? Double.NEGATIVE_INFINITY : this.get(axis, k);
    }

    protected int getCoordIndex(Direction.Axis axis, double d) {
        return MathHelper.binarySearch(0, this.voxels.size(axis) + 1, i -> {
            if (i < 0) {
                return false;
            } else {
                return i > this.voxels.size(axis) ? true : d < this.get(axis, i);
            }
        }) - 1;
    }

    protected boolean inBoundsAndContains(double d, double e, double f) {
        return this.voxels
            .containsWithinBounds(this.getCoordIndex(Direction.Axis.X, d), this.getCoordIndex(Direction.Axis.Y, e), this.getCoordIndex(Direction.Axis.Z, f));
    }

    @Nullable
    public BlockHitResult raycast(Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos) {
        if (this.isEmpty()) {
            return null;
        }

        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        if (vec3d3.squaredDistanceToOrigin() < 1.0E-7) {
            return null;
        }

        Vec3d vec3d4 = vec3d.add(vec3d3.scale(0.001));
        return this.inBoundsAndContains(vec3d4.x - blockPos.getX(), vec3d4.y - blockPos.getY(), vec3d4.z - blockPos.getZ())
            ? new BlockHitResult(vec3d4, Direction.getNearest(vec3d3.x, vec3d3.y, vec3d3.z).getOpposite(), blockPos, true)
            : Box.clip(this.getBoundingBoxes(), vec3d, vec3d2, blockPos);
    }

    public VoxelShape m_67423623(Direction direction) {
        if (!this.isEmpty() && this != VoxelShapes.block()) {
            if (this.f_09753110 != null) {
                VoxelShape voxelShape = this.f_09753110[direction.ordinal()];
                if (voxelShape != null) {
                    return voxelShape;
                }
            } else {
                this.f_09753110 = new VoxelShape[6];
            }

            VoxelShape voxelShape2 = this.getFaceShape(direction);
            this.f_09753110[direction.ordinal()] = voxelShape2;
            return voxelShape2;
        } else {
            return this;
        }
    }

    private VoxelShape getFaceShape(Direction direction) {
        Direction.Axis axis = direction.getAxis();
        Direction.AxisDirection axisDirection = direction.getAxisDirection();
        DoubleList doubleList = this.getCoordinates(axis);
        if (doubleList.size() == 2
            && DoubleMath.fuzzyEquals(doubleList.getDouble(0), 0.0, 1.0E-7)
            && DoubleMath.fuzzyEquals(doubleList.getDouble(1), 1.0, 1.0E-7)) {
            return this;
        }

        int i = this.getCoordIndex(axis, axisDirection == Direction.AxisDirection.POSITIVE ? 0.9999999 : 1.0E-7);
        return new SliceShape(this, axis, i);
    }

    public double calculateMaxDistance(Direction.Axis axis, Box box, double d) {
        return this.calculateMaxDistance(AxisCycle.of(axis, Direction.Axis.X), box, d);
    }

    protected double calculateMaxDistance(AxisCycle axisCycle, Box box, double d) {
        if (this.isEmpty()) {
            return d;
        }

        if (Math.abs(d) < 1.0E-7) {
            return 0.0;
        }

        AxisCycle axisCycle2 = axisCycle.inverse();
        Direction.Axis axis = axisCycle2.cycle(Direction.Axis.X);
        Direction.Axis axis2 = axisCycle2.cycle(Direction.Axis.Y);
        Direction.Axis axis3 = axisCycle2.cycle(Direction.Axis.Z);
        double e = box.max(axis);
        double f = box.min(axis);
        int i = this.getCoordIndex(axis, f + 1.0E-7);
        int j = this.getCoordIndex(axis, e - 1.0E-7);
        int k = Math.max(0, this.getCoordIndex(axis2, box.min(axis2) + 1.0E-7));
        int l = Math.min(this.voxels.size(axis2), this.getCoordIndex(axis2, box.max(axis2) - 1.0E-7) + 1);
        int m = Math.max(0, this.getCoordIndex(axis3, box.min(axis3) + 1.0E-7));
        int n = Math.min(this.voxels.size(axis3), this.getCoordIndex(axis3, box.max(axis3) - 1.0E-7) + 1);
        int o = this.voxels.size(axis);
        if (d > 0.0) {
            for (int p = j + 1; p < o; p++) {
                for (int q = k; q < l; q++) {
                    for (int r = m; r < n; r++) {
                        if (this.voxels.containsWithinBounds(axisCycle2, p, q, r)) {
                            double g = this.get(axis, p) - e;
                            if (g >= -1.0E-7) {
                                d = Math.min(d, g);
                            }

                            return d;
                        }
                    }
                }
            }
        } else if (d < 0.0) {
            for (int s = i - 1; s >= 0; s--) {
                for (int t = k; t < l; t++) {
                    for (int u = m; u < n; u++) {
                        if (this.voxels.containsWithinBounds(axisCycle2, s, t, u)) {
                            double h = this.get(axis, s + 1) - f;
                            if (h <= 1.0E-7) {
                                d = Math.max(d, h);
                            }

                            return d;
                        }
                    }
                }
            }
        }

        return d;
    }

    @Override
    public String toString() {
        return this.isEmpty() ? "EMPTY" : "VoxelShape[" + this.bounds() + "]";
    }
}


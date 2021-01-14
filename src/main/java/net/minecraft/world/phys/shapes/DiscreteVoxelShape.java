package net.minecraft.world.phys.shapes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.Direction;

public abstract class DiscreteVoxelShape {
    private static final Direction.Axis[] AXIS_VALUES = Direction.Axis.values();
    protected final int xSize;
    protected final int ySize;
    protected final int zSize;

    protected DiscreteVoxelShape(int xSize, int ySize, int zSize) {
        this.xSize = xSize;
        this.ySize = ySize;
        this.zSize = zSize;
    }

    public boolean isFullWide(AxisCycle axis, int x, int y, int z) {
        return this.isFullWide(axis.cycle(x, y, z, Direction.Axis.X), axis.cycle(x, y, z, Direction.Axis.Y), axis.cycle(x, y, z, Direction.Axis.Z));
    }

    public boolean isFullWide(int x, int y, int z) {
        if (x < 0 || y < 0 || z < 0) {
            return false;
        } else {
            return x < this.xSize && y < this.ySize && z < this.zSize ? this.isFull(x, y, z) : false;
        }
    }

    public boolean isFull(AxisCycle rotation, int x, int y, int z) {
        return this.isFull(rotation.cycle(x, y, z, Direction.Axis.X), rotation.cycle(x, y, z, Direction.Axis.Y), rotation.cycle(x, y, z, Direction.Axis.Z));
    }

    public abstract boolean isFull(int x, int y, int z);

    public abstract void setFull(int i, int j, int k, boolean bl, boolean bl2);

    public boolean isEmpty() {
        for (Direction.Axis axis : AXIS_VALUES) {
            if (this.firstFull(axis) >= this.lastFull(axis)) {
                return true;
            }
        }

        return false;
    }

    public abstract int firstFull(Direction.Axis axis);

    public abstract int lastFull(Direction.Axis axis);

    /**
     * gives the index of the last filled part in the column
     */
    @Environment(EnvType.CLIENT)
    public int lastFull(Direction.Axis axis, int y, int z) {
        if (y >= 0 && z >= 0) {
            Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
            Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
            if (y < this.getSize(axis2) && z < this.getSize(axis3)) {
                int i = this.getSize(axis);
                AxisCycle axisCycle = AxisCycle.between(Direction.Axis.X, axis);

                for (int j = i - 1; j >= 0; j--) {
                    if (this.isFull(axisCycle, j, y, z)) {
                        return j + 1;
                    }
                }

                return 0;
            } else {
                return 0;
            }
        } else {
            return 0;
        }
    }

    public int getSize(Direction.Axis axis) {
        return axis.choose(this.xSize, this.ySize, this.zSize);
    }

    public int getXSize() {
        return this.getSize(Direction.Axis.X);
    }

    public int getYSize() {
        return this.getSize(Direction.Axis.Y);
    }

    public int getZSize() {
        return this.getSize(Direction.Axis.Z);
    }

    @Environment(EnvType.CLIENT)
    public void forAllEdges(DiscreteVoxelShape.IntLineConsumer consumer, boolean combine) {
        this.forAllAxisEdges(consumer, AxisCycle.NONE, combine);
        this.forAllAxisEdges(consumer, AxisCycle.FORWARD, combine);
        this.forAllAxisEdges(consumer, AxisCycle.BACKWARD, combine);
    }

    @Environment(EnvType.CLIENT)
    private void forAllAxisEdges(DiscreteVoxelShape.IntLineConsumer lineConsumer, AxisCycle axis, boolean combine) {
        AxisCycle axisCycle = axis.inverse();
        int i = this.getSize(axisCycle.cycle(Direction.Axis.X));
        int j = this.getSize(axisCycle.cycle(Direction.Axis.Y));
        int k = this.getSize(axisCycle.cycle(Direction.Axis.Z));

        for (int l = 0; l <= i; l++) {
            for (int m = 0; m <= j; m++) {
                int n = -1;

                for (int o = 0; o <= k; o++) {
                    int p = 0;
                    int q = 0;

                    for (int r = 0; r <= 1; r++) {
                        for (int s = 0; s <= 1; s++) {
                            if (this.isFullWide(axisCycle, l + r - 1, m + s - 1, o)) {
                                p++;
                                q ^= r ^ s;
                            }
                        }
                    }

                    if (p == 1 || p == 3 || p == 2 && (q & 1) == 0) {
                        if (combine) {
                            if (n == -1) {
                                n = o;
                            }
                        } else {
                            lineConsumer.consume(
                                axisCycle.cycle(l, m, o, Direction.Axis.X),
                                axisCycle.cycle(l, m, o, Direction.Axis.Y),
                                axisCycle.cycle(l, m, o, Direction.Axis.Z),
                                axisCycle.cycle(l, m, o + 1, Direction.Axis.X),
                                axisCycle.cycle(l, m, o + 1, Direction.Axis.Y),
                                axisCycle.cycle(l, m, o + 1, Direction.Axis.Z)
                            );
                        }
                    } else if (n != -1) {
                        lineConsumer.consume(
                            axisCycle.cycle(l, m, n, Direction.Axis.X),
                            axisCycle.cycle(l, m, n, Direction.Axis.Y),
                            axisCycle.cycle(l, m, n, Direction.Axis.Z),
                            axisCycle.cycle(l, m, o, Direction.Axis.X),
                            axisCycle.cycle(l, m, o, Direction.Axis.Y),
                            axisCycle.cycle(l, m, o, Direction.Axis.Z)
                        );
                        n = -1;
                    }
                }
            }
        }
    }

    protected boolean isZStripFull(int i, int j, int k, int l) {
        for (int m = i; m < j; m++) {
            if (!this.isFullWide(k, l, m)) {
                return false;
            }
        }

        return true;
    }

    protected void setZStrip(int i, int j, int k, int l, boolean bl) {
        for (int m = i; m < j; m++) {
            this.setFull(k, l, m, false, bl);
        }
    }

    protected boolean isXZRectangleFull(int i, int j, int k, int l, int m) {
        for (int n = i; n < j; n++) {
            if (!this.isZStripFull(k, l, n, m)) {
                return false;
            }
        }

        return true;
    }

    public void forAllBoxes(DiscreteVoxelShape.IntLineConsumer consumer, boolean combine) {
        DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(this);

        for (int i = 0; i <= this.xSize; i++) {
            for (int j = 0; j <= this.ySize; j++) {
                int k = -1;

                for (int l = 0; l <= this.zSize; l++) {
                    if (discreteVoxelShape.isFullWide(i, j, l)) {
                        if (combine) {
                            if (k == -1) {
                                k = l;
                            }
                        } else {
                            consumer.consume(i, j, l, i + 1, j + 1, l + 1);
                        }
                    } else if (k != -1) {
                        int m = i;
                        int n = i;
                        int o = j;
                        int p = j;
                        discreteVoxelShape.setZStrip(k, l, i, j, false);

                        while (discreteVoxelShape.isZStripFull(k, l, m - 1, o)) {
                            discreteVoxelShape.setZStrip(k, l, m - 1, o, false);
                            m--;
                        }

                        while (discreteVoxelShape.isZStripFull(k, l, n + 1, o)) {
                            discreteVoxelShape.setZStrip(k, l, n + 1, o, false);
                            n++;
                        }

                        while (discreteVoxelShape.isXZRectangleFull(m, n + 1, k, l, o - 1)) {
                            for (int q = m; q <= n; q++) {
                                discreteVoxelShape.setZStrip(k, l, q, o - 1, false);
                            }

                            o--;
                        }

                        while (discreteVoxelShape.isXZRectangleFull(m, n + 1, k, l, p + 1)) {
                            for (int r = m; r <= n; r++) {
                                discreteVoxelShape.setZStrip(k, l, r, p + 1, false);
                            }

                            p++;
                        }

                        consumer.consume(m, o, k, n + 1, p + 1, l);
                        k = -1;
                    }
                }
            }
        }
    }

    public void forAllFaces(DiscreteVoxelShape.IntFaceConsumer faceConsumer) {
        this.forAllAxisFaces(faceConsumer, AxisCycle.NONE);
        this.forAllAxisFaces(faceConsumer, AxisCycle.FORWARD);
        this.forAllAxisFaces(faceConsumer, AxisCycle.BACKWARD);
    }

    private void forAllAxisFaces(DiscreteVoxelShape.IntFaceConsumer faceConsumer, AxisCycle axisRotation) {
        AxisCycle axisCycle = axisRotation.inverse();
        Direction.Axis axis = axisCycle.cycle(Direction.Axis.Z);
        int i = this.getSize(axisCycle.cycle(Direction.Axis.X));
        int j = this.getSize(axisCycle.cycle(Direction.Axis.Y));
        int k = this.getSize(axis);
        Direction direction = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE);
        Direction direction2 = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);

        for (int l = 0; l < i; l++) {
            for (int m = 0; m < j; m++) {
                boolean bl = false;

                for (int n = 0; n <= k; n++) {
                    boolean bl2 = n != k && this.isFull(axisCycle, l, m, n);
                    if (!bl && bl2) {
                        faceConsumer.consume(
                            direction,
                            axisCycle.cycle(l, m, n, Direction.Axis.X),
                            axisCycle.cycle(l, m, n, Direction.Axis.Y),
                            axisCycle.cycle(l, m, n, Direction.Axis.Z)
                        );
                    }

                    if (bl && !bl2) {
                        faceConsumer.consume(
                            direction2,
                            axisCycle.cycle(l, m, n - 1, Direction.Axis.X),
                            axisCycle.cycle(l, m, n - 1, Direction.Axis.Y),
                            axisCycle.cycle(l, m, n - 1, Direction.Axis.Z)
                        );
                    }

                    bl = bl2;
                }
            }
        }
    }

    public interface IntFaceConsumer {
        void consume(Direction direction, int x, int y, int z);
    }

    public interface IntLineConsumer {
        void consume(int x1, int y1, int z1, int x2, int y2, int z2);
    }
}


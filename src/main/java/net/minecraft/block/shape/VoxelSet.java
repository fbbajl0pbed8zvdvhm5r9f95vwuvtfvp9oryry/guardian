package net.minecraft.block.shape;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.math.AxisCycle;
import net.minecraft.util.math.Direction;

public abstract class VoxelSet {
    public static final VoxelSet f_2547146 = new VoxelSet(0, 0, 0) {
        @Override
        public void forEachBox(VoxelSet.EdgeConsumer edgeConsumer, boolean bl) {
        }

        @Override
        public boolean contains(int i, int j, int k) {
            return false;
        }

        @Override
        public boolean set(int i, int j, int k, boolean bl, boolean bl2) {
            throw new IllegalArgumentException();
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public int min(Direction.Axis axis) {
            return 0;
        }

        @Override
        public int max(Direction.Axis axis) {
            return -1;
        }
    };
    private static final Direction.Axis[] AXES = Direction.Axis.values();
    protected final int sizeX;
    protected final int sizeY;
    protected final int sizeZ;

    protected VoxelSet(int i, int j, int k) {
        this.sizeX = i;
        this.sizeY = j;
        this.sizeZ = k;
    }

    public boolean containsWithinBounds(AxisCycle axisCycle, int i, int j, int k) {
        return this.containsWithinBounds(
            axisCycle.cycle(i, j, k, Direction.Axis.X), axisCycle.cycle(i, j, k, Direction.Axis.Y), axisCycle.cycle(i, j, k, Direction.Axis.Z)
        );
    }

    public boolean containsWithinBounds(int i, int j, int k) {
        if (i < 0 || j < 0 || k < 0) {
            return false;
        } else {
            return i < this.sizeX && j < this.sizeY && k < this.sizeZ ? this.contains(i, j, k) : false;
        }
    }

    public boolean contains(AxisCycle axisCycle, int i, int j, int k) {
        return this.contains(axisCycle.cycle(i, j, k, Direction.Axis.X), axisCycle.cycle(i, j, k, Direction.Axis.Y), axisCycle.cycle(i, j, k, Direction.Axis.Z));
    }

    public abstract boolean contains(int i, int j, int k);

    public abstract boolean set(int i, int j, int k, boolean bl, boolean bl2);

    public boolean isEmpty() {
        for (Direction.Axis axis : AXES) {
            if (this.min(axis) >= this.max(axis)) {
                return true;
            }
        }

        return false;
    }

    public abstract int min(Direction.Axis axis);

    public abstract int max(Direction.Axis axis);

    @Environment(EnvType.CLIENT)
    public int getStartingAxisCoord(Direction.Axis axis, int i, int j) {
        int k = this.size(axis);
        if (i >= 0 && j >= 0) {
            Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
            Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
            if (i < this.size(axis2) && j < this.size(axis3)) {
                AxisCycle axisCycle = AxisCycle.of(Direction.Axis.X, axis);

                for (int l = 0; l < k; l++) {
                    if (this.contains(axisCycle, l, i, j)) {
                        return l;
                    }
                }

                return k;
            } else {
                return k;
            }
        } else {
            return k;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getEndingAxisCoord(Direction.Axis axis, int i, int j) {
        if (i >= 0 && j >= 0) {
            Direction.Axis axis2 = AxisCycle.FORWARD.cycle(axis);
            Direction.Axis axis3 = AxisCycle.BACKWARD.cycle(axis);
            if (i < this.size(axis2) && j < this.size(axis3)) {
                int k = this.size(axis);
                AxisCycle axisCycle = AxisCycle.of(Direction.Axis.X, axis);

                for (int l = k - 1; l >= 0; l--) {
                    if (this.contains(axisCycle, l, i, j)) {
                        return l + 1;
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

    public int size(Direction.Axis axis) {
        return axis.choose(this.sizeX, this.sizeY, this.sizeZ);
    }

    public int sizeX() {
        return this.size(Direction.Axis.X);
    }

    public int sizeY() {
        return this.size(Direction.Axis.Y);
    }

    public int sizeZ() {
        return this.size(Direction.Axis.Z);
    }

    public static VoxelSet m_4872058() {
        return f_2547146;
    }

    protected boolean containsWithinBoundsZ(int i, int j, int k, int l) {
        for (int m = i; m < j; m++) {
            if (!this.containsWithinBounds(k, l, m)) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public void forEachEdge(VoxelSet.EdgeConsumer edgeConsumer, boolean bl) {
        this.forEachEdge(edgeConsumer, AxisCycle.NONE, bl);
        this.forEachEdge(edgeConsumer, AxisCycle.FORWARD, bl);
        this.forEachEdge(edgeConsumer, AxisCycle.BACKWARD, bl);
    }

    @Environment(EnvType.CLIENT)
    private void forEachEdge(VoxelSet.EdgeConsumer edgeConsumer, AxisCycle axisCycle, boolean bl) {
        AxisCycle axisCycle2 = axisCycle.inverse();
        int i = this.size(axisCycle2.cycle(Direction.Axis.X));
        int j = this.size(axisCycle2.cycle(Direction.Axis.Y));
        int k = this.size(axisCycle2.cycle(Direction.Axis.Z));

        for (int l = 0; l <= i; l++) {
            for (int m = 0; m <= j; m++) {
                int n = -1;

                for (int o = 0; o <= k; o++) {
                    int p = 0;
                    int q = 0;

                    for (int r = 0; r <= 1; r++) {
                        for (int s = 0; s <= 1; s++) {
                            if (this.containsWithinBounds(axisCycle2, l + r - 1, m + s - 1, o)) {
                                p++;
                                q ^= r ^ s;
                            }
                        }
                    }

                    if (p == 1 || p == 3 || p == 2 && (q & 1) == 0) {
                        if (bl) {
                            if (n == -1) {
                                n = o;
                            }
                        } else {
                            edgeConsumer.consume(
                                axisCycle2.cycle(l, m, o, Direction.Axis.X),
                                axisCycle2.cycle(l, m, o, Direction.Axis.Y),
                                axisCycle2.cycle(l, m, o, Direction.Axis.Z),
                                axisCycle2.cycle(l, m, o + 1, Direction.Axis.X),
                                axisCycle2.cycle(l, m, o + 1, Direction.Axis.Y),
                                axisCycle2.cycle(l, m, o + 1, Direction.Axis.Z)
                            );
                        }
                    } else if (n != -1) {
                        edgeConsumer.consume(
                            axisCycle2.cycle(l, m, n, Direction.Axis.X),
                            axisCycle2.cycle(l, m, n, Direction.Axis.Y),
                            axisCycle2.cycle(l, m, n, Direction.Axis.Z),
                            axisCycle2.cycle(l, m, o, Direction.Axis.X),
                            axisCycle2.cycle(l, m, o, Direction.Axis.Y),
                            axisCycle2.cycle(l, m, o, Direction.Axis.Z)
                        );
                        n = -1;
                    }
                }
            }
        }
    }

    protected void setZ(int i, int j, int k, int l, boolean bl) {
        for (int m = i; m < j; m++) {
            this.set(k, l, m, false, bl);
        }
    }

    protected boolean containsWithinBoundsXZ(int i, int j, int k, int l, int m) {
        for (int n = i; n < j; n++) {
            if (!this.containsWithinBoundsZ(k, l, n, m)) {
                return false;
            }
        }

        return true;
    }

    public void forEachBox(VoxelSet.EdgeConsumer edgeConsumer, boolean bl) {
        VoxelSet voxelSet = new BitSetVoxelSet(this);

        for (int i = 0; i <= this.sizeX; i++) {
            for (int j = 0; j <= this.sizeY; j++) {
                int k = -1;

                for (int l = 0; l <= this.sizeZ; l++) {
                    if (voxelSet.containsWithinBounds(i, j, l)) {
                        if (bl) {
                            if (k == -1) {
                                k = l;
                            }
                        } else {
                            edgeConsumer.consume(i, j, l, i + 1, j + 1, l + 1);
                        }
                    } else if (k != -1) {
                        int m = i;
                        int n = i;
                        int o = j;
                        int p = j;
                        voxelSet.setZ(k, l, i, j, false);

                        while (voxelSet.containsWithinBoundsZ(k, l, m - 1, o)) {
                            voxelSet.setZ(k, l, m - 1, o, false);
                            m--;
                        }

                        while (voxelSet.containsWithinBoundsZ(k, l, n + 1, o)) {
                            voxelSet.setZ(k, l, n + 1, o, false);
                            n++;
                        }

                        while (voxelSet.containsWithinBoundsXZ(m, n + 1, k, l, o - 1)) {
                            for (int q = m; q <= n; q++) {
                                voxelSet.setZ(k, l, q, o - 1, false);
                            }

                            o--;
                        }

                        while (voxelSet.containsWithinBoundsXZ(m, n + 1, k, l, p + 1)) {
                            for (int r = m; r <= n; r++) {
                                voxelSet.setZ(k, l, r, p + 1, false);
                            }

                            p++;
                        }

                        edgeConsumer.consume(m, o, k, n + 1, p + 1, l);
                        k = -1;
                    }
                }
            }
        }
    }

    public void forEachFace(VoxelSet.FaceConsumer faceConsumer) {
        this.forEachDirection(faceConsumer, AxisCycle.NONE);
        this.forEachDirection(faceConsumer, AxisCycle.FORWARD);
        this.forEachDirection(faceConsumer, AxisCycle.BACKWARD);
    }

    private void forEachDirection(VoxelSet.FaceConsumer faceConsumer, AxisCycle axisCycle) {
        AxisCycle axisCycle2 = axisCycle.inverse();
        Direction.Axis axis = axisCycle2.cycle(Direction.Axis.Z);
        int i = this.size(axisCycle2.cycle(Direction.Axis.X));
        int j = this.size(axisCycle2.cycle(Direction.Axis.Y));
        int k = this.size(axis);
        Direction direction = Direction.of(axis, Direction.AxisDirection.NEGATIVE);
        Direction direction2 = Direction.of(axis, Direction.AxisDirection.POSITIVE);

        for (int l = 0; l < i; l++) {
            for (int m = 0; m < j; m++) {
                boolean bl = false;

                for (int n = 0; n <= k; n++) {
                    boolean bl2 = n != k && this.contains(axisCycle2, l, m, n);
                    if (!bl && bl2) {
                        faceConsumer.consume(
                            direction,
                            axisCycle2.cycle(l, m, n, Direction.Axis.X),
                            axisCycle2.cycle(l, m, n, Direction.Axis.Y),
                            axisCycle2.cycle(l, m, n, Direction.Axis.Z)
                        );
                    }

                    if (bl && !bl2) {
                        faceConsumer.consume(
                            direction2,
                            axisCycle2.cycle(l, m, n - 1, Direction.Axis.X),
                            axisCycle2.cycle(l, m, n - 1, Direction.Axis.Y),
                            axisCycle2.cycle(l, m, n - 1, Direction.Axis.Z)
                        );
                    }

                    bl = bl2;
                }
            }
        }
    }

    public interface EdgeConsumer {
        void consume(int i, int j, int k, int l, int m, int n);
    }

    public interface FaceConsumer {
        void consume(Direction direction, int i, int j, int k);
    }
}


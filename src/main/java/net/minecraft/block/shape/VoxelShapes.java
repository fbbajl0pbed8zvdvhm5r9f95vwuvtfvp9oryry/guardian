package net.minecraft.block.shape;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.math.DoubleMath;
import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleLists;
import java.util.Objects;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Utils;
import net.minecraft.util.math.AxisCycle;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.HitResult;

public final class VoxelShapes {
    private static final VoxelShape EMPTY = new VoxelShape(VoxelSet.m_77102847()) {
        @Override
        protected DoubleList getCoordinates(Direction.Axis axis) {
            return DoubleLists.EMPTY_LIST;
        }

        @Override
        public double min(Direction.Axis axis) {
            return Double.MAX_VALUE;
        }

        @Override
        public double max(Direction.Axis axis) {
            return -Double.MAX_VALUE;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public double getStartingCoord(Direction.Axis axis, double d, double e) {
            return Double.MAX_VALUE;
        }

        @Environment(EnvType.CLIENT)
        @Override
        public double getEndingCoord(Direction.Axis axis, double d, double e) {
            return -Double.MAX_VALUE;
        }
    };
    private static final VoxelShape BLOCK = Utils.make(() -> {
        VoxelSet voxelSet = new BitSetVoxelSet(1, 1, 1);
        voxelSet.set(0, 0, 0, true, true);
        return new CubeVoxelShape(voxelSet);
    });

    public static VoxelShape empty() {
        return EMPTY;
    }

    public static VoxelShape block() {
        return BLOCK;
    }

    public static VoxelShape block(double d, double e, double f, double g, double h, double i) {
        return block(new Box(d, e, f, g, h, i));
    }

    public static VoxelShape block(Box box) {
        int i = findBits(box.minX, box.maxX);
        int j = findBits(box.minY, box.maxY);
        int k = findBits(box.minZ, box.maxZ);
        if (i >= 0 && j >= 0 && k >= 0) {
            if (i == 0 && j == 0 && k == 0) {
                return box.contains(0.5, 0.5, 0.5) ? block() : empty();
            }

            int l = 1 << i;
            int m = 1 << j;
            int n = 1 << k;
            int o = (int)Math.round(box.minX * l);
            int p = (int)Math.round(box.maxX * l);
            int q = (int)Math.round(box.minY * m);
            int r = (int)Math.round(box.maxY * m);
            int s = (int)Math.round(box.minZ * n);
            int t = (int)Math.round(box.maxZ * n);
            BitSetVoxelSet bitSetVoxelSet = new BitSetVoxelSet(l, m, n, o, q, s, p, r, t);

            for (long u = o; u < p; u++) {
                for (long v = q; v < r; v++) {
                    for (long w = s; w < t; w++) {
                        bitSetVoxelSet.set((int)u, (int)v, (int)w, false, true);
                    }
                }
            }

            return new CubeVoxelShape(bitSetVoxelSet);
        } else {
            return new ArrayVoxelShape(BLOCK.voxels, new double[]{box.minX, box.maxX}, new double[]{box.minY, box.maxY}, new double[]{box.minZ, box.maxZ});
        }
    }

    private static int findBits(double d, double e) {
        if (!(d < -1.0E-7) && !(e > 1.0000001)) {
            for (int i = 0; i <= 3; i++) {
                double f = d * (1 << i);
                double g = e * (1 << i);
                boolean bl = Math.abs(f - Math.floor(f)) < 1.0E-7;
                boolean bl2 = Math.abs(g - Math.floor(g)) < 1.0E-7;
                if (bl && bl2) {
                    return i;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    protected static long lcm(int i, int j) {
        return (long)i * (j / IntMath.gcd(i, j));
    }

    public static VoxelShape or(VoxelShape voxelShape, VoxelShape voxelShape2) {
        return join(voxelShape, voxelShape2, BooleanOp.OR);
    }

    public static VoxelShape join(VoxelShape voxelShape, VoxelShape voxelShape2, BooleanOp booleanOp) {
        return joinUnoptimized(voxelShape, voxelShape2, booleanOp).optimize();
    }

    public static VoxelShape joinUnoptimized(VoxelShape voxelShape, VoxelShape voxelShape2, BooleanOp booleanOp) {
        if (booleanOp.apply(false, false)) {
            throw new IllegalArgumentException();
        }

        if (voxelShape == voxelShape2) {
            return booleanOp.apply(true, true) ? voxelShape : empty();
        }

        boolean bl = booleanOp.apply(true, false);
        boolean bl2 = booleanOp.apply(false, true);
        if (voxelShape.isEmpty()) {
            return bl2 ? voxelShape2 : empty();
        }

        if (voxelShape2.isEmpty()) {
            return bl ? voxelShape : empty();
        }

        IndexMerger indexMerger = createIndexMerger(1, voxelShape.getCoordinates(Direction.Axis.X), voxelShape2.getCoordinates(Direction.Axis.X), bl, bl2);
        IndexMerger indexMerger2 = createIndexMerger(
            indexMerger.size() - 1, voxelShape.getCoordinates(Direction.Axis.Y), voxelShape2.getCoordinates(Direction.Axis.Y), bl, bl2
        );
        IndexMerger indexMerger3 = createIndexMerger(
            (indexMerger.size() - 1) * (indexMerger2.size() - 1),
            voxelShape.getCoordinates(Direction.Axis.Z),
            voxelShape2.getCoordinates(Direction.Axis.Z),
            bl,
            bl2
        );
        BitSetVoxelSet bitSetVoxelSet = BitSetVoxelSet.join(voxelShape.voxels, voxelShape2.voxels, indexMerger, indexMerger2, indexMerger3, booleanOp);
        return indexMerger instanceof DiscreteCubeMerger && indexMerger2 instanceof DiscreteCubeMerger && indexMerger3 instanceof DiscreteCubeMerger
            ? new CubeVoxelShape(bitSetVoxelSet)
            : new ArrayVoxelShape(bitSetVoxelSet, indexMerger, indexMerger2, indexMerger3);
    }

    public static boolean overlap(VoxelShape voxelShape, VoxelShape voxelShape2, BooleanOp booleanOp) {
        if (booleanOp.apply(false, false)) {
            throw new IllegalArgumentException();
        }

        if (voxelShape == voxelShape2) {
            return booleanOp.apply(true, true);
        }

        if (voxelShape.isEmpty()) {
            return booleanOp.apply(false, !voxelShape2.isEmpty());
        }

        if (voxelShape2.isEmpty()) {
            return booleanOp.apply(!voxelShape.isEmpty(), false);
        }

        boolean bl = booleanOp.apply(true, false);
        boolean bl2 = booleanOp.apply(false, true);

        for (Direction.Axis axis : AxisCycle.AXES) {
            if (voxelShape.max(axis) < voxelShape2.min(axis) - 1.0E-7) {
                return bl || bl2;
            }

            if (voxelShape2.max(axis) < voxelShape.min(axis) - 1.0E-7) {
                return bl || bl2;
            }
        }

        IndexMerger indexMerger = createIndexMerger(1, voxelShape.getCoordinates(Direction.Axis.X), voxelShape2.getCoordinates(Direction.Axis.X), bl, bl2);
        IndexMerger indexMerger2 = createIndexMerger(
            indexMerger.size() - 1, voxelShape.getCoordinates(Direction.Axis.Y), voxelShape2.getCoordinates(Direction.Axis.Y), bl, bl2
        );
        IndexMerger indexMerger3 = createIndexMerger(
            (indexMerger.size() - 1) * (indexMerger2.size() - 1),
            voxelShape.getCoordinates(Direction.Axis.Z),
            voxelShape2.getCoordinates(Direction.Axis.Z),
            bl,
            bl2
        );
        return matchesAnywhere(indexMerger, indexMerger2, indexMerger3, voxelShape.voxels, voxelShape2.voxels, booleanOp);
    }

    private static boolean matchesAnywhere(
        IndexMerger indexMerger, IndexMerger indexMerger2, IndexMerger indexMerger3, VoxelSet voxelSet, VoxelSet voxelSet2, BooleanOp booleanOp
    ) {
        return !indexMerger.forMergedIndexes(
            (i, j, k) -> indexMerger2.forMergedIndexes(
                (kx, l, m) -> indexMerger3.forMergedIndexes(
                    (mx, n, o) -> !booleanOp.apply(voxelSet.containsWithinBounds(i, kx, mx), voxelSet2.containsWithinBounds(j, l, n))
                )
            )
        );
    }

    public static double m_84966497(Direction.Axis axis, Box box, VoxelShape voxelShape, double d) {
        return m_14725303(AxisCycle.of(axis, Direction.Axis.X), box, voxelShape, d);
    }

    private static double m_14725303(AxisCycle axisCycle, Box box, VoxelShape voxelShape, double d) {
        if (voxelShape.isEmpty()) {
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
        int i = voxelShape.getCoordIndex(axis, f + 1.0E-7);
        int j = voxelShape.getCoordIndex(axis, e - 1.0E-7);
        int k = Math.max(0, voxelShape.getCoordIndex(axis2, box.min(axis2) + 1.0E-7));
        int l = Math.min(voxelShape.voxels.size(axis2), voxelShape.getCoordIndex(axis2, box.max(axis2) - 1.0E-7) + 1);
        int m = Math.max(0, voxelShape.getCoordIndex(axis3, box.min(axis3) + 1.0E-7));
        int n = Math.min(voxelShape.voxels.size(axis3), voxelShape.getCoordIndex(axis3, box.max(axis3) - 1.0E-7) + 1);
        int o = voxelShape.voxels.size(axis);
        if (d > 0.0) {
            for (int p = j + 1; p < o; p++) {
                for (int q = k; q < l; q++) {
                    for (int r = m; r < n; r++) {
                        if (voxelShape.voxels.containsWithinBounds(axisCycle2, p, q, r)) {
                            double g = voxelShape.get(axis, p) - e;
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
                        if (voxelShape.voxels.containsWithinBounds(axisCycle2, s, t, u)) {
                            double h = voxelShape.get(axis, s + 1) - f;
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

    @Nullable
    public static HitResult m_78713367(VoxelShape voxelShape, Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos) {
        if (voxelShape.isEmpty()) {
            return null;
        }

        Vec3d vec3d3 = vec3d2.subtract(vec3d);
        if (vec3d3.squaredDistanceToOrigin() < 1.0E-7) {
            return null;
        }

        Vec3d vec3d4 = vec3d.add(vec3d3.scale(0.001));
        Vec3d vec3d5 = vec3d.add(vec3d3.scale(0.001)).subtract(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        return voxelShape.inBoundsAndContains(vec3d5.x, vec3d5.y, vec3d5.z)
            ? new HitResult(vec3d4, Direction.getNearest(vec3d3.x, vec3d3.y, vec3d3.z), blockPos)
            : Box.clip(voxelShape.getBoundingBoxes(), vec3d, vec3d2, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public static boolean isSideCovered(VoxelShape voxelShape, VoxelShape voxelShape2, Direction direction) {
        if (voxelShape == block() && voxelShape2 == block()) {
            return true;
        }

        if (voxelShape2.isEmpty()) {
            return false;
        }

        Direction.Axis axis = direction.getAxis();
        Direction.AxisDirection axisDirection = direction.getAxisDirection();
        VoxelShape voxelShape3 = axisDirection == Direction.AxisDirection.POSITIVE ? voxelShape : voxelShape2;
        VoxelShape voxelShape4 = axisDirection == Direction.AxisDirection.POSITIVE ? voxelShape2 : voxelShape;
        BooleanOp booleanOp = axisDirection == Direction.AxisDirection.POSITIVE ? BooleanOp.ONLY_FIRST : BooleanOp.ONLY_SECOND;
        return DoubleMath.fuzzyEquals(voxelShape3.max(axis), 1.0, 1.0E-7)
            && DoubleMath.fuzzyEquals(voxelShape4.min(axis), 0.0, 1.0E-7)
            && !overlap(new SliceShape(voxelShape3, axis, voxelShape3.voxels.size(axis) - 1), new SliceShape(voxelShape4, axis, 0), booleanOp);
    }

    public static boolean adjacentSidesCoverSquare(VoxelShape voxelShape, VoxelShape voxelShape2, Direction direction) {
        if (voxelShape != block() && voxelShape2 != block()) {
            Direction.Axis axis = direction.getAxis();
            Direction.AxisDirection axisDirection = direction.getAxisDirection();
            VoxelShape voxelShape3 = axisDirection == Direction.AxisDirection.POSITIVE ? voxelShape : voxelShape2;
            VoxelShape voxelShape4 = axisDirection == Direction.AxisDirection.POSITIVE ? voxelShape2 : voxelShape;
            if (!DoubleMath.fuzzyEquals(voxelShape3.max(axis), 1.0, 1.0E-7)) {
                voxelShape3 = empty();
            }

            if (!DoubleMath.fuzzyEquals(voxelShape4.min(axis), 0.0, 1.0E-7)) {
                voxelShape4 = empty();
            }

            return !overlap(
                new SliceShape(block(), axis, 0),
                join(new SliceShape(voxelShape3, axis, voxelShape3.voxels.size(axis) - 1), new SliceShape(voxelShape4, axis, 0), BooleanOp.OR),
                BooleanOp.ONLY_FIRST
            );
        } else {
            return true;
        }
    }

    public static VoxelShape m_34236037(VoxelShape voxelShape, Direction direction) {
        if (!voxelShape.isEmpty() && voxelShape != block()) {
            Direction.Axis axis = direction.getAxis();
            Direction.AxisDirection axisDirection = direction.getAxisDirection();
            DoubleList doubleList = voxelShape.getCoordinates(axis);
            if (doubleList.size() == 2
                && DoubleMath.fuzzyEquals(doubleList.getDouble(0), 0.0, 1.0E-7)
                && DoubleMath.fuzzyEquals(doubleList.getDouble(1), 1.0, 1.0E-7)) {
                return voxelShape;
            }

            int i = voxelShape.getCoordIndex(axis, axisDirection == Direction.AxisDirection.POSITIVE ? 0.9999999 : 1.0E-7);
            return new SliceShape(voxelShape, axis, i);
        } else {
            return voxelShape;
        }
    }

    @VisibleForTesting
    protected static IndexMerger createIndexMerger(int i, DoubleList doubleList, DoubleList doubleList2, boolean bl, boolean bl2) {
        if (doubleList instanceof CubePointRange && doubleList2 instanceof CubePointRange) {
            int j = doubleList.size() - 1;
            int k = doubleList2.size() - 1;
            long l = lcm(j, k);
            if (i * l <= 256L) {
                return new DiscreteCubeMerger(j, k);
            }
        }

        if (doubleList.getDouble(doubleList.size() - 1) < doubleList2.getDouble(0) - 1.0E-7) {
            return new DisjointIndexMerger(doubleList, doubleList2, false);
        }

        if (doubleList2.getDouble(doubleList2.size() - 1) < doubleList.getDouble(0) - 1.0E-7) {
            return new DisjointIndexMerger(doubleList2, doubleList, true);
        }

        if (Objects.equals(doubleList, doubleList2)) {
            if (doubleList instanceof IdentityIndexMerger) {
                return (IndexMerger)doubleList;
            } else {
                return doubleList2 instanceof IdentityIndexMerger ? (IndexMerger)doubleList2 : new IdentityIndexMerger(doubleList);
            }
        } else {
            return new SimpleIndexMerger(doubleList, doubleList2, bl, bl2);
        }
    }

    public interface EdgeConsumer {
        void accept(double d, double e, double f, double g, double h, double i);
    }
}


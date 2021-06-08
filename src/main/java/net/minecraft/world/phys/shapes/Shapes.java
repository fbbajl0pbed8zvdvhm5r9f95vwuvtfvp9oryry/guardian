package net.minecraft.world.phys.shapes;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.math.DoubleMath;
import com.google.common.math.IntMath;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.AxisCycle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class Shapes {
    public static final double EPSILON = 1.0E-7;
    public static final double BIG_EPSILON = 1.0E-6;
    private static final VoxelShape BLOCK = Util.make(() -> {
        DiscreteVoxelShape discreteVoxelShape = new BitSetDiscreteVoxelShape(1, 1, 1);
        discreteVoxelShape.fill(0, 0, 0);
        return new CubeVoxelShape(discreteVoxelShape);
    });
    public static final VoxelShape INFINITY = box(
        Double.NEGATIVE_INFINITY,
        Double.NEGATIVE_INFINITY,
        Double.NEGATIVE_INFINITY,
        Double.POSITIVE_INFINITY,
        Double.POSITIVE_INFINITY,
        Double.POSITIVE_INFINITY
    );
    private static final VoxelShape EMPTY = new ArrayVoxelShape(
        new BitSetDiscreteVoxelShape(0, 0, 0),
        new DoubleArrayList(new double[]{0.0}),
        new DoubleArrayList(new double[]{0.0}),
        new DoubleArrayList(new double[]{0.0})
    );

    public static VoxelShape empty() {
        return EMPTY;
    }

    public static VoxelShape block() {
        return BLOCK;
    }

    public static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
        if (!(x1 > x2) && !(y1 > y2) && !(z1 > z2)) {
            return create(x1, y1, z1, x2, y2, z2);
        } else {
            throw new IllegalArgumentException("The min values need to be smaller or equals to the max values");
        }
    }

    public static VoxelShape create(double d, double e, double f, double g, double h, double i) {
        if (!(g - d < 1.0E-7) && !(h - e < 1.0E-7) && !(i - f < 1.0E-7)) {
            int j = findBits(d, g);
            int k = findBits(e, h);
            int l = findBits(f, i);
            if (j < 0 || k < 0 || l < 0) {
                return new ArrayVoxelShape(
                    BLOCK.shape, DoubleArrayList.wrap(new double[]{d, g}), DoubleArrayList.wrap(new double[]{e, h}), DoubleArrayList.wrap(new double[]{f, i})
                );
            }

            if (j == 0 && k == 0 && l == 0) {
                return block();
            }

            int m = 1 << j;
            int n = 1 << k;
            int o = 1 << l;
            BitSetDiscreteVoxelShape bitSetDiscreteVoxelShape = BitSetDiscreteVoxelShape.withFilledBounds(
                m,
                n,
                o,
                (int)Math.round(d * m),
                (int)Math.round(e * n),
                (int)Math.round(f * o),
                (int)Math.round(g * m),
                (int)Math.round(h * n),
                (int)Math.round(i * o)
            );
            return new CubeVoxelShape(bitSetDiscreteVoxelShape);
        } else {
            return empty();
        }
    }

    public static VoxelShape create(AABB aabb) {
        return create(aabb.minX, aabb.minY, aabb.minZ, aabb.maxX, aabb.maxY, aabb.maxZ);
    }

    @VisibleForTesting
    protected static int findBits(double d, double e) {
        if (!(d < -1.0E-7) && !(e > 1.0000001)) {
            for (int i = 0; i <= 3; i++) {
                int j = 1 << i;
                double f = d * j;
                double g = e * j;
                boolean bl = Math.abs(f - Math.round(f)) < 1.0E-7 * j;
                boolean bl2 = Math.abs(g - Math.round(g)) < 1.0E-7 * j;
                if (bl && bl2) {
                    return i;
                }
            }

            return -1;
        } else {
            return -1;
        }
    }

    protected static long lcm(int aa, int bb) {
        return (long)aa * (bb / IntMath.gcd(aa, bb));
    }

    public static VoxelShape or(VoxelShape shape1, VoxelShape shape2) {
        return join(shape1, shape2, BooleanOp.OR);
    }

    public static VoxelShape or(VoxelShape voxelShape, VoxelShape... voxelShapes) {
        return Arrays.stream(voxelShapes).reduce(voxelShape, Shapes::or);
    }

    public static VoxelShape join(VoxelShape shape1, VoxelShape shape2, BooleanOp function) {
        return joinUnoptimized(shape1, shape2, function).optimize();
    }

    public static VoxelShape joinUnoptimized(VoxelShape shape1, VoxelShape shape2, BooleanOp function) {
        if (function.apply(false, false)) {
            throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException());
        }

        if (shape1 == shape2) {
            return function.apply(true, true) ? shape1 : empty();
        }

        boolean bl = function.apply(true, false);
        boolean bl2 = function.apply(false, true);
        if (shape1.isEmpty()) {
            return bl2 ? shape2 : empty();
        }

        if (shape2.isEmpty()) {
            return bl ? shape1 : empty();
        }

        IndexMerger indexMerger = createIndexMerger(1, shape1.getCoords(Direction.Axis.X), shape2.getCoords(Direction.Axis.X), bl, bl2);
        IndexMerger indexMerger2 = createIndexMerger(indexMerger.size() - 1, shape1.getCoords(Direction.Axis.Y), shape2.getCoords(Direction.Axis.Y), bl, bl2);
        IndexMerger indexMerger3 = createIndexMerger(
            (indexMerger.size() - 1) * (indexMerger2.size() - 1), shape1.getCoords(Direction.Axis.Z), shape2.getCoords(Direction.Axis.Z), bl, bl2
        );
        BitSetDiscreteVoxelShape bitSetDiscreteVoxelShape = BitSetDiscreteVoxelShape.join(
            shape1.shape, shape2.shape, indexMerger, indexMerger2, indexMerger3, function
        );
        return indexMerger instanceof DiscreteCubeMerger && indexMerger2 instanceof DiscreteCubeMerger && indexMerger3 instanceof DiscreteCubeMerger
            ? new CubeVoxelShape(bitSetDiscreteVoxelShape)
            : new ArrayVoxelShape(bitSetDiscreteVoxelShape, indexMerger.getList(), indexMerger2.getList(), indexMerger3.getList());
    }

    public static boolean joinIsNotEmpty(VoxelShape shape1, VoxelShape shape2, BooleanOp function) {
        if (function.apply(false, false)) {
            throw (IllegalArgumentException)Util.pauseInIde(new IllegalArgumentException());
        }

        boolean bl = shape1.isEmpty();
        boolean bl2 = shape2.isEmpty();
        if (!bl && !bl2) {
            if (shape1 == shape2) {
                return function.apply(true, true);
            }

            boolean bl3 = function.apply(true, false);
            boolean bl4 = function.apply(false, true);

            for (Direction.Axis axis : AxisCycle.AXIS_VALUES) {
                if (shape1.max(axis) < shape2.min(axis) - 1.0E-7) {
                    return bl3 || bl4;
                }

                if (shape2.max(axis) < shape1.min(axis) - 1.0E-7) {
                    return bl3 || bl4;
                }
            }

            IndexMerger indexMerger = createIndexMerger(1, shape1.getCoords(Direction.Axis.X), shape2.getCoords(Direction.Axis.X), bl3, bl4);
            IndexMerger indexMerger2 = createIndexMerger(
                indexMerger.size() - 1, shape1.getCoords(Direction.Axis.Y), shape2.getCoords(Direction.Axis.Y), bl3, bl4
            );
            IndexMerger indexMerger3 = createIndexMerger(
                (indexMerger.size() - 1) * (indexMerger2.size() - 1), shape1.getCoords(Direction.Axis.Z), shape2.getCoords(Direction.Axis.Z), bl3, bl4
            );
            return joinIsNotEmpty(indexMerger, indexMerger2, indexMerger3, shape1.shape, shape2.shape, function);
        } else {
            return function.apply(!bl, !bl2);
        }
    }

    private static boolean joinIsNotEmpty(
        IndexMerger indexMerger,
        IndexMerger indexMerger2,
        IndexMerger indexMerger3,
        DiscreteVoxelShape discreteVoxelShape,
        DiscreteVoxelShape discreteVoxelShape2,
        BooleanOp booleanOp
    ) {
        return !indexMerger.forMergedIndexes(
            (i, j, k) -> indexMerger2.forMergedIndexes(
                (kx, l, m) -> indexMerger3.forMergedIndexes(
                    (mx, n, o) -> !booleanOp.apply(discreteVoxelShape.isFullWide(i, kx, mx), discreteVoxelShape2.isFullWide(j, l, n))
                )
            )
        );
    }

    public static double collide(Direction.Axis movementAxis, AABB collisionBox, Stream<VoxelShape> possibleHits, double desiredOffset) {
        Iterator<VoxelShape> iterator = possibleHits.iterator();

        while (iterator.hasNext()) {
            if (Math.abs(desiredOffset) < 1.0E-7) {
                return 0.0;
            }

            desiredOffset = iterator.next().collide(movementAxis, collisionBox, desiredOffset);
        }

        return desiredOffset;
    }

    public static double collide(
        Direction.Axis movementAxis,
        AABB collisionBox,
        LevelReader levelReader,
        double desiredOffset,
        CollisionContext selectionContext,
        Stream<VoxelShape> possibleHits
    ) {
        return collide(collisionBox, levelReader, desiredOffset, selectionContext, AxisCycle.between(movementAxis, Direction.Axis.Z), possibleHits);
    }

    private static double collide(
        AABB collisionBox,
        LevelReader levelReader,
        double desiredOffset,
        CollisionContext selectionContext,
        AxisCycle rotationAxis,
        Stream<VoxelShape> possibleHits
    ) {
        if (collisionBox.getXsize() < 1.0E-6 || collisionBox.getYsize() < 1.0E-6 || collisionBox.getZsize() < 1.0E-6) {
            return desiredOffset;
        }

        if (Math.abs(desiredOffset) < 1.0E-7) {
            return 0.0;
        }

        AxisCycle axisCycle = rotationAxis.inverse();
        Direction.Axis axis = axisCycle.cycle(Direction.Axis.X);
        Direction.Axis axis2 = axisCycle.cycle(Direction.Axis.Y);
        Direction.Axis axis3 = axisCycle.cycle(Direction.Axis.Z);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
        int i = Mth.floor(collisionBox.min(axis) - 1.0E-7) - 1;
        int j = Mth.floor(collisionBox.max(axis) + 1.0E-7) + 1;
        int k = Mth.floor(collisionBox.min(axis2) - 1.0E-7) - 1;
        int l = Mth.floor(collisionBox.max(axis2) + 1.0E-7) + 1;
        double d = collisionBox.min(axis3) - 1.0E-7;
        double e = collisionBox.max(axis3) + 1.0E-7;
        boolean bl = desiredOffset > 0.0;
        int m = bl ? Mth.floor(collisionBox.max(axis3) - 1.0E-7) - 1 : Mth.floor(collisionBox.min(axis3) + 1.0E-7) + 1;
        int n = lastC(desiredOffset, d, e);
        int o = bl ? 1 : -1;

        for (int p = m; bl ? p <= n : p >= n; p += o) {
            for (int q = i; q <= j; q++) {
                for (int r = k; r <= l; r++) {
                    int s = 0;
                    if (q == i || q == j) {
                        s++;
                    }

                    if (r == k || r == l) {
                        s++;
                    }

                    if (p == m || p == n) {
                        s++;
                    }

                    if (s < 3) {
                        mutableBlockPos.set(axisCycle, q, r, p);
                        BlockState blockState = levelReader.getBlockState(mutableBlockPos);
                        if ((s != 1 || blockState.hasLargeCollisionShape()) && (s != 2 || blockState.is(Blocks.MOVING_PISTON))) {
                            desiredOffset = blockState.getCollisionShape(levelReader, mutableBlockPos, selectionContext)
                                .collide(axis3, collisionBox.move(-mutableBlockPos.getX(), -mutableBlockPos.getY(), -mutableBlockPos.getZ()), desiredOffset);
                            if (Math.abs(desiredOffset) < 1.0E-7) {
                                return 0.0;
                            }

                            n = lastC(desiredOffset, d, e);
                        }
                    }
                }
            }
        }

        double[] ds = new double[]{desiredOffset};
        possibleHits.forEach(voxelShape -> ds[0] = voxelShape.collide(axis3, collisionBox, ds[0]));
        return ds[0];
    }

    private static int lastC(double desiredOffset, double min, double max) {
        return desiredOffset > 0.0 ? Mth.floor(max + desiredOffset) + 1 : Mth.floor(min + desiredOffset) - 1;
    }

    public static boolean blockOccudes(VoxelShape shape, VoxelShape adjacentShape, Direction side) {
        if (shape == block() && adjacentShape == block()) {
            return true;
        }

        if (adjacentShape.isEmpty()) {
            return false;
        }

        Direction.Axis axis = side.getAxis();
        Direction.AxisDirection axisDirection = side.getAxisDirection();
        VoxelShape voxelShape = axisDirection == Direction.AxisDirection.POSITIVE ? shape : adjacentShape;
        VoxelShape voxelShape2 = axisDirection == Direction.AxisDirection.POSITIVE ? adjacentShape : shape;
        BooleanOp booleanOp = axisDirection == Direction.AxisDirection.POSITIVE ? BooleanOp.ONLY_FIRST : BooleanOp.ONLY_SECOND;
        return DoubleMath.fuzzyEquals(voxelShape.max(axis), 1.0, 1.0E-7)
            && DoubleMath.fuzzyEquals(voxelShape2.min(axis), 0.0, 1.0E-7)
            && !joinIsNotEmpty(new SliceShape(voxelShape, axis, voxelShape.shape.getSize(axis) - 1), new SliceShape(voxelShape2, axis, 0), booleanOp);
    }

    public static VoxelShape getFaceShape(VoxelShape voxelShape, Direction direction) {
        if (voxelShape == block()) {
            return block();
        }

        Direction.Axis axis = direction.getAxis();
        boolean bl;
        int i;
        if (direction.getAxisDirection() == Direction.AxisDirection.POSITIVE) {
            bl = DoubleMath.fuzzyEquals(voxelShape.max(axis), 1.0, 1.0E-7);
            i = voxelShape.shape.getSize(axis) - 1;
        } else {
            bl = DoubleMath.fuzzyEquals(voxelShape.min(axis), 0.0, 1.0E-7);
            i = 0;
        }

        return !bl ? empty() : new SliceShape(voxelShape, axis, i);
    }

    public static boolean mergedFaceOccludes(VoxelShape shape, VoxelShape adjacentShape, Direction side) {
        if (shape != block() && adjacentShape != block()) {
            Direction.Axis axis = side.getAxis();
            Direction.AxisDirection axisDirection = side.getAxisDirection();
            VoxelShape voxelShape = axisDirection == Direction.AxisDirection.POSITIVE ? shape : adjacentShape;
            VoxelShape voxelShape2 = axisDirection == Direction.AxisDirection.POSITIVE ? adjacentShape : shape;
            if (!DoubleMath.fuzzyEquals(voxelShape.max(axis), 1.0, 1.0E-7)) {
                voxelShape = empty();
            }

            if (!DoubleMath.fuzzyEquals(voxelShape2.min(axis), 0.0, 1.0E-7)) {
                voxelShape2 = empty();
            }

            return !joinIsNotEmpty(
                block(),
                joinUnoptimized(new SliceShape(voxelShape, axis, voxelShape.shape.getSize(axis) - 1), new SliceShape(voxelShape2, axis, 0), BooleanOp.OR),
                BooleanOp.ONLY_FIRST
            );
        } else {
            return true;
        }
    }

    public static boolean faceShapeOccludes(VoxelShape voxelShape1, VoxelShape voxelShape2) {
        if (voxelShape1 == block() || voxelShape2 == block()) {
            return true;
        } else {
            return voxelShape1.isEmpty() && voxelShape2.isEmpty()
                ? false
                : !joinIsNotEmpty(block(), joinUnoptimized(voxelShape1, voxelShape2, BooleanOp.OR), BooleanOp.ONLY_FIRST);
        }
    }

    @VisibleForTesting
    protected static IndexMerger createIndexMerger(int i, DoubleList list1, DoubleList list2, boolean bl, boolean bl2) {
        int j = list1.size() - 1;
        int k = list2.size() - 1;
        if (list1 instanceof CubePointRange && list2 instanceof CubePointRange) {
            long l = lcm(j, k);
            if (i * l <= 256L) {
                return new DiscreteCubeMerger(j, k);
            }
        }

        if (list1.getDouble(j) < list2.getDouble(0) - 1.0E-7) {
            return new NonOverlappingMerger(list1, list2, false);
        } else if (list2.getDouble(k) < list1.getDouble(0) - 1.0E-7) {
            return new NonOverlappingMerger(list2, list1, true);
        } else {
            return j == k && Objects.equals(list1, list2) ? new IdenticalMerger(list1) : new IndirectMerger(list1, list2, bl, bl2);
        }
    }

    public interface DoubleLineConsumer {
        void consume(double d, double e, double f, double g, double h, double i);
    }
}


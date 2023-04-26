package net.minecraft.core;

import com.google.common.collect.AbstractIterator;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.Iterator;
import java.util.Optional;
import java.util.Queue;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.concurrent.Immutable;
import net.minecraft.Util;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.Validate;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;

@Immutable
public class BlockPos extends Vec3i {
    public static final Codec<BlockPos> CODEC;
    private static final Logger LOGGER;
    public static final BlockPos ZERO;
    private static final int PACKED_X_LENGTH;
    private static final int PACKED_Z_LENGTH;
    public static final int PACKED_Y_LENGTH;
    private static final long PACKED_X_MASK;
    private static final long PACKED_Y_MASK;
    private static final long PACKED_Z_MASK;
    private static final int Y_OFFSET = 0;
    private static final int Z_OFFSET;
    private static final int X_OFFSET;

    public BlockPos(int i, int j, int k) {
        super(i, j, k);
    }

    public BlockPos(Vec3i vec3i) {
        this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public static long offset(long l, Direction direction) {
        return offset(l, direction.getStepX(), direction.getStepY(), direction.getStepZ());
    }

    public static long offset(long l, int i, int j, int k) {
        return asLong(getX(l) + i, getY(l) + j, getZ(l) + k);
    }

    public static int getX(long l) {
        return (int)(l << 64 - X_OFFSET - PACKED_X_LENGTH >> 64 - PACKED_X_LENGTH);
    }

    public static int getY(long l) {
        return (int)(l << 64 - PACKED_Y_LENGTH >> 64 - PACKED_Y_LENGTH);
    }

    public static int getZ(long l) {
        return (int)(l << 64 - Z_OFFSET - PACKED_Z_LENGTH >> 64 - PACKED_Z_LENGTH);
    }

    public static BlockPos of(long l) {
        return new BlockPos(getX(l), getY(l), getZ(l));
    }

    public static BlockPos containing(double d, double e, double f) {
        return new BlockPos(Mth.floor(d), Mth.floor(e), Mth.floor(f));
    }

    public static BlockPos containing(Position position) {
        return containing(position.x(), position.y(), position.z());
    }

    public long asLong() {
        return asLong(this.getX(), this.getY(), this.getZ());
    }

    public static long asLong(int i, int j, int k) {
        long l = 0L;
        l |= ((long)i & PACKED_X_MASK) << X_OFFSET;
        l |= ((long)j & PACKED_Y_MASK) << 0;
        l |= ((long)k & PACKED_Z_MASK) << Z_OFFSET;
        return l;
    }

    public static long getFlatIndex(long l) {
        return l & -16L;
    }

    public BlockPos offset(int i, int j, int k) {
        return i == 0 && j == 0 && k == 0 ? this : new BlockPos(this.getX() + i, this.getY() + j, this.getZ() + k);
    }

    public Vec3 getCenter() {
        return Vec3.atCenterOf(this);
    }

    public BlockPos offset(Vec3i vec3i) {
        return this.offset(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public BlockPos subtract(Vec3i vec3i) {
        return this.offset(-vec3i.getX(), -vec3i.getY(), -vec3i.getZ());
    }

    public BlockPos multiply(int i) {
        if (i == 1) {
            return this;
        } else {
            return i == 0 ? ZERO : new BlockPos(this.getX() * i, this.getY() * i, this.getZ() * i);
        }
    }

    public BlockPos above() {
        return this.relative(Direction.UP);
    }

    public BlockPos above(int i) {
        return this.relative(Direction.UP, i);
    }

    public BlockPos below() {
        return this.relative(Direction.DOWN);
    }

    public BlockPos below(int i) {
        return this.relative(Direction.DOWN, i);
    }

    public BlockPos north() {
        return this.relative(Direction.NORTH);
    }

    public BlockPos north(int i) {
        return this.relative(Direction.NORTH, i);
    }

    public BlockPos south() {
        return this.relative(Direction.SOUTH);
    }

    public BlockPos south(int i) {
        return this.relative(Direction.SOUTH, i);
    }

    public BlockPos west() {
        return this.relative(Direction.WEST);
    }

    public BlockPos west(int i) {
        return this.relative(Direction.WEST, i);
    }

    public BlockPos east() {
        return this.relative(Direction.EAST);
    }

    public BlockPos east(int i) {
        return this.relative(Direction.EAST, i);
    }

    public BlockPos relative(Direction direction) {
        return new BlockPos(this.getX() + direction.getStepX(), this.getY() + direction.getStepY(), this.getZ() + direction.getStepZ());
    }

    public BlockPos relative(Direction direction, int i) {
        return i == 0 ? this : new BlockPos(this.getX() + direction.getStepX() * i, this.getY() + direction.getStepY() * i, this.getZ() + direction.getStepZ() * i);
    }

    public BlockPos relative(Direction.Axis axis, int i) {
        if (i == 0) {
            return this;
        } else {
            int j = axis == Direction.Axis.X ? i : 0;
            int k = axis == Direction.Axis.Y ? i : 0;
            int l = axis == Direction.Axis.Z ? i : 0;
            return new BlockPos(this.getX() + j, this.getY() + k, this.getZ() + l);
        }
    }

    public BlockPos rotate(Rotation rotation) {
        switch (rotation) {
            case NONE:
            default:
                return this;
            case CLOCKWISE_90:
                return new BlockPos(-this.getZ(), this.getY(), this.getX());
            case CLOCKWISE_180:
                return new BlockPos(-this.getX(), this.getY(), -this.getZ());
            case COUNTERCLOCKWISE_90:
                return new BlockPos(this.getZ(), this.getY(), -this.getX());
        }
    }

    public BlockPos cross(Vec3i vec3i) {
        return new BlockPos(this.getY() * vec3i.getZ() - this.getZ() * vec3i.getY(), this.getZ() * vec3i.getX() - this.getX() * vec3i.getZ(), this.getX() * vec3i.getY() - this.getY() * vec3i.getX());
    }

    public BlockPos atY(int i) {
        return new BlockPos(this.getX(), i, this.getZ());
    }

    public BlockPos immutable() {
        return this;
    }

    public MutableBlockPos mutable() {
        return new MutableBlockPos(this.getX(), this.getY(), this.getZ());
    }

    public static Iterable<BlockPos> randomInCube(RandomSource randomSource, int i, BlockPos blockPos, int j) {
        return randomBetweenClosed(randomSource, i, blockPos.getX() - j, blockPos.getY() - j, blockPos.getZ() - j, blockPos.getX() + j, blockPos.getY() + j, blockPos.getZ() + j);
    }

    /** @deprecated */
    @Deprecated
    public static Stream<BlockPos> squareOutSouthEast(BlockPos blockPos) {
        return Stream.of(blockPos, blockPos.south(), blockPos.east(), blockPos.south().east());
    }

    public static Iterable<BlockPos> randomBetweenClosed(RandomSource randomSource, int i, int j, int k, int l, int m, int n, int o) {
        int p = m - j + 1;
        int q = n - k + 1;
        int r = o - l + 1;
        return () -> {
            return new AbstractIterator<BlockPos>() {
                final MutableBlockPos nextPos = new MutableBlockPos();
                int counter = i;

                protected BlockPos computeNext() {
                    if (this.counter <= 0) {
                        return (BlockPos)this.endOfData();
                    } else {
                        BlockPos blockPos = this.nextPos.set(j + randomSource.nextInt(k), l + randomSource.nextInt(m), n + randomSource.nextInt(o));
                        --this.counter;
                        return blockPos;
                    }
                }
            };
        };
    }

    public static Iterable<BlockPos> withinManhattan(BlockPos blockPos, int i, int j, int k) {
        int l = i + j + k;
        int m = blockPos.getX();
        int n = blockPos.getY();
        int o = blockPos.getZ();
        return () -> {
            return new AbstractIterator<BlockPos>() {
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int currentDepth;
                private int maxX;
                private int maxY;
                private int x;
                private int y;
                private boolean zMirror;

                protected BlockPos computeNext() {
                    if (this.zMirror) {
                        this.zMirror = false;
                        this.cursor.setZ(i - (this.cursor.getZ() - i));
                        return this.cursor;
                    } else {
                        MutableBlockPos blockPos;
                        for(blockPos = null; blockPos == null; ++this.y) {
                            if (this.y > this.maxY) {
                                ++this.x;
                                if (this.x > this.maxX) {
                                    ++this.currentDepth;
                                    if (this.currentDepth > j) {
                                        return (BlockPos)this.endOfData();
                                    }

                                    this.maxX = Math.min(k, this.currentDepth);
                                    this.x = -this.maxX;
                                }

                                this.maxY = Math.min(l, this.currentDepth - Math.abs(this.x));
                                this.y = -this.maxY;
                            }

                            int ix = this.x;
                            int jx = this.y;
                            int kx = this.currentDepth - Math.abs(ix) - Math.abs(jx);
                            if (kx <= m) {
                                this.zMirror = kx != 0;
                                blockPos = this.cursor.set(n + ix, o + jx, i + kx);
                            }
                        }

                        return blockPos;
                    }
                }
            };
        };
    }

    public static Optional<BlockPos> findClosestMatch(BlockPos blockPos, int i, int j, Predicate<BlockPos> predicate) {
        Iterator var4 = withinManhattan(blockPos, i, j, i).iterator();

        BlockPos blockPos2;
        do {
            if (!var4.hasNext()) {
                return Optional.empty();
            }

            blockPos2 = (BlockPos)var4.next();
        } while(!predicate.test(blockPos2));

        return Optional.of(blockPos2);
    }

    public static Stream<BlockPos> withinManhattanStream(BlockPos blockPos, int i, int j, int k) {
        return StreamSupport.stream(withinManhattan(blockPos, i, j, k).spliterator(), false);
    }

    public static Iterable<BlockPos> betweenClosed(BlockPos blockPos, BlockPos blockPos2) {
        return betweenClosed(Math.min(blockPos.getX(), blockPos2.getX()), Math.min(blockPos.getY(), blockPos2.getY()), Math.min(blockPos.getZ(), blockPos2.getZ()), Math.max(blockPos.getX(), blockPos2.getX()), Math.max(blockPos.getY(), blockPos2.getY()), Math.max(blockPos.getZ(), blockPos2.getZ()));
    }

    public static Stream<BlockPos> betweenClosedStream(BlockPos blockPos, BlockPos blockPos2) {
        return StreamSupport.stream(betweenClosed(blockPos, blockPos2).spliterator(), false);
    }

    public static Stream<BlockPos> betweenClosedStream(BoundingBox boundingBox) {
        return betweenClosedStream(Math.min(boundingBox.minX(), boundingBox.maxX()), Math.min(boundingBox.minY(), boundingBox.maxY()), Math.min(boundingBox.minZ(), boundingBox.maxZ()), Math.max(boundingBox.minX(), boundingBox.maxX()), Math.max(boundingBox.minY(), boundingBox.maxY()), Math.max(boundingBox.minZ(), boundingBox.maxZ()));
    }

    public static Stream<BlockPos> betweenClosedStream(AABB aABB) {
        return betweenClosedStream(Mth.floor(aABB.minX), Mth.floor(aABB.minY), Mth.floor(aABB.minZ), Mth.floor(aABB.maxX), Mth.floor(aABB.maxY), Mth.floor(aABB.maxZ));
    }

    public static Stream<BlockPos> betweenClosedStream(int i, int j, int k, int l, int m, int n) {
        return StreamSupport.stream(betweenClosed(i, j, k, l, m, n).spliterator(), false);
    }

    public static Iterable<BlockPos> betweenClosed(int i, int j, int k, int l, int m, int n) {
        int o = l - i + 1;
        int p = m - j + 1;
        int q = n - k + 1;
        int r = o * p * q;
        return () -> {
            return new AbstractIterator<BlockPos>() {
                private final MutableBlockPos cursor = new MutableBlockPos();
                private int index;

                protected BlockPos computeNext() {
                    if (this.index == i) {
                        return (BlockPos)this.endOfData();
                    } else {
                        int ix = this.index % j;
                        int jx = this.index / j;
                        int kx = jx % k;
                        int lx = jx / k;
                        ++this.index;
                        return this.cursor.set(l + ix, m + kx, n + lx);
                    }
                }
            };
        };
    }

    public static Iterable<MutableBlockPos> spiralAround(BlockPos blockPos, int i, Direction direction, Direction direction2) {
        Validate.validState(direction.getAxis() != direction2.getAxis(), "The two directions cannot be on the same axis");
        return () -> {
            return new AbstractIterator<MutableBlockPos>() {
                private final Direction[] directions = new Direction[]{direction, direction2, direction.getOpposite(), direction2.getOpposite()};
                private final MutableBlockPos cursor = blockPos.mutable().move(direction2);
                private final int legs = 4 * i;
                private int leg = -1;
                private int legSize;
                private int legIndex;
                private int lastX;
                private int lastY;
                private int lastZ;

                {
                    this.lastX = this.cursor.getX();
                    this.lastY = this.cursor.getY();
                    this.lastZ = this.cursor.getZ();
                }

                protected MutableBlockPos computeNext() {
                    this.cursor.set(this.lastX, this.lastY, this.lastZ).move(this.directions[(this.leg + 4) % 4]);
                    this.lastX = this.cursor.getX();
                    this.lastY = this.cursor.getY();
                    this.lastZ = this.cursor.getZ();
                    if (this.legIndex >= this.legSize) {
                        if (this.leg >= this.legs) {
                            return (MutableBlockPos)this.endOfData();
                        }

                        ++this.leg;
                        this.legIndex = 0;
                        this.legSize = this.leg / 2 + 1;
                    }

                    ++this.legIndex;
                    return this.cursor;
                }
            };
        };
    }

    public static int breadthFirstTraversal(BlockPos blockPos, int i, int j, BiConsumer<BlockPos, Consumer<BlockPos>> biConsumer, Predicate<BlockPos> predicate) {
        Queue<Pair<BlockPos, Integer>> queue = new ArrayDeque();
        LongSet longSet = new LongOpenHashSet();
        queue.add(Pair.of(blockPos, 0));
        int k = 0;

        while(!queue.isEmpty()) {
            Pair<BlockPos, Integer> pair = (Pair)queue.poll();
            BlockPos blockPos2 = (BlockPos)pair.getLeft();
            int l = (Integer)pair.getRight();
            long m = blockPos2.asLong();
            if (longSet.add(m) && predicate.test(blockPos2)) {
                ++k;
                if (k >= j) {
                    return k;
                }

                if (l < i) {
                    biConsumer.accept(blockPos2, (blockPosx) -> {
                        queue.add(Pair.of(blockPosx, l + 1));
                    });
                }
            }
        }

        return k;
    }

    static {
        CODEC = Codec.INT_STREAM.comapFlatMap((intStream) -> {
            return Util.fixedSize((IntStream)intStream, 3).map((is) -> {
                return new BlockPos(is[0], is[1], is[2]);
            });
        }, (blockPos) -> {
            return IntStream.of(new int[]{blockPos.getX(), blockPos.getY(), blockPos.getZ()});
        }).stable();
        LOGGER = LogUtils.getLogger();
        ZERO = new BlockPos(0, 0, 0);
        PACKED_X_LENGTH = 1 + Mth.log2(Mth.smallestEncompassingPowerOfTwo(30000000));
        PACKED_Z_LENGTH = PACKED_X_LENGTH;
        PACKED_Y_LENGTH = 64 - PACKED_X_LENGTH - PACKED_Z_LENGTH;
        PACKED_X_MASK = (1L << PACKED_X_LENGTH) - 1L;
        PACKED_Y_MASK = (1L << PACKED_Y_LENGTH) - 1L;
        PACKED_Z_MASK = (1L << PACKED_Z_LENGTH) - 1L;
        Z_OFFSET = PACKED_Y_LENGTH;
        X_OFFSET = PACKED_Y_LENGTH + PACKED_Z_LENGTH;
    }

    public static class MutableBlockPos extends BlockPos {
        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(int i, int j, int k) {
            super(i, j, k);
        }

        public MutableBlockPos(double d, double e, double f) {
            this(Mth.floor(d), Mth.floor(e), Mth.floor(f));
        }

        public BlockPos offset(int i, int j, int k) {
            return super.offset(i, j, k).immutable();
        }

        public BlockPos multiply(int i) {
            return super.multiply(i).immutable();
        }

        public BlockPos relative(Direction direction, int i) {
            return super.relative(direction, i).immutable();
        }

        public BlockPos relative(Direction.Axis axis, int i) {
            return super.relative(axis, i).immutable();
        }

        public BlockPos rotate(Rotation rotation) {
            return super.rotate(rotation).immutable();
        }

        public MutableBlockPos set(int i, int j, int k) {
            this.setX(i);
            this.setY(j);
            this.setZ(k);
            return this;
        }

        public MutableBlockPos set(double d, double e, double f) {
            return this.set(Mth.floor(d), Mth.floor(e), Mth.floor(f));
        }

        public MutableBlockPos set(Vec3i vec3i) {
            return this.set(vec3i.getX(), vec3i.getY(), vec3i.getZ());
        }

        public MutableBlockPos set(long l) {
            return this.set(getX(l), getY(l), getZ(l));
        }

        public MutableBlockPos set(AxisCycle axisCycle, int i, int j, int k) {
            return this.set(axisCycle.cycle(i, j, k, Direction.Axis.X), axisCycle.cycle(i, j, k, Direction.Axis.Y), axisCycle.cycle(i, j, k, Direction.Axis.Z));
        }

        public MutableBlockPos setWithOffset(Vec3i vec3i, Direction direction) {
            return this.set(vec3i.getX() + direction.getStepX(), vec3i.getY() + direction.getStepY(), vec3i.getZ() + direction.getStepZ());
        }

        public MutableBlockPos setWithOffset(Vec3i vec3i, int i, int j, int k) {
            return this.set(vec3i.getX() + i, vec3i.getY() + j, vec3i.getZ() + k);
        }

        public MutableBlockPos setWithOffset(Vec3i vec3i, Vec3i vec3i2) {
            return this.set(vec3i.getX() + vec3i2.getX(), vec3i.getY() + vec3i2.getY(), vec3i.getZ() + vec3i2.getZ());
        }

        public MutableBlockPos move(Direction direction) {
            return this.move(direction, 1);
        }

        public MutableBlockPos move(Direction direction, int i) {
            return this.set(this.getX() + direction.getStepX() * i, this.getY() + direction.getStepY() * i, this.getZ() + direction.getStepZ() * i);
        }

        public MutableBlockPos move(int i, int j, int k) {
            return this.set(this.getX() + i, this.getY() + j, this.getZ() + k);
        }

        public MutableBlockPos move(Vec3i vec3i) {
            return this.set(this.getX() + vec3i.getX(), this.getY() + vec3i.getY(), this.getZ() + vec3i.getZ());
        }

        public MutableBlockPos clamp(Direction.Axis axis, int i, int j) {
            switch (axis) {
                case X:
                    return this.set(Mth.clamp(this.getX(), i, j), this.getY(), this.getZ());
                case Y:
                    return this.set(this.getX(), Mth.clamp(this.getY(), i, j), this.getZ());
                case Z:
                    return this.set(this.getX(), this.getY(), Mth.clamp(this.getZ(), i, j));
                default:
                    throw new IllegalStateException("Unable to clamp axis " + axis);
            }
        }

        public MutableBlockPos setX(int i) {
            super.setX(i);
            return this;
        }

        public MutableBlockPos setY(int i) {
            super.setY(i);
            return this;
        }

        public MutableBlockPos setZ(int i) {
            super.setZ(i);
            return this;
        }

        public BlockPos immutable() {
            return new BlockPos(this);
        }
    }
}


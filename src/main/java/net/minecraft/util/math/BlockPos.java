package net.minecraft.util.math;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Lists;
import java.util.List;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.concurrent.Immutable;
import net.minecraft.block.BlockRotation;
import net.minecraft.entity.Entity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Immutable
public class BlockPos extends Vec3i {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final BlockPos ORIGIN = new BlockPos(0, 0, 0);
    private static final int OFFSET_X = 1 + MathHelper.log2(MathHelper.smallestEncompassingPowerOfTwo(30000000));
    private static final int OFFSET_Z = OFFSET_X;
    private static final int OFFSET_Y = 64 - OFFSET_X - OFFSET_Z;
    private static final long MASK_X = (1L << OFFSET_X) - 1L;
    private static final long MASK_Y = (1L << OFFSET_Y) - 1L;
    private static final long MASK_Z = (1L << OFFSET_Z) - 1L;
    private static final int SIZE_X = OFFSET_Y;
    private static final int SIZE_Y = OFFSET_Y + OFFSET_Z;
    private static final long SECTION_MASK = 15L << SIZE_Y | 15L | 15L << SIZE_X;

    public BlockPos(int i, int j, int k) {
        super(i, j, k);
    }

    public BlockPos(double d, double e, double f) {
        super(d, e, f);
    }

    public BlockPos(Entity entity) {
        this(entity.x, entity.y, entity.z);
    }

    public BlockPos(Vec3d vec3d) {
        this(vec3d.x, vec3d.y, vec3d.z);
    }

    public BlockPos(Vec3i vec3i) {
        this(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public static long blockToSectionPos(long l) {
        return l & ~SECTION_MASK;
    }

    public static long offset(long l, Direction direction) {
        return offset(l, direction.getOffsetX(), direction.getOffsetY(), direction.getOffsetZ());
    }

    public static long offset(long l, int i, int j, int k) {
        return toLong(parseX(l) + i, parseY(l) + j, parseZ(l) + k);
    }

    public static boolean m_78903109(long l) {
        int i = parseY(l);
        return i < 0 || i >= 256;
    }

    public static int parseX(long l) {
        return (int)(l << 64 - SIZE_Y - OFFSET_X >> 64 - OFFSET_X);
    }

    public static int parseY(long l) {
        return (int)(l << 64 - OFFSET_Y >> 64 - OFFSET_Y);
    }

    public static int parseZ(long l) {
        return (int)(l << 64 - SIZE_X - OFFSET_Z >> 64 - OFFSET_Z);
    }

    public static BlockPos fromLong(long l) {
        return new BlockPos(parseX(l), parseY(l), parseZ(l));
    }

    public static long toLong(int i, int j, int k) {
        long l = 0L;
        l |= (i & MASK_X) << SIZE_Y;
        l |= (j & MASK_Y) << 0;
        return l | (k & MASK_Z) << SIZE_X;
    }

    public static long m_75178776(long l) {
        return l & -16L;
    }

    public static long m_09104451(long l) {
        return l & ~(MASK_Y << 0);
    }

    public long toLong() {
        return toLong(this.getX(), this.getY(), this.getZ());
    }

    public BlockPos add(double d, double e, double f) {
        return d == 0.0 && e == 0.0 && f == 0.0 ? this : new BlockPos(this.getX() + d, this.getY() + e, this.getZ() + f);
    }

    public BlockPos add(int i, int j, int k) {
        return i == 0 && j == 0 && k == 0 ? this : new BlockPos(this.getX() + i, this.getY() + j, this.getZ() + k);
    }

    public BlockPos add(Vec3i vec3i) {
        return this.add(vec3i.getX(), vec3i.getY(), vec3i.getZ());
    }

    public BlockPos subtract(Vec3i vec3i) {
        return this.add(-vec3i.getX(), -vec3i.getY(), -vec3i.getZ());
    }

    public BlockPos up() {
        return this.up(1);
    }

    public BlockPos up(int i) {
        return this.offset(Direction.UP, i);
    }

    public BlockPos down() {
        return this.down(1);
    }

    public BlockPos down(int i) {
        return this.offset(Direction.DOWN, i);
    }

    public BlockPos north() {
        return this.north(1);
    }

    public BlockPos north(int i) {
        return this.offset(Direction.NORTH, i);
    }

    public BlockPos south() {
        return this.south(1);
    }

    public BlockPos south(int i) {
        return this.offset(Direction.SOUTH, i);
    }

    public BlockPos west() {
        return this.west(1);
    }

    public BlockPos west(int i) {
        return this.offset(Direction.WEST, i);
    }

    public BlockPos east() {
        return this.east(1);
    }

    public BlockPos east(int i) {
        return this.offset(Direction.EAST, i);
    }

    public BlockPos offset(Direction direction) {
        return this.offset(direction, 1);
    }

    public BlockPos offset(Direction direction, int i) {
        return i == 0
            ? this
            : new BlockPos(this.getX() + direction.getOffsetX() * i, this.getY() + direction.getOffsetY() * i, this.getZ() + direction.getOffsetZ() * i);
    }

    public BlockPos rotate(BlockRotation blockRotation) {
        switch (blockRotation) {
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
        return new BlockPos(
            this.getY() * vec3i.getZ() - this.getZ() * vec3i.getY(),
            this.getZ() * vec3i.getX() - this.getX() * vec3i.getZ(),
            this.getX() * vec3i.getY() - this.getY() * vec3i.getX()
        );
    }

    public BlockPos immutable() {
        return this;
    }

    public static Iterable<BlockPos> iterateRegion(BlockPos blockPos, BlockPos blockPos2) {
        return iterateRegion(
            Math.min(blockPos.getX(), blockPos2.getX()),
            Math.min(blockPos.getY(), blockPos2.getY()),
            Math.min(blockPos.getZ(), blockPos2.getZ()),
            Math.max(blockPos.getX(), blockPos2.getX()),
            Math.max(blockPos.getY(), blockPos2.getY()),
            Math.max(blockPos.getZ(), blockPos2.getZ())
        );
    }

    public static Stream<BlockPos> m_48143730(final int i, final int j, final int k, final int l, final int m, final int n) {
        return StreamSupport.stream(new AbstractSpliterator<BlockPos>((l - i + 1) * (m - j + 1) * (n - k + 1), 64) {
            final BlockPos.C_29205863 f_64187961 = new BlockPos.C_29205863(i, j, k, l, m, n);

            @Override
            public boolean tryAdvance(Consumer<? super BlockPos> consumer) {
                if (this.f_64187961.m_97468855()) {
                    consumer.accept(this.f_64187961.f_26688439);
                    return true;
                } else {
                    return false;
                }
            }
        }, false);
    }

    public static Iterable<BlockPos> iterateRegion(int i, int j, int k, int l, int m, int n) {
        return () -> new AbstractIterator<BlockPos>() {
            final BlockPos.C_29205863 f_04411795 = new BlockPos.C_29205863(i, j, k, l, m, n);

            protected BlockPos computeNext() {
                return this.f_04411795.m_97468855() ? this.f_04411795.f_26688439 : this.endOfData();
            }
        };
    }

    static class C_29205863 {
        private final int f_36756632;
        private final int f_37800407;
        private final int f_53492809;
        private final int f_24212769;
        private final int f_50221177;
        private final int f_40847008;
        private BlockPos.Mutable f_26688439;

        public C_29205863(int i, int j, int k, int l, int m, int n) {
            this.f_36756632 = i;
            this.f_37800407 = j;
            this.f_53492809 = k;
            this.f_24212769 = l;
            this.f_50221177 = m;
            this.f_40847008 = n;
        }

        public boolean m_97468855() {
            if (this.f_26688439 == null) {
                this.f_26688439 = new BlockPos.Mutable(this.f_36756632, this.f_37800407, this.f_53492809);
                return true;
            }

            if (this.f_26688439.posX == this.f_24212769 && this.f_26688439.posY == this.f_50221177 && this.f_26688439.posZ == this.f_40847008) {
                return false;
            }

            if (this.f_26688439.posX < this.f_24212769) {
                this.f_26688439.posX++;
            } else if (this.f_26688439.posY < this.f_50221177) {
                this.f_26688439.posX = this.f_36756632;
                this.f_26688439.posY++;
            } else if (this.f_26688439.posZ < this.f_40847008) {
                this.f_26688439.posX = this.f_36756632;
                this.f_26688439.posY = this.f_37800407;
                this.f_26688439.posZ++;
            }

            return true;
        }
    }

    public static class Mutable extends BlockPos {
        protected int posX;
        protected int posY;
        protected int posZ;

        public Mutable() {
            this(0, 0, 0);
        }

        public Mutable(BlockPos blockPos) {
            this(blockPos.getX(), blockPos.getY(), blockPos.getZ());
        }

        public Mutable(int i, int j, int k) {
            super(0, 0, 0);
            this.posX = i;
            this.posY = j;
            this.posZ = k;
        }

        public Mutable(double d, double e, double f) {
            this(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
        }

        @Override
        public BlockPos add(double d, double e, double f) {
            return super.add(d, e, f).immutable();
        }

        @Override
        public BlockPos add(int i, int j, int k) {
            return super.add(i, j, k).immutable();
        }

        @Override
        public BlockPos offset(Direction direction, int i) {
            return super.offset(direction, i).immutable();
        }

        @Override
        public BlockPos rotate(BlockRotation blockRotation) {
            return super.rotate(blockRotation).immutable();
        }

        @Override
        public int getX() {
            return this.posX;
        }

        @Override
        public int getY() {
            return this.posY;
        }

        @Override
        public int getZ() {
            return this.posZ;
        }

        public BlockPos.Mutable set(int i, int j, int k) {
            this.posX = i;
            this.posY = j;
            this.posZ = k;
            return this;
        }

        public BlockPos.Mutable set(Entity entity) {
            return this.set(entity.x, entity.y, entity.z);
        }

        public BlockPos.Mutable set(double d, double e, double f) {
            return this.set(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
        }

        public BlockPos.Mutable set(Vec3i vec3i) {
            return this.set(vec3i.getX(), vec3i.getY(), vec3i.getZ());
        }

        public BlockPos.Mutable set(long l) {
            return this.set(parseX(l), parseY(l), parseZ(l));
        }

        public BlockPos.Mutable cycle(AxisCycle axisCycle, int i, int j, int k) {
            return this.set(axisCycle.cycle(i, j, k, Direction.Axis.X), axisCycle.cycle(i, j, k, Direction.Axis.Y), axisCycle.cycle(i, j, k, Direction.Axis.Z));
        }

        public BlockPos.Mutable move(Direction direction) {
            return this.move(direction, 1);
        }

        public BlockPos.Mutable move(Direction direction, int i) {
            return this.set(this.posX + direction.getOffsetX() * i, this.posY + direction.getOffsetY() * i, this.posZ + direction.getOffsetZ() * i);
        }

        public BlockPos.Mutable move(int i, int j, int k) {
            return this.set(this.posX + i, this.posY + j, this.posZ + k);
        }

        public void setY(int i) {
            this.posY = i;
        }

        @Override
        public BlockPos immutable() {
            return new BlockPos(this);
        }
    }

    public static final class PooledMutable extends BlockPos.Mutable implements AutoCloseable {
        private boolean released;
        private static final List<BlockPos.PooledMutable> POOL = Lists.newArrayList();

        private PooledMutable(int i, int j, int k) {
            super(i, j, k);
        }

        public static BlockPos.PooledMutable origin() {
            return of(0, 0, 0);
        }

        public static BlockPos.PooledMutable of(Entity entity) {
            return of(entity.x, entity.y, entity.z);
        }

        public static BlockPos.PooledMutable of(double d, double e, double f) {
            return of(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
        }

        public static BlockPos.PooledMutable of(int i, int j, int k) {
            synchronized (POOL) {
                if (!POOL.isEmpty()) {
                    BlockPos.PooledMutable pooledMutable = POOL.remove(POOL.size() - 1);
                    if (pooledMutable != null && pooledMutable.released) {
                        pooledMutable.released = false;
                        pooledMutable.set(i, j, k);
                        return pooledMutable;
                    }
                }
            }

            return new BlockPos.PooledMutable(i, j, k);
        }

        public BlockPos.PooledMutable set(int i, int j, int k) {
            return (BlockPos.PooledMutable)super.set(i, j, k);
        }

        public BlockPos.PooledMutable set(Entity entity) {
            return (BlockPos.PooledMutable)super.set(entity);
        }

        public BlockPos.PooledMutable set(double d, double e, double f) {
            return (BlockPos.PooledMutable)super.set(d, e, f);
        }

        public BlockPos.PooledMutable set(Vec3i vec3i) {
            return (BlockPos.PooledMutable)super.set(vec3i);
        }

        public BlockPos.PooledMutable move(Direction direction) {
            return (BlockPos.PooledMutable)super.move(direction);
        }

        public BlockPos.PooledMutable move(Direction direction, int i) {
            return (BlockPos.PooledMutable)super.move(direction, i);
        }

        public BlockPos.PooledMutable move(int i, int j, int k) {
            return (BlockPos.PooledMutable)super.move(i, j, k);
        }

        @Override
        public void close() {
            synchronized (POOL) {
                if (POOL.size() < 100) {
                    POOL.add(this);
                }

                this.released = true;
            }
        }
    }
}


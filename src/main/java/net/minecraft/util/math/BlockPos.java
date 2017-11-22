package net.minecraft.util.math;

import com.google.common.collect.AbstractIterator;
import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import javax.annotation.concurrent.Immutable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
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
    private static final int SIZE_Y = 0 + OFFSET_Z;
    private static final int SIZE_X = SIZE_Y + OFFSET_Y;
    private static final long MASK_X = (1L << OFFSET_X) - 1L;
    private static final long MASK_Y = (1L << OFFSET_Y) - 1L;
    private static final long MASK_Z = (1L << OFFSET_Z) - 1L;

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

    public long toLong() {
        return (this.getX() & MASK_X) << SIZE_X | (this.getY() & MASK_Y) << SIZE_Y | (this.getZ() & MASK_Z) << 0;
    }

    public static BlockPos fromLong(long l) {
        int i = (int)(l << 64 - SIZE_X - OFFSET_X >> 64 - OFFSET_X);
        int j = (int)(l << 64 - SIZE_Y - OFFSET_Y >> 64 - OFFSET_Y);
        int k = (int)(l << 64 - OFFSET_Z >> 64 - OFFSET_Z);
        return new BlockPos(i, j, k);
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

    public static Iterable<BlockPos> iterateRegion(final int i, final int j, final int k, final int l, final int m, final int n) {
        return new Iterable<BlockPos>() {
            @Override
            public Iterator<BlockPos> iterator() {
                return new AbstractIterator<BlockPos>() {
                    private boolean start = true;
                    private int x;
                    private int y;
                    private int z;

                    protected BlockPos computeNext() {
                        if (this.start) {
                            this.start = false;
                            this.x = i;
                            this.y = j;
                            this.z = k;
                            return new BlockPos(i, j, k);
                        }

                        if (this.x == l && this.y == m && this.z == n) {
                            return this.endOfData();
                        }

                        if (this.x < l) {
                            this.x++;
                        } else if (this.y < m) {
                            this.x = i;
                            this.y++;
                        } else if (this.z < n) {
                            this.x = i;
                            this.y = j;
                            this.z++;
                        }

                        return new BlockPos(this.x, this.y, this.z);
                    }
                };
            }
        };
    }

    public BlockPos immutable() {
        return this;
    }

    public static Iterable<BlockPos.Mutable> iterateRegionMutable(BlockPos blockPos, BlockPos blockPos2) {
        return iterateRegionMutable(
            Math.min(blockPos.getX(), blockPos2.getX()),
            Math.min(blockPos.getY(), blockPos2.getY()),
            Math.min(blockPos.getZ(), blockPos2.getZ()),
            Math.max(blockPos.getX(), blockPos2.getX()),
            Math.max(blockPos.getY(), blockPos2.getY()),
            Math.max(blockPos.getZ(), blockPos2.getZ())
        );
    }

    public static Iterable<BlockPos.Mutable> iterateRegionMutable(final int i, final int j, final int k, final int l, final int m, final int n) {
        return new Iterable<BlockPos.Mutable>() {
            @Override
            public Iterator<BlockPos.Mutable> iterator() {
                return new AbstractIterator<BlockPos.Mutable>() {
                    private BlockPos.Mutable pos;

                    protected BlockPos.Mutable computeNext() {
                        if (this.pos == null) {
                            this.pos = new BlockPos.Mutable(i, j, k);
                            return this.pos;
                        }

                        if (this.pos.posX == l && this.pos.posY == m && this.pos.posZ == n) {
                            return this.endOfData();
                        }

                        if (this.pos.posX < l) {
                            this.pos.posX++;
                        } else if (this.pos.posY < m) {
                            this.pos.posX = i;
                            this.pos.posY++;
                        } else if (this.pos.posZ < n) {
                            this.pos.posX = i;
                            this.pos.posY = j;
                            this.pos.posZ++;
                        }

                        return this.pos;
                    }
                };
            }
        };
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

        @Environment(EnvType.CLIENT)
        public BlockPos.Mutable set(Entity entity) {
            return this.set(entity.x, entity.y, entity.z);
        }

        public BlockPos.Mutable set(double d, double e, double f) {
            return this.set(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
        }

        public BlockPos.Mutable set(Vec3i vec3i) {
            return this.set(vec3i.getX(), vec3i.getY(), vec3i.getZ());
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

        public static BlockPos.PooledMutable of(double d, double e, double f) {
            return of(MathHelper.floor(d), MathHelper.floor(e), MathHelper.floor(f));
        }

        @Environment(EnvType.CLIENT)
        public static BlockPos.PooledMutable of(Vec3i vec3i) {
            return of(vec3i.getX(), vec3i.getY(), vec3i.getZ());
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

        public void release() {
            synchronized (POOL) {
                if (POOL.size() < 100) {
                    POOL.add(this);
                }

                this.released = true;
            }
        }

        public BlockPos.PooledMutable set(int i, int j, int k) {
            if (this.released) {
                BlockPos.LOGGER.error("PooledMutableBlockPosition modified after it was released.", new Throwable());
                this.released = false;
            }

            return (BlockPos.PooledMutable)super.set(i, j, k);
        }

        public BlockPos.PooledMutable set(double d, double e, double f) {
            return (BlockPos.PooledMutable)super.set(d, e, f);
        }

        @Environment(EnvType.CLIENT)
        public BlockPos.PooledMutable set(Entity entity) {
            return (BlockPos.PooledMutable)super.set(entity);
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
            this.release();
        }
    }
}


package net.minecraft.block.pattern;

import com.google.common.base.MoreObjects;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.WorldView;

public class BlockPattern {
    private final Predicate<BlockPointer>[][][] pattern;
    private final int depth;
    private final int width;
    private final int height;

    public BlockPattern(Predicate<BlockPointer>[][][] predicates) {
        this.pattern = predicates;
        this.depth = predicates.length;
        if (this.depth > 0) {
            this.width = predicates[0].length;
            if (this.width > 0) {
                this.height = predicates[0][0].length;
            } else {
                this.height = 0;
            }
        } else {
            this.width = 0;
            this.height = 0;
        }
    }

    public int getDepth() {
        return this.depth;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    @Nullable
    private BlockPattern.Match matches(BlockPos blockPos, Direction direction, Direction direction2, LoadingCache<BlockPos, BlockPointer> loadingCache) {
        for (int i = 0; i < this.height; i++) {
            for (int j = 0; j < this.width; j++) {
                for (int k = 0; k < this.depth; k++) {
                    if (!this.pattern[k][j][i].test(loadingCache.getUnchecked(transform(blockPos, direction, direction2, i, j, k)))) {
                        return null;
                    }
                }
            }
        }

        return new BlockPattern.Match(blockPos, direction, direction2, loadingCache, this.height, this.width, this.depth);
    }

    @Nullable
    public BlockPattern.Match find(WorldView worldView, BlockPos blockPos) {
        LoadingCache<BlockPos, BlockPointer> loadingCache = createBlockCache(worldView, false);
        int i = Math.max(Math.max(this.height, this.width), this.depth);

        for (BlockPos blockPos2 : BlockPos.iterateRegion(blockPos, blockPos.add(i - 1, i - 1, i - 1))) {
            for (Direction direction : Direction.values()) {
                for (Direction direction2 : Direction.values()) {
                    if (direction2 != direction && direction2 != direction.getOpposite()) {
                        BlockPattern.Match match = this.matches(blockPos2, direction, direction2, loadingCache);
                        if (match != null) {
                            return match;
                        }
                    }
                }
            }
        }

        return null;
    }

    public static LoadingCache<BlockPos, BlockPointer> createBlockCache(WorldView worldView, boolean bl) {
        return CacheBuilder.newBuilder().build(new BlockPattern.BlockCacheLoader(worldView, bl));
    }

    protected static BlockPos transform(BlockPos blockPos, Direction direction, Direction direction2, int i, int j, int k) {
        if (direction != direction2 && direction != direction2.getOpposite()) {
            Vec3i vec3i = new Vec3i(direction.getOffsetX(), direction.getOffsetY(), direction.getOffsetZ());
            Vec3i vec3i2 = new Vec3i(direction2.getOffsetX(), direction2.getOffsetY(), direction2.getOffsetZ());
            Vec3i vec3i3 = vec3i.cross(vec3i2);
            return blockPos.add(
                vec3i2.getX() * -j + vec3i3.getX() * i + vec3i.getX() * k,
                vec3i2.getY() * -j + vec3i3.getY() * i + vec3i.getY() * k,
                vec3i2.getZ() * -j + vec3i3.getZ() * i + vec3i.getZ() * k
            );
        } else {
            throw new IllegalArgumentException("Invalid forwards & up combination");
        }
    }

    static class BlockCacheLoader extends CacheLoader<BlockPos, BlockPointer> {
        private final WorldView world;
        private final boolean loadChunks;

        public BlockCacheLoader(WorldView worldView, boolean bl) {
            this.world = worldView;
            this.loadChunks = bl;
        }

        public BlockPointer load(BlockPos blockPos) throws Exception {
            return new BlockPointer(this.world, blockPos, this.loadChunks);
        }
    }

    public static class C_85778958 {
        public final Vec3d f_12520984;
        public final Vec3d f_42209286;
        public final int f_19960204;

        public C_85778958(Vec3d vec3d, Vec3d vec3d2, int i) {
            this.f_12520984 = vec3d;
            this.f_42209286 = vec3d2;
            this.f_19960204 = i;
        }
    }

    public static class Match {
        private final BlockPos topLeftFront;
        private final Direction forward;
        private final Direction up;
        private final LoadingCache<BlockPos, BlockPointer> cache;
        private final int width;
        private final int height;
        private final int depth;

        public Match(BlockPos blockPos, Direction direction, Direction direction2, LoadingCache<BlockPos, BlockPointer> loadingCache, int i, int j, int k) {
            this.topLeftFront = blockPos;
            this.forward = direction;
            this.up = direction2;
            this.cache = loadingCache;
            this.width = i;
            this.height = j;
            this.depth = k;
        }

        public BlockPos getTopLeftFront() {
            return this.topLeftFront;
        }

        public Direction getForward() {
            return this.forward;
        }

        public Direction getUp() {
            return this.up;
        }

        public int getWidth() {
            return this.width;
        }

        public int getHeight() {
            return this.height;
        }

        public BlockPointer getBlock(int i, int j, int k) {
            return this.cache.getUnchecked(BlockPattern.transform(this.topLeftFront, this.getForward(), this.getUp(), i, j, k));
        }

        @Override
        public String toString() {
            return MoreObjects.toStringHelper(this).add("up", this.up).add("forwards", this.forward).add("frontTopLeft", this.topLeftFront).toString();
        }

        public BlockPattern.C_85778958 m_08407431(Direction direction, BlockPos blockPos, double d, Vec3d vec3d, double e) {
            Direction direction2 = this.getForward();
            Direction direction3 = direction2.clockwiseY();
            double f = this.getTopLeftFront().getY() + 1 - d * this.getHeight();
            double g;
            double h;
            if (direction3 == Direction.NORTH) {
                g = blockPos.getX() + 0.5;
                h = this.getTopLeftFront().getZ() + 1 - (1.0 - e) * this.getWidth();
            } else if (direction3 == Direction.SOUTH) {
                g = blockPos.getX() + 0.5;
                h = this.getTopLeftFront().getZ() + (1.0 - e) * this.getWidth();
            } else if (direction3 == Direction.WEST) {
                g = this.getTopLeftFront().getX() + 1 - (1.0 - e) * this.getWidth();
                h = blockPos.getZ() + 0.5;
            } else {
                g = this.getTopLeftFront().getX() + (1.0 - e) * this.getWidth();
                h = blockPos.getZ() + 0.5;
            }

            double o;
            double p;
            if (direction2.getOpposite() == direction) {
                o = vec3d.x;
                p = vec3d.z;
            } else if (direction2.getOpposite() == direction.getOpposite()) {
                o = -vec3d.x;
                p = -vec3d.z;
            } else if (direction2.getOpposite() == direction.clockwiseY()) {
                o = -vec3d.z;
                p = vec3d.x;
            } else {
                o = vec3d.z;
                p = -vec3d.x;
            }

            int w = (direction2.getIdHorizontal() - direction.getOpposite().getIdHorizontal()) * 90;
            return new BlockPattern.C_85778958(new Vec3d(g, f, h), new Vec3d(o, vec3d.y, p), w);
        }
    }
}


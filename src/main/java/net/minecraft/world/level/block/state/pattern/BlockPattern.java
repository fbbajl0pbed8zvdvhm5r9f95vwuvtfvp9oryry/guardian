package net.minecraft.world.level.block.state.pattern;

import com.google.common.base.MoreObjects;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.Iterator;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.Vec3;

public class BlockPattern {
    private final Predicate<BlockInWorld>[][][] pattern;
    private final int depth;
    private final int height;
    private final int width;

    public BlockPattern(Predicate<BlockInWorld>[][][] predicates) {
        this.pattern = predicates;
        this.depth = predicates.length;
        if (this.depth > 0) {
            this.height = predicates[0].length;
            if (this.height > 0) {
                this.width = predicates[0][0].length;
            } else {
                this.width = 0;
            }
        } else {
            this.height = 0;
            this.width = 0;
        }

    }

    public int getDepth() {
        return this.depth;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    @Nullable
    private BlockPatternMatch matches(BlockPos blockPos, Direction direction, Direction direction2, LoadingCache<BlockPos, BlockInWorld> loadingCache) {
        for(int i = 0; i < this.width; ++i) {
            for(int j = 0; j < this.height; ++j) {
                for(int k = 0; k < this.depth; ++k) {
                    if (!this.pattern[k][j][i].test(loadingCache.getUnchecked(translateAndRotate(blockPos, direction, direction2, i, j, k)))) {
                        return null;
                    }
                }
            }
        }

        return new BlockPatternMatch(blockPos, direction, direction2, loadingCache, this.width, this.height, this.depth);
    }

    @Nullable
    public BlockPatternMatch find(LevelReader levelReader, BlockPos blockPos) {
        LoadingCache<BlockPos, BlockInWorld> loadingCache = createLevelCache(levelReader, false);
        int i = Math.max(Math.max(this.width, this.height), this.depth);
        Iterator var5 = BlockPos.betweenClosed(blockPos, blockPos.offset(i - 1, i - 1, i - 1)).iterator();

        while(var5.hasNext()) {
            BlockPos blockPos2 = (BlockPos)var5.next();
            Direction[] var7 = Direction.values();
            int var8 = var7.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                Direction direction = var7[var9];
                Direction[] var11 = Direction.values();
                int var12 = var11.length;

                for(int var13 = 0; var13 < var12; ++var13) {
                    Direction direction2 = var11[var13];
                    if (direction2 != direction && direction2 != direction.getOpposite()) {
                        BlockPatternMatch blockPatternMatch = this.matches(blockPos2, direction, direction2, loadingCache);
                        if (blockPatternMatch != null) {
                            return blockPatternMatch;
                        }
                    }
                }
            }
        }

        return null;
    }

    public static LoadingCache<BlockPos, BlockInWorld> createLevelCache(LevelReader levelReader, boolean bl) {
        return CacheBuilder.newBuilder().build(new BlockCacheLoader(levelReader, bl));
    }

    protected static BlockPos translateAndRotate(BlockPos blockPos, Direction direction, Direction direction2, int i, int j, int k) {
        if (direction != direction2 && direction != direction2.getOpposite()) {
            Vec3i vec3i = new Vec3i(direction.getStepX(), direction.getStepY(), direction.getStepZ());
            Vec3i vec3i2 = new Vec3i(direction2.getStepX(), direction2.getStepY(), direction2.getStepZ());
            Vec3i vec3i3 = vec3i.cross(vec3i2);
            return blockPos.offset(vec3i2.getX() * -j + vec3i3.getX() * i + vec3i.getX() * k, vec3i2.getY() * -j + vec3i3.getY() * i + vec3i.getY() * k, vec3i2.getZ() * -j + vec3i3.getZ() * i + vec3i.getZ() * k);
        } else {
            throw new IllegalArgumentException("Invalid forwards & up combination");
        }
    }

    public static class PortalInfo {
        public final Vec3 pos;
        public final Vec3 speed;
        public final int angle;

        public PortalInfo(Vec3 vec3, Vec3 vec32, int i) {
            this.pos = vec3;
            this.speed = vec32;
            this.angle = i;
        }
    }

    public static class BlockPatternMatch {
        private final BlockPos frontTopLeft;
        private final Direction forwards;
        private final Direction up;
        private final LoadingCache<BlockPos, BlockInWorld> cache;
        private final int width;
        private final int height;
        private final int depth;

        public BlockPatternMatch(BlockPos blockPos, Direction direction, Direction direction2, LoadingCache<BlockPos, BlockInWorld> loadingCache, int i, int j, int k) {
            this.frontTopLeft = blockPos;
            this.forwards = direction;
            this.up = direction2;
            this.cache = loadingCache;
            this.width = i;
            this.height = j;
            this.depth = k;
        }

        public BlockPos getFrontTopLeft() {
            return this.frontTopLeft;
        }

        public Direction getForwards() {
            return this.forwards;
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

        public BlockInWorld getBlock(int i, int j, int k) {
            return (BlockInWorld)this.cache.getUnchecked(BlockPattern.translateAndRotate(this.frontTopLeft, this.getForwards(), this.getUp(), i, j, k));
        }

        public String toString() {
            return MoreObjects.toStringHelper((Object)this).add("up", this.up).add("forwards", this.forwards).add("frontTopLeft", this.frontTopLeft).toString();
        }

        public PortalInfo getPortalOutput(Direction direction, BlockPos blockPos, double d, Vec3 vec3, double e) {
            Direction direction2 = this.getForwards();
            Direction direction3 = direction2.getClockWise();
            double f = (double)(this.getFrontTopLeft().getY() + 1) - d * (double)this.getHeight();
            double m;
            double n;
            if (direction3 == Direction.NORTH) {
                m = (double)blockPos.getX() + 0.5;
                n = (double)(this.getFrontTopLeft().getZ() + 1) - (1.0 - e) * (double)this.getWidth();
            } else if (direction3 == Direction.SOUTH) {
                m = (double)blockPos.getX() + 0.5;
                n = (double)this.getFrontTopLeft().getZ() + (1.0 - e) * (double)this.getWidth();
            } else if (direction3 == Direction.WEST) {
                m = (double)(this.getFrontTopLeft().getX() + 1) - (1.0 - e) * (double)this.getWidth();
                n = (double)blockPos.getZ() + 0.5;
            } else {
                m = (double)this.getFrontTopLeft().getX() + (1.0 - e) * (double)this.getWidth();
                n = (double)blockPos.getZ() + 0.5;
            }

            double s;
            double v;
            if (direction2.getOpposite() == direction) {
                s = vec3.x;
                v = vec3.z;
            } else if (direction2.getOpposite() == direction.getOpposite()) {
                s = -vec3.x;
                v = -vec3.z;
            } else if (direction2.getOpposite() == direction.getClockWise()) {
                s = -vec3.z;
                v = vec3.x;
            } else {
                s = vec3.z;
                v = -vec3.x;
            }

            int w = (direction2.get2DDataValue() - direction.getOpposite().get2DDataValue()) * 90;
            return new PortalInfo(new Vec3(m, f, n), new Vec3(s, vec3.y, v), w);
        }
    }

    static class BlockCacheLoader extends CacheLoader<BlockPos, BlockInWorld> {
        private final LevelReader level;
        private final boolean loadChunks;

        public BlockCacheLoader(LevelReader levelReader, boolean bl) {
            this.level = levelReader;
            this.loadChunks = bl;
        }

        public BlockInWorld load(BlockPos blockPos) throws Exception {
            return new BlockInWorld(this.level, blockPos, this.loadChunks);
        }
    }
}


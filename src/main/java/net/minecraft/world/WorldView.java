package net.minecraft.world;

import com.google.common.collect.Streams;
import java.util.Collections;
import java.util.Set;
import java.util.Spliterators.AbstractSpliterator;
import java.util.function.Consumer;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_2273071;
import net.minecraft.unmapped.C_4589341;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.dimension.Dimension;

public interface WorldView extends BlockBiomeView {
    default boolean isAir(BlockPos blockPos) {
        return this.getBlockState(blockPos).isAir();
    }

    default boolean hasSkyAccessIgnoreLiquids(BlockPos blockPos) {
        if (blockPos.getY() >= this.getSeaLevel()) {
            return this.hasSkyAccess(blockPos);
        }

        BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());
        if (!this.hasSkyAccess(blockPos2)) {
            return false;
        }

        for (BlockPos var4 = blockPos2.down(); var4.getY() > blockPos.getY(); var4 = var4.down()) {
            BlockState blockState = this.getBlockState(var4);
            if (blockState.getOpacity(this, var4) > 0 && !blockState.getMaterial().isLiquid()) {
                return false;
            }
        }

        return true;
    }

    int getLight(BlockPos blockPos, int i);

    @Nullable
    ChunkAccess m_4529093(int i, int j, ChunkStatus chunkStatus, boolean bl);

    @Deprecated
    boolean isChunkLoaded(int i, int j);

    BlockPos getHeight(HeightMap.Type type, BlockPos blockPos);

    int getHeight(HeightMap.Type type, int i, int j);

    default float getBrightness(BlockPos blockPos) {
        return this.getDimension().getBrightnessTable()[this.getRawBrightness(blockPos)];
    }

    int getAmbientDarkness();

    WorldBorder getWorldBorder();

    boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape);

    default int getDirectSignal(BlockPos blockPos, Direction direction) {
        return this.getBlockState(blockPos).getDirectSignal(this, blockPos, direction);
    }

    boolean isClient();

    int getSeaLevel();

    default ChunkAccess m_4254468(BlockPos blockPos) {
        return this.m_0668165(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    default ChunkAccess m_0668165(int i, int j) {
        return this.m_4529093(i, j, ChunkStatus.FULL_CHUNK, true);
    }

    default ChunkAccess m_3079658(int i, int j, ChunkStatus chunkStatus) {
        return this.m_4529093(i, j, chunkStatus, true);
    }

    default ChunkStatus m_0699824() {
        return ChunkStatus.EMPTY;
    }

    default boolean canBuildIn(BlockState blockState, BlockPos blockPos, C_2273071 c_2273071) {
        VoxelShape voxelShape = blockState.m_5027221(this, blockPos, c_2273071);
        return voxelShape.isEmpty() || this.isUnobstructed(null, voxelShape.move(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
    }

    default boolean isUnobstructed(Entity entity) {
        return this.isUnobstructed(entity, VoxelShapes.block(entity.getShape()));
    }

    default boolean m_2361646(Box box) {
        return this.hasNoCollisions(null, box, Collections.emptySet());
    }

    default boolean m_2450148(Entity entity) {
        return this.hasNoCollisions(entity, entity.getShape(), Collections.emptySet());
    }

    default boolean hasNoCollisions(Entity entity, Box box) {
        return this.hasNoCollisions(entity, box, Collections.emptySet());
    }

    default boolean hasNoCollisions(@Nullable Entity entity, Box box, Set<Entity> set) {
        return this.getCollisions(entity, box, set).allMatch(VoxelShape::isEmpty);
    }

    default Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, VoxelShape voxelShape, Set<Entity> set) {
        return Stream.empty();
    }

    default Stream<VoxelShape> getCollisions(@Nullable final Entity entity, Box box, Set<Entity> set) {
        final VoxelShape voxelShape = VoxelShapes.block(box);
        final int i = MathHelper.floor(voxelShape.min(Direction.Axis.X) - 1.0E-7) - 1;
        final int j = MathHelper.floor(voxelShape.max(Direction.Axis.X) + 1.0E-7) + 1;
        final int k = MathHelper.floor(voxelShape.min(Direction.Axis.Y) - 1.0E-7) - 1;
        final int l = MathHelper.floor(voxelShape.max(Direction.Axis.Y) + 1.0E-7) + 1;
        final int m = MathHelper.floor(voxelShape.min(Direction.Axis.Z) - 1.0E-7) - 1;
        final int n = MathHelper.floor(voxelShape.max(Direction.Axis.Z) + 1.0E-7) + 1;
        final C_2273071 c_2273071 = entity == null ? C_2273071.m_3265165() : C_2273071.m_5299361(entity);
        final C_4589341 c_4589341 = new C_4589341(i, k, m, j, l, n);
        final BlockPos.Mutable mutable = new BlockPos.Mutable();
        return Streams.concat(StreamSupport.stream(new AbstractSpliterator<VoxelShape>(Long.MAX_VALUE, 0) {
            boolean f_1799526 = entity == null;

            @Override
            public boolean tryAdvance(Consumer<? super VoxelShape> consumer) {
                if (!this.f_1799526) {
                    this.f_1799526 = true;
                    VoxelShape voxelShapex = WorldView.this.getWorldBorder().m_5270294();
                    boolean bl = VoxelShapes.overlap(voxelShapex, VoxelShapes.block(entity.getShape().contract(1.0E-7)), BooleanOp.AND);
                    boolean bl2 = VoxelShapes.overlap(voxelShapex, VoxelShapes.block(entity.getShape().expand(1.0E-7)), BooleanOp.AND);
                    if (!bl && bl2) {
                        consumer.accept(voxelShapex);
                        return true;
                    }
                }

                while (c_4589341.m_4681456()) {
                    int ix = c_4589341.m_0557017();
                    int jx = c_4589341.m_8887246();
                    int kx = c_4589341.m_9170752();
                    int lx = 0;
                    if (ix == i || ix == j) {
                        lx++;
                    }

                    if (jx == k || jx == l) {
                        lx++;
                    }

                    if (kx == m || kx == n) {
                        lx++;
                    }

                    if (lx < 3) {
                        int mx = ix >> 4;
                        int nx = kx >> 4;
                        ChunkAccess chunkAccess = WorldView.this.m_4529093(mx, nx, WorldView.this.m_0699824(), false);
                        if (chunkAccess != null) {
                            mutable.set(ix, jx, kx);
                            BlockState blockState = chunkAccess.getBlockState(mutable);
                            if ((lx != 1 || blockState.m_7669660()) && (lx != 2 || blockState.getBlock() == Blocks.MOVING_BLOCK)) {
                                VoxelShape voxelShape2 = WorldView.this.getBlockState(mutable).m_5027221(WorldView.this, mutable, c_2273071);
                                VoxelShape voxelShape3 = voxelShape2.move(ix, jx, kx);
                                if (VoxelShapes.overlap(voxelShape, voxelShape3, BooleanOp.AND)) {
                                    consumer.accept(voxelShape3);
                                    return true;
                                }
                            }
                        }
                    }
                }

                return false;
            }
        }, false), this.getEntityCollisions(entity, voxelShape, set));
    }

    default boolean isWater(BlockPos blockPos) {
        return this.getFluidState(blockPos).is(FluidTags.WATER);
    }

    default boolean containsFluid(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        BlockState blockState = this.getBlockState(pooledMutable.set(o, p, q));
                        if (!blockState.getFluidState().isEmpty()) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    default int getRawBrightness(BlockPos blockPos) {
        return this.getBrightness(blockPos, this.getAmbientDarkness());
    }

    default int getBrightness(BlockPos blockPos, int i) {
        return blockPos.getX() >= -30000000 && blockPos.getZ() >= -30000000 && blockPos.getX() < 30000000 && blockPos.getZ() < 30000000
            ? this.getLight(blockPos, i)
            : 15;
    }

    @Deprecated
    default boolean isChunkLoaded(BlockPos blockPos) {
        return this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    @Deprecated
    default boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2) {
        return this.isAreaLoaded(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
    }

    @Deprecated
    default boolean isAreaLoaded(int i, int j, int k, int l, int m, int n) {
        if (m >= 0 && j < 256) {
            i >>= 4;
            k >>= 4;
            l >>= 4;
            n >>= 4;

            for (int o = i; o <= l; o++) {
                for (int p = k; p <= n; p++) {
                    if (!this.isChunkLoaded(o, p)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    Dimension getDimension();
}


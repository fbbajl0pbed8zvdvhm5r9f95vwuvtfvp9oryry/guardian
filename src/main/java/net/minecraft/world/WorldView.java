package net.minecraft.world;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.block.shape.BitSetVoxelSet;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.IntVoxelShape;
import net.minecraft.block.shape.VoxelSet;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.gen.structure.StructureBox;

public interface WorldView extends BlockView {
    boolean isAir(BlockPos blockPos);

    Biome getBiome(BlockPos blockPos);

    int getLight(LightType lightType, BlockPos blockPos);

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

    boolean isChunkLoaded(int i, int j, boolean bl);

    boolean hasSkyAccess(BlockPos blockPos);

    default BlockPos getHeight(HeightMap.Type type, BlockPos blockPos) {
        return new BlockPos(blockPos.getX(), this.getHeight(type, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
    }

    int getHeight(HeightMap.Type type, int i, int j);

    default float getBrightness(BlockPos blockPos) {
        return this.getDimension().getBrightnessTable()[this.getRawBrightness(blockPos)];
    }

    @Nullable
    default PlayerEntity getNearestPlayer(Entity entity, double d) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d, false);
    }

    @Nullable
    default PlayerEntity getNearestNonCreativePlayer(Entity entity, double d) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d, true);
    }

    @Nullable
    default PlayerEntity getNearestPlayer(double d, double e, double f, double g, boolean bl) {
        java.util.function.Predicate<Entity> predicate = bl ? EntityFilter.NOT_SPECTATOR_NOT_CREATIVE : EntityFilter.NOT_SPECTATOR;
        return this.getNearestPlayer(d, e, f, g, predicate);
    }

    @Nullable
    PlayerEntity getNearestPlayer(double d, double e, double f, double g, java.util.function.Predicate<Entity> predicate);

    int getAmbientDarkness();

    WorldBorder getWorldBorder();

    boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape);

    int getDirectSignal(BlockPos blockPos, Direction direction);

    boolean isClient();

    int getSeaLevel();

    default boolean canBuildIn(BlockState blockState, BlockPos blockPos) {
        VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
        return voxelShape.isEmpty() || this.isUnobstructed(null, voxelShape.move(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
    }

    default boolean isUnobstructed(@Nullable Entity entity, Box box) {
        return this.isUnobstructed(entity, VoxelShapes.block(box));
    }

    default Stream<VoxelShape> getBlockCollisions(VoxelShape voxelShape, VoxelShape voxelShape2, boolean bl) {
        int i = MathHelper.floor(voxelShape.min(Direction.Axis.X)) - 1;
        int j = MathHelper.ceil(voxelShape.max(Direction.Axis.X)) + 1;
        int k = MathHelper.floor(voxelShape.min(Direction.Axis.Y)) - 1;
        int l = MathHelper.ceil(voxelShape.max(Direction.Axis.Y)) + 1;
        int m = MathHelper.floor(voxelShape.min(Direction.Axis.Z)) - 1;
        int n = MathHelper.ceil(voxelShape.max(Direction.Axis.Z)) + 1;
        WorldBorder worldBorder = this.getWorldBorder();
        boolean bl2 = worldBorder.getMinX() < i && j < worldBorder.getMaxX() && worldBorder.getMinZ() < m && n < worldBorder.getMaxZ();
        VoxelSet voxelSet = new BitSetVoxelSet(j - i, l - k, n - m);
        java.util.function.Predicate<VoxelShape> predicate = voxelShape2x -> !voxelShape2x.isEmpty()
            && VoxelShapes.overlap(voxelShape, voxelShape2x, BooleanOp.AND);
        Stream<VoxelShape> stream = StreamSupport.stream(BlockPos.Mutable.iterateRegionMutable(i, k, m, j - 1, l - 1, n - 1).spliterator(), false)
            .map(mutable -> {
                int o = mutable.getX();
                int p = mutable.getY();
                int q = mutable.getZ();
                boolean bl3 = o == i || o == j - 1;
                boolean bl4 = p == k || p == l - 1;
                boolean bl5 = q == m || q == n - 1;
                if ((!bl3 || !bl4) && (!bl4 || !bl5) && (!bl5 || !bl3) && this.isChunkLoaded(mutable)) {
                    VoxelShape voxelShape3;
                    if (bl && !bl2 && !worldBorder.contains(mutable)) {
                        voxelShape3 = VoxelShapes.block();
                    } else {
                        voxelShape3 = this.getBlockState(mutable).getCollisionShape(this, mutable);
                    }

                    VoxelShape voxelShape4 = voxelShape2.move(-o, -p, -q);
                    if (VoxelShapes.overlap(voxelShape4, voxelShape3, BooleanOp.AND)) {
                        return VoxelShapes.empty();
                    } else if (voxelShape3 == VoxelShapes.block()) {
                        voxelSet.set(o - i, p - k, q - m, true, true);
                        return VoxelShapes.empty();
                    } else {
                        return voxelShape3.move(o, p, q);
                    }
                } else {
                    return VoxelShapes.empty();
                }
            })
            .filter(predicate);
        return Stream.concat(stream, Stream.<VoxelShape>generate(() -> new IntVoxelShape(voxelSet, i, k, m)).limit(1L).filter(predicate));
    }

    default Stream<VoxelShape> getCollisions(@Nullable Entity entity, Box box, double d, double e, double f) {
        return this.getCollisions(entity, box, Collections.emptySet(), d, e, f);
    }

    default Stream<VoxelShape> getCollisions(@Nullable Entity entity, Box box, Set<Entity> set, double d, double e, double f) {
        double g = 1.0E-7;
        VoxelShape voxelShape = VoxelShapes.block(box);
        VoxelShape voxelShape2 = VoxelShapes.block(box.moved(d > 0.0 ? -1.0E-7 : 1.0E-7, e > 0.0 ? -1.0E-7 : 1.0E-7, f > 0.0 ? -1.0E-7 : 1.0E-7));
        VoxelShape voxelShape3 = VoxelShapes.joinUnoptimized(VoxelShapes.block(box.expanded(d, e, f).expand(1.0E-7)), voxelShape2, BooleanOp.ONLY_FIRST);
        return this.getCollisions(entity, voxelShape3, voxelShape, set);
    }

    default Stream<VoxelShape> getCollisions(@Nullable Entity entity, Box box) {
        return this.getCollisions(entity, VoxelShapes.block(box), VoxelShapes.empty(), Collections.emptySet());
    }

    default Stream<VoxelShape> getCollisions(@Nullable Entity entity, VoxelShape voxelShape, VoxelShape voxelShape2, Set<Entity> set) {
        boolean bl = entity != null && entity.isOutsideWorldBorder();
        boolean bl2 = entity != null && this.collidesWithBorder(entity);
        if (entity != null && bl == bl2) {
            entity.setOutsideWorldBorder(!bl2);
        }

        return this.getBlockCollisions(voxelShape, voxelShape2, bl2);
    }

    default boolean collidesWithBorder(Entity entity) {
        WorldBorder worldBorder = this.getWorldBorder();
        double d = worldBorder.getMinX();
        double e = worldBorder.getMinZ();
        double f = worldBorder.getMaxX();
        double g = worldBorder.getMaxZ();
        if (entity.isOutsideWorldBorder()) {
            d++;
            e++;
            f--;
            g--;
        } else {
            d--;
            e--;
            f++;
            g++;
        }

        return entity.x > d && entity.x < f && entity.z > e && entity.z < g;
    }

    default boolean hasNoCollisions(@Nullable Entity entity, Box box, Set<Entity> set) {
        return this.getCollisions(entity, VoxelShapes.block(box), VoxelShapes.empty(), set).allMatch(VoxelShape::isEmpty);
    }

    default boolean hasNoCollisions(@Nullable Entity entity, Box box) {
        return this.hasNoCollisions(entity, box, Collections.emptySet());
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
        if (blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() >= 30000000) {
            return 15;
        }

        if (this.getBlockState(blockPos).usesNeighborLight(this, blockPos)) {
            int j = this.getLight(blockPos.up(), i);
            int k = this.getLight(blockPos.east(), i);
            int l = this.getLight(blockPos.west(), i);
            int m = this.getLight(blockPos.south(), i);
            int n = this.getLight(blockPos.north(), i);
            if (k > j) {
                j = k;
            }

            if (l > j) {
                j = l;
            }

            if (m > j) {
                j = m;
            }

            if (n > j) {
                j = n;
            }

            return j;
        } else {
            return this.getLight(blockPos, i);
        }
    }

    default boolean isChunkLoaded(BlockPos blockPos) {
        return this.isChunkLoaded(blockPos, true);
    }

    default boolean isChunkLoaded(BlockPos blockPos, boolean bl) {
        return this.isChunkLoaded(blockPos.getX() >> 4, blockPos.getZ() >> 4, bl);
    }

    default boolean isAreaLoaded(BlockPos blockPos, int i) {
        return this.isAreaLoaded(blockPos, i, true);
    }

    default boolean isAreaLoaded(BlockPos blockPos, int i, boolean bl) {
        return this.isAreaLoaded(
            blockPos.getX() - i, blockPos.getY() - i, blockPos.getZ() - i, blockPos.getX() + i, blockPos.getY() + i, blockPos.getZ() + i, bl
        );
    }

    default boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2) {
        return this.isAreaLoaded(blockPos, blockPos2, true);
    }

    default boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2, boolean bl) {
        return this.isAreaLoaded(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), bl);
    }

    default boolean isAreaLoaded(StructureBox structureBox) {
        return this.isAreaLoaded(structureBox, true);
    }

    default boolean isAreaLoaded(StructureBox structureBox, boolean bl) {
        return this.isAreaLoaded(structureBox.minX, structureBox.minY, structureBox.minZ, structureBox.maxX, structureBox.maxY, structureBox.maxZ, bl);
    }

    default boolean isAreaLoaded(int i, int j, int k, int l, int m, int n, boolean bl) {
        if (m >= 0 && j < 256) {
            i >>= 4;
            k >>= 4;
            l >>= 4;
            n >>= 4;

            for (int o = i; o <= l; o++) {
                for (int p = k; p <= n; p++) {
                    if (!this.isChunkLoaded(o, p, bl)) {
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


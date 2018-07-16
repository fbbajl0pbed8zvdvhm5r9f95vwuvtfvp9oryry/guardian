package net.minecraft.world;

import java.util.Collections;
import java.util.List;
import java.util.Set;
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

    List<Entity> getEntities(@Nullable Entity entity, Box box);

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

    default VoxelShape getBlockCollisions(VoxelShape voxelShape, VoxelShape voxelShape2, boolean bl, boolean bl2) {
        int i = MathHelper.floor(voxelShape.min(Direction.Axis.X)) - 1;
        int j = MathHelper.ceil(voxelShape.max(Direction.Axis.X)) + 1;
        int k = MathHelper.floor(voxelShape.min(Direction.Axis.Y)) - 1;
        int l = MathHelper.ceil(voxelShape.max(Direction.Axis.Y)) + 1;
        int m = MathHelper.floor(voxelShape.min(Direction.Axis.Z)) - 1;
        int n = MathHelper.ceil(voxelShape.max(Direction.Axis.Z)) + 1;
        WorldBorder worldBorder = this.getWorldBorder();
        VoxelShape voxelShape3 = VoxelShapes.empty();
        VoxelSet voxelSet = new BitSetVoxelSet(j - i, l - k, n - m);

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int o = i; o < j; o++) {
                VoxelShape voxelShape4 = VoxelShapes.empty();

                for (int p = m; p < n; p++) {
                    boolean bl3 = o == i || o == j - 1;
                    boolean bl4 = p == m || p == n - 1;
                    if ((!bl3 || !bl4) && this.isChunkLoaded(pooledMutable.set(o, 64, p))) {
                        VoxelShape voxelShape5 = VoxelShapes.empty();

                        for (int q = k; q < l; q++) {
                            if (!bl3 && !bl4 || q != l - 1) {
                                pooledMutable.set(o, q, p);
                                VoxelShape voxelShape7;
                                if (!worldBorder.contains(pooledMutable) && bl2) {
                                    voxelShape7 = VoxelShapes.block();
                                } else {
                                    voxelShape7 = this.getBlockState(pooledMutable).getCollisionShape(this, pooledMutable);
                                }

                                if (!voxelShape7.isEmpty()) {
                                    if (voxelShape7 == VoxelShapes.block()) {
                                        if (bl) {
                                            VoxelShape voxelShape8 = voxelShape7.move(o, q, p);
                                            if (!VoxelShapes.overlap(voxelShape2, voxelShape8, BooleanOp.AND)
                                                && VoxelShapes.overlap(voxelShape, voxelShape8, BooleanOp.AND)) {
                                                return VoxelShapes.block();
                                            }
                                        } else {
                                            voxelSet.set(o - i, q - k, p - m, true, true);
                                        }
                                    } else {
                                        VoxelShape voxelShape9 = voxelShape7.move(o, q, p);
                                        if (!VoxelShapes.overlap(voxelShape2, voxelShape9, BooleanOp.AND)
                                            && VoxelShapes.overlap(voxelShape, voxelShape9, BooleanOp.AND)) {
                                            if (bl) {
                                                return VoxelShapes.block();
                                            }

                                            voxelShape5 = VoxelShapes.joinUnoptimized(voxelShape5, voxelShape9, BooleanOp.OR);
                                        }
                                    }
                                }
                            }
                        }

                        voxelShape4 = VoxelShapes.joinUnoptimized(voxelShape4, voxelShape5, BooleanOp.OR);
                    }
                }

                voxelShape3 = VoxelShapes.joinUnoptimized(voxelShape3, voxelShape4, BooleanOp.OR);
            }
        }

        if (bl) {
            return VoxelShapes.empty();
        }

        voxelShape3 = voxelShape3.optimize();
        VoxelShape voxelShape10 = new IntVoxelShape(voxelSet, i, k, m);
        return VoxelShapes.joinUnoptimized(voxelShape3, voxelShape10, BooleanOp.OR);
    }

    default VoxelShape getCollisions(@Nullable Entity entity, Box box, double d, double e, double f) {
        return this.getCollisions(entity, box, Collections.emptySet(), d, e, f);
    }

    default VoxelShape getCollisions(@Nullable Entity entity, Box box, Set<Entity> set, double d, double e, double f) {
        double g = 1.0E-7;
        VoxelShape voxelShape = VoxelShapes.block(box);
        VoxelShape voxelShape2 = VoxelShapes.block(box.moved(d > 0.0 ? -1.0E-7 : 1.0E-7, e > 0.0 ? -1.0E-7 : 1.0E-7, f > 0.0 ? -1.0E-7 : 1.0E-7));
        VoxelShape voxelShape3 = VoxelShapes.joinUnoptimized(VoxelShapes.block(box.expanded(d, e, f).expand(1.0E-7)), voxelShape2, BooleanOp.ONLY_FIRST);
        return this.getCollisions(entity, voxelShape3, voxelShape, set, false);
    }

    default VoxelShape getCollisions(@Nullable Entity entity, Box box) {
        return this.getCollisions(entity, VoxelShapes.block(box), VoxelShapes.empty(), Collections.emptySet(), false);
    }

    default VoxelShape getCollisions(@Nullable Entity entity, VoxelShape voxelShape, VoxelShape voxelShape2, Set<Entity> set, boolean bl) {
        boolean bl2 = entity != null && entity.isOutsideWorldBorder();
        boolean bl3 = entity != null && this.collidesWithBorder(entity);
        if (entity != null && bl2 == bl3) {
            entity.setOutsideWorldBorder(!bl3);
        }

        VoxelShape voxelShape3 = this.getBlockCollisions(voxelShape, voxelShape2, bl, bl3);
        if ((!bl || voxelShape3.isEmpty()) && entity != null) {
            return voxelShape.isEmpty()
                ? VoxelShapes.empty()
                : VoxelShapes.joinUnoptimized(voxelShape3, this.m_19803363(entity, voxelShape, bl, set), BooleanOp.OR);
        } else {
            return voxelShape3;
        }
    }

    default VoxelShape m_19803363(@Nullable Entity entity, VoxelShape voxelShape, boolean bl, Set<Entity> set) {
        Box box = voxelShape.bounds();
        List<Entity> list = this.getEntities(entity, box.expand(0.25));
        VoxelShape voxelShape2 = VoxelShapes.empty();

        for (int i = 0; i < list.size(); i++) {
            Entity entity2 = list.get(i);
            if (!set.contains(entity2) && !entity.hasSameVehicle(entity2)) {
                Box box2 = entity2.getCollisionShape();
                if (box2 != null && box2.intersects(box)) {
                    voxelShape2 = VoxelShapes.joinUnoptimized(voxelShape2, VoxelShapes.block(box2), BooleanOp.OR);
                    if (bl) {
                        break;
                    }
                }

                box2 = entity.getCollisionAgainstShape(entity2);
                if (box2 != null && box2.intersects(box)) {
                    voxelShape2 = VoxelShapes.joinUnoptimized(voxelShape2, VoxelShapes.block(box2), BooleanOp.OR);
                    if (bl) {
                        break;
                    }
                }
            }
        }

        return voxelShape2;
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
        return this.getCollisions(entity, VoxelShapes.block(box), VoxelShapes.empty(), set, true).isEmpty();
    }

    default boolean hasNoCollisions(@Nullable Entity entity, Box box) {
        return this.getCollisions(entity, VoxelShapes.block(box), VoxelShapes.empty(), Collections.emptySet(), true).isEmpty();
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


package net.minecraft.world.level;

import com.google.common.collect.Iterables;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface CollisionGetter extends BlockGetter {
    WorldBorder getWorldBorder();

    @Nullable
    BlockGetter getChunkForCollisions(int var1, int var2);

    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return true;
    }

    default boolean isUnobstructed(BlockState blockState, BlockPos blockPos, CollisionContext collisionContext) {
        VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos, collisionContext);
        return voxelShape.isEmpty() || this.isUnobstructed((Entity)null, voxelShape.move((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()));
    }

    default boolean isUnobstructed(Entity entity) {
        return this.isUnobstructed(entity, Shapes.create(entity.getBoundingBox()));
    }

    default boolean noCollision(AABB aABB) {
        return this.noCollision((Entity)null, aABB);
    }

    default boolean noCollision(Entity entity) {
        return this.noCollision(entity, entity.getBoundingBox());
    }

    default boolean noCollision(@Nullable Entity entity, AABB aABB) {
        Iterator var3 = this.getBlockCollisions(entity, aABB).iterator();

        while(var3.hasNext()) {
            VoxelShape voxelShape = (VoxelShape)var3.next();
            if (!voxelShape.isEmpty()) {
                return false;
            }
        }

        if (!this.getEntityCollisions(entity, aABB).isEmpty()) {
            return false;
        } else if (entity == null) {
            return true;
        } else {
            VoxelShape voxelShape2 = this.borderCollision(entity, aABB);
            return voxelShape2 == null || !Shapes.joinIsNotEmpty(voxelShape2, Shapes.create(aABB), BooleanOp.AND);
        }
    }

    default boolean noBlockCollision(@Nullable Entity entity, AABB aABB) {
        Iterator var3 = this.getBlockCollisions(entity, aABB).iterator();

        VoxelShape voxelShape;
        do {
            if (!var3.hasNext()) {
                return true;
            }

            voxelShape = (VoxelShape)var3.next();
        } while(voxelShape.isEmpty());

        return false;
    }

    List<VoxelShape> getEntityCollisions(@Nullable Entity var1, AABB var2);

    default Iterable<VoxelShape> getCollisions(@Nullable Entity entity, AABB aABB) {
        List<VoxelShape> list = this.getEntityCollisions(entity, aABB);
        Iterable<VoxelShape> iterable = this.getBlockCollisions(entity, aABB);
        return list.isEmpty() ? iterable : Iterables.concat(list, iterable);
    }

    default Iterable<VoxelShape> getBlockCollisions(@Nullable Entity entity, AABB aABB) {
        return () -> {
            return new BlockCollisions(this, entity, aABB, false, (mutableBlockPos, voxelShape) -> {
                return voxelShape;
            });
        };
    }

    @Nullable
    private VoxelShape borderCollision(Entity entity, AABB aABB) {
        WorldBorder worldBorder = this.getWorldBorder();
        return worldBorder.isInsideCloseToBorder(entity, aABB) ? worldBorder.getCollisionShape() : null;
    }

    default boolean collidesWithSuffocatingBlock(@Nullable Entity entity, AABB aABB) {
        BlockCollisions<VoxelShape> blockCollisions = new BlockCollisions(this, entity, aABB, true, (mutableBlockPos, voxelShape) -> {
            return voxelShape;
        });

        do {
            if (!blockCollisions.hasNext()) {
                return false;
            }
        } while(((VoxelShape)blockCollisions.next()).isEmpty());

        return true;
    }

    default Optional<BlockPos> findSupportingBlock(Entity entity, AABB aABB) {
        BlockPos blockPos = null;
        double d = Double.MAX_VALUE;
        BlockCollisions<BlockPos> blockCollisions = new BlockCollisions(this, entity, aABB, false, (mutableBlockPos, voxelShape) -> {
            return mutableBlockPos;
        });

        while(true) {
            BlockPos blockPos2;
            double e;
            do {
                if (!blockCollisions.hasNext()) {
                    return Optional.ofNullable(blockPos);
                }

                blockPos2 = (BlockPos)blockCollisions.next();
                e = blockPos2.distToCenterSqr(entity.position());
            } while(!(e < d) && (e != d || blockPos != null && blockPos.compareTo(blockPos2) >= 0));

            blockPos = blockPos2.immutable();
            d = e;
        }
    }

    default Optional<Vec3> findFreePosition(@Nullable Entity entity, VoxelShape voxelShape, Vec3 vec3, double d, double e, double f) {
        if (voxelShape.isEmpty()) {
            return Optional.empty();
        } else {
            AABB aABB = voxelShape.bounds().inflate(d, e, f);
            VoxelShape voxelShape2 = (VoxelShape)StreamSupport.stream(this.getBlockCollisions(entity, aABB).spliterator(), false).filter((voxelShapex) -> {
                return this.getWorldBorder() == null || this.getWorldBorder().isWithinBounds(voxelShapex.bounds());
            }).flatMap((voxelShapex) -> {
                return voxelShapex.toAabbs().stream();
            }).map((aABBx) -> {
                return aABBx.inflate(d / 2.0, e / 2.0, f / 2.0);
            }).map(Shapes::create).reduce(Shapes.empty(), Shapes::or);
            VoxelShape voxelShape3 = Shapes.join(voxelShape, voxelShape2, BooleanOp.ONLY_FIRST);
            return voxelShape3.closestPointTo(vec3);
        }
    }
}


package net.minecraft.world.level;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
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
    BlockGetter getChunkForCollisions(int chunkX, int chunkZ);

    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape shape) {
        return true;
    }

    default boolean isUnobstructed(BlockState state, BlockPos pos, CollisionContext context) {
        VoxelShape voxelShape = state.getCollisionShape(this, pos, context);
        return voxelShape.isEmpty() || this.isUnobstructed(null, voxelShape.move(pos.getX(), pos.getY(), pos.getZ()));
    }

    default boolean isUnobstructed(Entity entity) {
        return this.isUnobstructed(entity, Shapes.create(entity.getBoundingBox()));
    }

    default boolean noCollision(AABB collisionBox) {
        return this.noCollision(null, collisionBox, entity -> true);
    }

    default boolean noCollision(Entity entity) {
        return this.noCollision(entity, entity.getBoundingBox(), entityx -> true);
    }

    default boolean noCollision(Entity entity, AABB collisionBox) {
        return this.noCollision(entity, collisionBox, entityx -> true);
    }

    default boolean noCollision(@Nullable Entity entity, AABB collisionBox, Predicate<Entity> entityPredicate) {
        return this.getCollisions(entity, collisionBox, entityPredicate).allMatch(VoxelShape::isEmpty);
    }

    Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB collisionBox, Predicate<Entity> filter);

    default Stream<VoxelShape> getCollisions(@Nullable Entity entity, AABB collisionBox, Predicate<Entity> filter) {
        return Stream.concat(this.getBlockCollisions(entity, collisionBox), this.getEntityCollisions(entity, collisionBox, filter));
    }

    default Stream<VoxelShape> getBlockCollisions(@Nullable Entity entity, AABB collisionBox) {
        return StreamSupport.stream(new CollisionSpliterator(this, entity, collisionBox), false);
    }

    default boolean hasBlockCollision(@Nullable Entity entity, AABB collisionBox, BiPredicate<BlockState, BlockPos> filter) {
        return !this.getBlockCollisions(entity, collisionBox, filter).allMatch(VoxelShape::isEmpty);
    }

    default Stream<VoxelShape> getBlockCollisions(@Nullable Entity entity, AABB collisionBox, BiPredicate<BlockState, BlockPos> filter) {
        return StreamSupport.stream(new CollisionSpliterator(this, entity, collisionBox, filter), false);
    }

    default Optional<Vec3> findFreePosition(@Nullable Entity entity, VoxelShape shape, Vec3 pos, double x, double y, double z) {
        if (shape.isEmpty()) {
            return Optional.empty();
        }

        AABB aABB = shape.bounds().inflate(x, y, z);
        VoxelShape voxelShape = this.getBlockCollisions(entity, aABB)
            .flatMap(voxelShapex -> voxelShapex.toAabbs().stream())
            .map(aABBx -> aABBx.inflate(x / 2.0, y / 2.0, z / 2.0))
            .map(Shapes::create)
            .reduce(Shapes.empty(), Shapes::or);
        VoxelShape voxelShape2 = Shapes.join(shape, voxelShape, BooleanOp.ONLY_FIRST);
        return voxelShape2.closestPointTo(pos);
    }
}


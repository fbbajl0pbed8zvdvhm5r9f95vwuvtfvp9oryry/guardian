package net.minecraft.world.level;

import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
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

    @Environment(EnvType.CLIENT)
    default boolean noBlockCollision(@Nullable Entity entity, AABB aABB, BiPredicate<BlockState, BlockPos> biPredicate) {
        return this.getBlockCollisions(entity, aABB, biPredicate).allMatch(VoxelShape::isEmpty);
    }

    default Stream<VoxelShape> getBlockCollisions(@Nullable Entity entity, AABB collisionBox, BiPredicate<BlockState, BlockPos> filter) {
        return StreamSupport.stream(new CollisionSpliterator(this, entity, collisionBox, filter), false);
    }
}


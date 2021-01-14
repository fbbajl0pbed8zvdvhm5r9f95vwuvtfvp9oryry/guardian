package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public interface EntityGetter {
    /**
     * Gets all entities within the specified AABB excluding the one passed into it.
     */
    List<Entity> getEntities(@Nullable Entity entity, AABB area, @Nullable Predicate<? super Entity> predicate);

    <T extends Entity> List<T> getEntitiesOfClass(Class<? extends T> clazz, AABB area, @Nullable Predicate<? super T> filter);

    default <T extends Entity> List<T> getLoadedEntitiesOfClass(Class<? extends T> class_, AABB aABB, @Nullable Predicate<? super T> predicate) {
        return this.getEntitiesOfClass(class_, aABB, predicate);
    }

    List<? extends Player> players();

    /**
     * Will get all entities within the specified AABB excluding the one passed into it. Args: entityToExclude, aabb
     */
    default List<Entity> getEntities(@Nullable Entity entity, AABB area) {
        return this.getEntities(entity, area, EntitySelector.NO_SPECTATORS);
    }

    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape shape) {
        if (shape.isEmpty()) {
            return true;
        }

        for (Entity entity2 : this.getEntities(entity, shape.bounds())) {
            if (!entity2.removed
                && entity2.blocksBuilding
                && (entity == null || !entity2.isPassengerOfSameVehicle(entity))
                && Shapes.joinIsNotEmpty(shape, Shapes.create(entity2.getBoundingBox()), BooleanOp.AND)) {
                return false;
            }
        }

        return true;
    }

    default <T extends Entity> List<T> getEntitiesOfClass(Class<? extends T> entityClass, AABB area) {
        return this.getEntitiesOfClass(entityClass, area, EntitySelector.NO_SPECTATORS);
    }

    default <T extends Entity> List<T> getLoadedEntitiesOfClass(Class<? extends T> class_, AABB aABB) {
        return this.getLoadedEntitiesOfClass(class_, aABB, EntitySelector.NO_SPECTATORS);
    }

    default Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB area, Predicate<Entity> filter) {
        if (area.getSize() < 1.0E-7) {
            return Stream.empty();
        }

        AABB aABB = area.inflate(1.0E-7);
        return this.getEntities(
                entity,
                aABB,
                filter.and(
                    entity2 -> entity2.getBoundingBox().intersects(aABB) && (entity == null ? entity2.canBeCollidedWith() : entity.canCollideWith(entity2))
                )
            )
            .stream()
            .map(Entity::getBoundingBox)
            .map(Shapes::create);
    }

    @Nullable
    default Player getNearestPlayer(double x, double y, double z, double distance, @Nullable Predicate<Entity> predicate) {
        double d = -1.0;
        Player player = null;

        for (Player player2 : this.players()) {
            if (predicate == null || predicate.test(player2)) {
                double e = player2.distanceToSqr(x, y, z);
                if ((distance < 0.0 || e < distance * distance) && (d == -1.0 || e < d)) {
                    d = e;
                    player = player2;
                }
            }
        }

        return player;
    }

    @Nullable
    default Player getNearestPlayer(Entity entity, double distance) {
        return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), distance, false);
    }

    @Nullable
    default Player getNearestPlayer(double x, double y, double z, double distance, boolean creativePlayers) {
        Predicate<Entity> predicate = creativePlayers ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS;
        return this.getNearestPlayer(x, y, z, distance, predicate);
    }

    default boolean hasNearbyAlivePlayer(double x, double y, double z, double distance) {
        for (Player player : this.players()) {
            if (EntitySelector.NO_SPECTATORS.test(player) && EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(player)) {
                double d = player.distanceToSqr(x, y, z);
                if (distance < 0.0 || d < distance * distance) {
                    return true;
                }
            }
        }

        return false;
    }

    @Nullable
    default Player getNearestPlayer(TargetingConditions predicate, LivingEntity target) {
        return this.getNearestEntity(this.players(), predicate, target, target.getX(), target.getY(), target.getZ());
    }

    @Nullable
    default Player getNearestPlayer(TargetingConditions predicate, LivingEntity target, double x, double y, double z) {
        return this.getNearestEntity(this.players(), predicate, target, x, y, z);
    }

    @Nullable
    default Player getNearestPlayer(TargetingConditions predicate, double x, double y, double z) {
        return this.getNearestEntity(this.players(), predicate, null, x, y, z);
    }

    @Nullable
    default <T extends LivingEntity> T getNearestEntity(
        Class<? extends T> entityClazz, TargetingConditions conditions, @Nullable LivingEntity target, double x, double y, double z, AABB boundingBox
    ) {
        return this.getNearestEntity(this.getEntitiesOfClass(entityClazz, boundingBox, null), conditions, target, x, y, z);
    }

    @Nullable
    default <T extends LivingEntity> T getNearestLoadedEntity(
        Class<? extends T> class_, TargetingConditions targetingConditions, @Nullable LivingEntity livingEntity, double d, double e, double f, AABB aABB
    ) {
        return this.getNearestEntity(this.getLoadedEntitiesOfClass(class_, aABB, null), targetingConditions, livingEntity, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T getNearestEntity(
        List<? extends T> entities, TargetingConditions predicate, @Nullable LivingEntity target, double x, double y, double z
    ) {
        double d = -1.0;
        T livingEntity = null;

        for (T livingEntity2 : entities) {
            if (predicate.test(target, livingEntity2)) {
                double e = livingEntity2.distanceToSqr(x, y, z);
                if (d == -1.0 || e < d) {
                    d = e;
                    livingEntity = livingEntity2;
                }
            }
        }

        return livingEntity;
    }

    default List<Player> getNearbyPlayers(TargetingConditions predicate, LivingEntity target, AABB area) {
        List<Player> list = Lists.newArrayList();

        for (Player player : this.players()) {
            if (area.contains(player.getX(), player.getY(), player.getZ()) && predicate.test(target, player)) {
                list.add(player);
            }
        }

        return list;
    }

    default <T extends LivingEntity> List<T> getNearbyEntities(
        Class<? extends T> entityClazz, TargetingConditions entityPredicate, LivingEntity entity, AABB area
    ) {
        List<T> list = this.getEntitiesOfClass(entityClazz, area, null);
        List<T> list2 = Lists.newArrayList();

        for (T livingEntity : list) {
            if (entityPredicate.test(entity, livingEntity)) {
                list2.add(livingEntity);
            }
        }

        return list2;
    }

    @Nullable
    default Player getPlayerByUUID(UUID uniqueId) {
        for (int i = 0; i < this.players().size(); i++) {
            Player player = this.players().get(i);
            if (uniqueId.equals(player.getUUID())) {
                return player;
            }
        }

        return null;
    }
}


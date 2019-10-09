package net.minecraft.world.level;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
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
    List<Entity> getEntities(@Nullable Entity var1, AABB var2, @Nullable Predicate<? super Entity> var3);

    <T extends Entity> List<T> getEntitiesOfClass(Class<? extends T> var1, AABB var2, @Nullable Predicate<? super T> var3);

    default <T extends Entity> List<T> getLoadedEntitiesOfClass(Class<? extends T> class_, AABB aABB, @Nullable Predicate<? super T> predicate) {
        return this.getEntitiesOfClass(class_, aABB, predicate);
    }

    List<? extends Player> players();

    default List<Entity> getEntities(@Nullable Entity entity, AABB aABB) {
        return this.getEntities(entity, aABB, EntitySelector.NO_SPECTATORS);
    }

    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return voxelShape.isEmpty() ? true : this.getEntities(entity, voxelShape.bounds()).stream().filter((entity2) -> {
            return !entity2.removed && entity2.blocksBuilding && (entity == null || !entity2.isPassengerOfSameVehicle(entity));
        }).noneMatch((entityx) -> {
            return Shapes.joinIsNotEmpty(voxelShape, Shapes.create(entityx.getBoundingBox()), BooleanOp.AND);
        });
    }

    default <T extends Entity> List<T> getEntitiesOfClass(Class<? extends T> class_, AABB aABB) {
        return this.getEntitiesOfClass(class_, aABB, EntitySelector.NO_SPECTATORS);
    }

    default <T extends Entity> List<T> getLoadedEntitiesOfClass(Class<? extends T> class_, AABB aABB) {
        return this.getLoadedEntitiesOfClass(class_, aABB, EntitySelector.NO_SPECTATORS);
    }

    default Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, AABB aABB, Set<Entity> set) {
        if (aABB.getSize() < 1.0E-7) {
            return Stream.empty();
        } else {
            AABB aABB2 = aABB.inflate(1.0E-7);
            Stream var10000 = this.getEntities(entity, aABB2).stream().filter((entityx) -> {
                return !set.contains(entityx);
            }).filter((entity2) -> {
                return entity == null || !entity.isPassengerOfSameVehicle(entity2);
            }).flatMap((entity2) -> {
                return Stream.of(entity2.getCollideBox(), entity == null ? null : entity.getCollideAgainstBox(entity2));
            }).filter(Objects::nonNull);
            aABB2.getClass();
            return var10000.filter(aABB2::intersects).map(Shapes::create);
        }
    }

    @Nullable
    default Player getNearestPlayer(double d, double e, double f, double g, @Nullable Predicate<Entity> predicate) {
        double h = -1.0;
        Player player = null;
        Iterator var13 = this.players().iterator();

        while(true) {
            Player player2;
            double i;
            do {
                do {
                    do {
                        if (!var13.hasNext()) {
                            return player;
                        }

                        player2 = (Player)var13.next();
                    } while(predicate != null && !predicate.test(player2));

                    i = player2.distanceToSqr(d, e, f);
                } while(!(g < 0.0) && !(i < g * g));
            } while(h != -1.0 && !(i < h));

            h = i;
            player = player2;
        }
    }

    @Nullable
    default Player getNearestPlayer(Entity entity, double d) {
        return this.getNearestPlayer(entity.getX(), entity.getY(), entity.getZ(), d, false);
    }

    @Nullable
    default Player getNearestPlayer(double d, double e, double f, double g, boolean bl) {
        Predicate<Entity> predicate = bl ? EntitySelector.NO_CREATIVE_OR_SPECTATOR : EntitySelector.NO_SPECTATORS;
        return this.getNearestPlayer(d, e, f, g, predicate);
    }

    @Nullable
    default Player getNearestPlayerIgnoreY(double d, double e, double f) {
        double g = -1.0;
        Player player = null;
        Iterator var10 = this.players().iterator();

        while(true) {
            Player player2;
            double h;
            do {
                do {
                    do {
                        if (!var10.hasNext()) {
                            return player;
                        }

                        player2 = (Player)var10.next();
                    } while(!EntitySelector.NO_SPECTATORS.test(player2));

                    h = player2.distanceToSqr(d, player2.getY(), e);
                } while(!(f < 0.0) && !(h < f * f));
            } while(g != -1.0 && !(h < g));

            g = h;
            player = player2;
        }
    }

    default boolean hasNearbyAlivePlayer(double d, double e, double f, double g) {
        Iterator var9 = this.players().iterator();

        double h;
        do {
            Player player;
            do {
                do {
                    if (!var9.hasNext()) {
                        return false;
                    }

                    player = (Player)var9.next();
                } while(!EntitySelector.NO_SPECTATORS.test(player));
            } while(!EntitySelector.LIVING_ENTITY_STILL_ALIVE.test(player));

            h = player.distanceToSqr(d, e, f);
        } while(!(g < 0.0) && !(h < g * g));

        return true;
    }

    @Nullable
    default Player getNearestPlayer(TargetingConditions targetingConditions, LivingEntity livingEntity) {
        return (Player)this.getNearestEntity(this.players(), targetingConditions, livingEntity, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
    }

    @Nullable
    default Player getNearestPlayer(TargetingConditions targetingConditions, LivingEntity livingEntity, double d, double e, double f) {
        return (Player)this.getNearestEntity(this.players(), targetingConditions, livingEntity, d, e, f);
    }

    @Nullable
    default Player getNearestPlayer(TargetingConditions targetingConditions, double d, double e, double f) {
        return (Player)this.getNearestEntity(this.players(), targetingConditions, (LivingEntity)null, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T getNearestEntity(Class<? extends T> class_, TargetingConditions targetingConditions, @Nullable LivingEntity livingEntity, double d, double e, double f, AABB aABB) {
        return this.getNearestEntity(this.getEntitiesOfClass(class_, aABB, (Predicate)null), targetingConditions, livingEntity, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T getNearestLoadedEntity(Class<? extends T> class_, TargetingConditions targetingConditions, @Nullable LivingEntity livingEntity, double d, double e, double f, AABB aABB) {
        return this.getNearestEntity(this.getLoadedEntitiesOfClass(class_, aABB, (Predicate)null), targetingConditions, livingEntity, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T getNearestEntity(List<? extends T> list, TargetingConditions targetingConditions, @Nullable LivingEntity livingEntity, double d, double e, double f) {
        double g = -1.0;
        T livingEntity2 = null;
        Iterator var13 = list.iterator();

        while(true) {
            LivingEntity livingEntity3;
            double h;
            do {
                do {
                    if (!var13.hasNext()) {
                        return livingEntity2;
                    }

                    livingEntity3 = (LivingEntity)var13.next();
                } while(!targetingConditions.test(livingEntity, livingEntity3));

                h = livingEntity3.distanceToSqr(d, e, f);
            } while(g != -1.0 && !(h < g));

            g = h;
            livingEntity2 = livingEntity3;
        }
    }

    default List<Player> getNearbyPlayers(TargetingConditions targetingConditions, LivingEntity livingEntity, AABB aABB) {
        List<Player> list = Lists.newArrayList();
        Iterator var5 = this.players().iterator();

        while(var5.hasNext()) {
            Player player = (Player)var5.next();
            if (aABB.contains(player.getX(), player.getY(), player.getZ()) && targetingConditions.test(livingEntity, player)) {
                list.add(player);
            }
        }

        return list;
    }

    default <T extends LivingEntity> List<T> getNearbyEntities(Class<? extends T> class_, TargetingConditions targetingConditions, LivingEntity livingEntity, AABB aABB) {
        List<T> list = this.getEntitiesOfClass(class_, aABB, (Predicate)null);
        List<T> list2 = Lists.newArrayList();
        Iterator var7 = list.iterator();

        while(var7.hasNext()) {
            T livingEntity2 = (LivingEntity)var7.next();
            if (targetingConditions.test(livingEntity, livingEntity2)) {
                list2.add(livingEntity2);
            }
        }

        return list2;
    }

    @Nullable
    default Player getPlayerByUUID(UUID uUID) {
        for(int i = 0; i < this.players().size(); ++i) {
            Player player = (Player)this.players().get(i);
            if (uUID.equals(player.getUUID())) {
                return player;
            }
        }

        return null;
    }
}


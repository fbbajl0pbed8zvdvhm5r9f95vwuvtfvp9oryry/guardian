package net.minecraft.world;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.unmapped.C_8688443;
import net.minecraft.util.math.Box;

public interface EntityView {
    List<Entity> getEntities(@Nullable Entity entity, Box box, @Nullable Predicate<? super Entity> predicate);

    <T extends Entity> List<T> m_1263396(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate);

    default <T extends Entity> List<T> m_7956022(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate) {
        return this.m_1263396(class_, box, predicate);
    }

    List<? extends PlayerEntity> m_2450655();

    default List<Entity> getEntities(@Nullable Entity entity, Box box) {
        return this.getEntities(entity, box, EntityFilter.NOT_SPECTATOR);
    }

    default boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return voxelShape.isEmpty()
            ? true
            : this.getEntities(entity, voxelShape.bounds())
                .stream()
                .filter(entity2 -> !entity2.removed && entity2.blocksBuilding && (entity == null || !entity2.hasSameVehicle(entity)))
                .noneMatch(entityx -> VoxelShapes.overlap(voxelShape, VoxelShapes.block(entityx.getShape()), BooleanOp.AND));
    }

    default <T extends Entity> List<T> m_8025410(Class<? extends T> class_, Box box) {
        return this.m_1263396(class_, box, EntityFilter.NOT_SPECTATOR);
    }

    default <T extends Entity> List<T> m_1512148(Class<? extends T> class_, Box box) {
        return this.m_7956022(class_, box, EntityFilter.NOT_SPECTATOR);
    }

    default Stream<VoxelShape> m_8918388(@Nullable Entity entity, Box box, Set<Entity> set) {
        if (box.getAverageSideLength() < 1.0E-7) {
            return Stream.empty();
        }

        Box box2 = box.expand(1.0E-7);
        return this.getEntities(entity, box2)
            .stream()
            .filter(entityx -> !set.contains(entityx))
            .filter(entity2 -> entity == null || !entity.hasSameVehicle(entity2))
            .flatMap(entity2 -> Stream.of(entity2.getCollisionShape(), entity == null ? null : entity.getCollisionAgainstShape(entity2)))
            .filter(Objects::nonNull)
            .filter(box2::intersects)
            .map(VoxelShapes::block);
    }

    @Nullable
    default PlayerEntity m_4677799(double d, double e, double f, double g, @Nullable Predicate<Entity> predicate) {
        double h = -1.0;
        PlayerEntity playerEntity = null;

        for (PlayerEntity playerEntity2 : this.m_2450655()) {
            if (predicate == null || predicate.test(playerEntity2)) {
                double i = playerEntity2.squaredDistanceTo(d, e, f);
                if ((g < 0.0 || i < g * g) && (h == -1.0 || i < h)) {
                    h = i;
                    playerEntity = playerEntity2;
                }
            }
        }

        return playerEntity;
    }

    @Nullable
    default PlayerEntity m_9062599(Entity entity, double d) {
        return this.m_4742000(entity.x, entity.y, entity.z, d, false);
    }

    @Nullable
    default PlayerEntity m_4742000(double d, double e, double f, double g, boolean bl) {
        Predicate<Entity> predicate = bl ? EntityFilter.NOT_SPECTATOR_NOT_CREATIVE : EntityFilter.NOT_SPECTATOR;
        return this.m_4677799(d, e, f, g, predicate);
    }

    @Nullable
    default PlayerEntity m_2632594(double d, double e, double f) {
        double g = -1.0;
        PlayerEntity playerEntity = null;

        for (PlayerEntity playerEntity2 : this.m_2450655()) {
            if (EntityFilter.NOT_SPECTATOR.test(playerEntity2)) {
                double h = playerEntity2.squaredDistanceTo(d, playerEntity2.y, e);
                if ((f < 0.0 || h < f * f) && (g == -1.0 || h < g)) {
                    g = h;
                    playerEntity = playerEntity2;
                }
            }
        }

        return playerEntity;
    }

    default boolean m_6908463(double d, double e, double f, double g) {
        for (PlayerEntity playerEntity : this.m_2450655()) {
            if (EntityFilter.NOT_SPECTATOR.test(playerEntity) && EntityFilter.f_2389759.test(playerEntity)) {
                double h = playerEntity.squaredDistanceTo(d, e, f);
                if (g < 0.0 || h < g * g) {
                    return true;
                }
            }
        }

        return false;
    }

    @Nullable
    default PlayerEntity m_2756170(C_8688443 c_8688443, LivingEntity livingEntity) {
        return this.m_7730881(this.m_2450655(), c_8688443, livingEntity, livingEntity.x, livingEntity.y, livingEntity.z);
    }

    @Nullable
    default PlayerEntity m_2295041(C_8688443 c_8688443, LivingEntity livingEntity, double d, double e, double f) {
        return this.m_7730881(this.m_2450655(), c_8688443, livingEntity, d, e, f);
    }

    @Nullable
    default PlayerEntity m_7177919(C_8688443 c_8688443, double d, double e, double f) {
        return this.m_7730881(this.m_2450655(), c_8688443, null, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T m_2529724(
        Class<? extends T> class_, C_8688443 c_8688443, @Nullable LivingEntity livingEntity, double d, double e, double f, Box box
    ) {
        return this.m_7730881(this.m_1263396(class_, box, null), c_8688443, livingEntity, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T m_6596905(
        Class<? extends T> class_, C_8688443 c_8688443, @Nullable LivingEntity livingEntity, double d, double e, double f, Box box
    ) {
        return this.m_7730881(this.m_7956022(class_, box, null), c_8688443, livingEntity, d, e, f);
    }

    @Nullable
    default <T extends LivingEntity> T m_7730881(List<? extends T> list, C_8688443 c_8688443, @Nullable LivingEntity livingEntity, double d, double e, double f) {
        double g = -1.0;
        T livingEntity2 = null;

        for (T livingEntity3 : list) {
            if (c_8688443.m_8200193(livingEntity, livingEntity3)) {
                double h = livingEntity3.squaredDistanceTo(d, e, f);
                if (g == -1.0 || h < g) {
                    g = h;
                    livingEntity2 = livingEntity3;
                }
            }
        }

        return livingEntity2;
    }

    default List<PlayerEntity> m_9906703(C_8688443 c_8688443, LivingEntity livingEntity, Box box) {
        List<PlayerEntity> list = Lists.newArrayList();

        for (PlayerEntity playerEntity : this.m_2450655()) {
            if (box.contains(playerEntity.x, playerEntity.y, playerEntity.z) && c_8688443.m_8200193(livingEntity, playerEntity)) {
                list.add(playerEntity);
            }
        }

        return list;
    }

    default <T extends LivingEntity> List<T> m_8888128(Class<? extends T> class_, C_8688443 c_8688443, LivingEntity livingEntity, Box box) {
        List<T> list = this.m_1263396(class_, box, null);
        List<T> list2 = Lists.newArrayList();

        for (T livingEntity2 : list) {
            if (c_8688443.m_8200193(livingEntity, livingEntity2)) {
                list2.add(livingEntity2);
            }
        }

        return list2;
    }

    @Nullable
    default PlayerEntity getPlayer(UUID uUID) {
        for (int i = 0; i < this.m_2450655().size(); i++) {
            PlayerEntity playerEntity = this.m_2450655().get(i);
            if (uUID.equals(playerEntity.getUuid())) {
                return playerEntity;
            }
        }

        return null;
    }
}


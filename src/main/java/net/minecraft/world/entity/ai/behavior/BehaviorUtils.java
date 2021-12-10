package net.minecraft.world.entity.ai.behavior;

import java.util.Comparator;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.NearestVisibleLivingEntities;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;

public class BehaviorUtils {
    private BehaviorUtils() {
    }

    public static void lockGazeAndWalkToEachOther(LivingEntity firstEntity, LivingEntity secondEntity, float speed) {
        lookAtEachOther(firstEntity, secondEntity);
        setWalkAndLookTargetMemoriesToEachOther(firstEntity, secondEntity, speed);
    }

    public static boolean entityIsVisible(Brain<?> brain, LivingEntity target) {
        Optional<NearestVisibleLivingEntities> optional = brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES);
        return optional.isPresent() && optional.get().contains(target);
    }

    public static boolean targetIsValid(Brain<?> brains, MemoryModuleType<? extends LivingEntity> memorymodule, EntityType<?> entityType) {
        return targetIsValid(brains, memorymodule, livingEntity -> livingEntity.getType() == entityType);
    }

    private static boolean targetIsValid(Brain<?> brain, MemoryModuleType<? extends LivingEntity> memoryType, Predicate<LivingEntity> livingPredicate) {
        return brain.getMemory(memoryType)
            .filter(livingPredicate)
            .filter(LivingEntity::isAlive)
            .filter(livingEntity -> entityIsVisible(brain, livingEntity))
            .isPresent();
    }

    private static void lookAtEachOther(LivingEntity firstEntity, LivingEntity secondEntity) {
        lookAtEntity(firstEntity, secondEntity);
        lookAtEntity(secondEntity, firstEntity);
    }

    public static void lookAtEntity(LivingEntity entity, LivingEntity target) {
        entity.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
    }

    private static void setWalkAndLookTargetMemoriesToEachOther(LivingEntity firstEntity, LivingEntity secondEntity, float speed) {
        int i = 2;
        setWalkAndLookTargetMemories(firstEntity, secondEntity, speed, 2);
        setWalkAndLookTargetMemories(secondEntity, firstEntity, speed, 2);
    }

    public static void setWalkAndLookTargetMemories(LivingEntity livingEntity, Entity target, float speed, int distance) {
        WalkTarget walkTarget = new WalkTarget(new EntityTracker(target, false), speed, distance);
        livingEntity.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
        livingEntity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, walkTarget);
    }

    public static void setWalkAndLookTargetMemories(LivingEntity livingEntity, BlockPos pos, float speed, int distance) {
        WalkTarget walkTarget = new WalkTarget(new BlockPosTracker(pos), speed, distance);
        livingEntity.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(pos));
        livingEntity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, walkTarget);
    }

    public static void throwItem(LivingEntity livingEntity, ItemStack stack, Vec3 offset) {
        double d = livingEntity.getEyeY() - 0.3F;
        ItemEntity itemEntity = new ItemEntity(livingEntity.level, livingEntity.getX(), d, livingEntity.getZ(), stack);
        float f = 0.3F;
        Vec3 vec3 = offset.subtract(livingEntity.position());
        vec3 = vec3.normalize().scale(0.3F);
        itemEntity.setDeltaMovement(vec3);
        itemEntity.setDefaultPickUpDelay();
        livingEntity.level.addFreshEntity(itemEntity);
    }

    public static SectionPos findSectionClosestToVillage(ServerLevel serverLevel, SectionPos sectionPos, int radius) {
        int i = serverLevel.sectionsToVillage(sectionPos);
        return SectionPos.cube(sectionPos, radius)
            .filter(sectionPosx -> serverLevel.sectionsToVillage(sectionPosx) < i)
            .min(Comparator.comparingInt(serverLevel::sectionsToVillage))
            .orElse(sectionPos);
    }

    public static boolean isWithinAttackRange(Mob mob, LivingEntity target, int cooldown) {
        Item item = mob.getMainHandItem().getItem();
        if (item instanceof ProjectileWeaponItem projectileWeaponItem && mob.canFireProjectileWeapon((ProjectileWeaponItem)item)) {
            int i = projectileWeaponItem.getDefaultProjectileRange() - cooldown;
            return mob.closerThan(target, i);
        } else {
            return isWithinMeleeAttackRange(mob, target);
        }
    }

    public static boolean isWithinMeleeAttackRange(Mob mob, LivingEntity livingEntity) {
        double d = mob.distanceToSqr(livingEntity.getX(), livingEntity.getY(), livingEntity.getZ());
        return d <= mob.getMeleeAttackRangeSqr(livingEntity);
    }

    public static boolean isOtherTargetMuchFurtherAwayThanCurrentAttackTarget(LivingEntity livingEntity, LivingEntity target, double distance) {
        Optional<LivingEntity> optional = livingEntity.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        if (optional.isEmpty()) {
            return false;
        }

        double d = livingEntity.distanceToSqr(optional.get().position());
        double e = livingEntity.distanceToSqr(target.position());
        return e > d + distance * distance;
    }

    public static boolean canSee(LivingEntity livingEntity, LivingEntity target) {
        Brain<?> brain = livingEntity.getBrain();
        return !brain.hasMemoryValue(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
            ? false
            : brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES).get().contains(target);
    }

    public static LivingEntity getNearestTarget(LivingEntity centerEntity, Optional<LivingEntity> optionalEntity, LivingEntity livingEntity) {
        return optionalEntity.isEmpty() ? livingEntity : getTargetNearestMe(centerEntity, optionalEntity.get(), livingEntity);
    }

    public static LivingEntity getTargetNearestMe(LivingEntity centerEntity, LivingEntity livingEntity1, LivingEntity livingEntity2) {
        Vec3 vec3 = livingEntity1.position();
        Vec3 vec32 = livingEntity2.position();
        return centerEntity.distanceToSqr(vec3) < centerEntity.distanceToSqr(vec32) ? livingEntity1 : livingEntity2;
    }

    public static Optional<LivingEntity> getLivingEntityFromUUIDMemory(LivingEntity livingEntity, MemoryModuleType<UUID> targetMemory) {
        Optional<UUID> optional = livingEntity.getBrain().getMemory(targetMemory);
        return optional.<Entity>map(uUID -> ((ServerLevel)livingEntity.level).getEntity(uUID))
            .map(entity -> entity instanceof LivingEntity livingEntityx ? livingEntityx : null);
    }

    public static Stream<Villager> getNearbyVillagersWithCondition(Villager villager, Predicate<Villager> villagerPredicate) {
        return villager.getBrain()
            .getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES)
            .map(
                list -> list.stream()
                    .filter(livingEntity -> livingEntity instanceof Villager && livingEntity != villager)
                    .map(livingEntity -> (Villager)livingEntity)
                    .filter(LivingEntity::isAlive)
                    .filter(villagerPredicate)
            )
            .orElseGet(Stream::empty);
    }

    @Nullable
    public static Vec3 getRandomSwimmablePos(PathfinderMob pathfinderMob, int i, int j) {
        Vec3 vec3 = DefaultRandomPos.getPos(pathfinderMob, i, j);
        int k = 0;

        while (
            vec3 != null
                && !pathfinderMob.level.getBlockState(new BlockPos(vec3)).isPathfindable(pathfinderMob.level, new BlockPos(vec3), PathComputationType.WATER)
                && k++ < 10
        ) {
            vec3 = DefaultRandomPos.getPos(pathfinderMob, i, j);
        }

        return vec3;
    }
}


package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

public class PlayTagWithOtherKids extends Behavior<PathfinderMob> {
    private static final int MAX_FLEE_XZ_DIST = 20;
    private static final int MAX_FLEE_Y_DIST = 8;
    private static final float FLEE_SPEED_MODIFIER = 0.6F;
    private static final float CHASE_SPEED_MODIFIER = 0.6F;
    private static final int MAX_CHASERS_PER_TARGET = 5;
    private static final int AVERAGE_WAIT_TIME_BETWEEN_RUNS = 10;

    public PlayTagWithOtherKids() {
        super(
            ImmutableMap.of(
                MemoryModuleType.VISIBLE_VILLAGER_BABIES,
                MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.LOOK_TARGET,
                MemoryStatus.REGISTERED,
                MemoryModuleType.INTERACTION_TARGET,
                MemoryStatus.REGISTERED
            )
        );
    }

    protected boolean checkExtraStartConditions(ServerLevel level, PathfinderMob owner) {
        return level.getRandom().nextInt(10) == 0 && this.hasFriendsNearby(owner);
    }

    protected void start(ServerLevel level, PathfinderMob entity, long gameTime) {
        LivingEntity livingEntity = this.seeIfSomeoneIsChasingMe(entity);
        if (livingEntity != null) {
            this.fleeFromChaser(level, entity, livingEntity);
        } else {
            Optional<LivingEntity> optional = this.findSomeoneBeingChased(entity);
            if (optional.isPresent()) {
                chaseKid(entity, optional.get());
            } else {
                this.findSomeoneToChase(entity).ifPresent(target -> chaseKid(entity, target));
            }
        }
    }

    private void fleeFromChaser(ServerLevel level, PathfinderMob pathfinder, LivingEntity entity) {
        for (int i = 0; i < 10; i++) {
            Vec3 vec3 = LandRandomPos.getPos(pathfinder, 20, 8);
            if (vec3 != null && level.isVillage(new BlockPos(vec3))) {
                pathfinder.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, 0.6F, 0));
                return;
            }
        }
    }

    private static void chaseKid(PathfinderMob entity, LivingEntity interactionTarget) {
        Brain<?> brain = entity.getBrain();
        brain.setMemory(MemoryModuleType.INTERACTION_TARGET, interactionTarget);
        brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(interactionTarget, true));
        brain.setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(new EntityTracker(interactionTarget, false), 0.6F, 1));
    }

    private Optional<LivingEntity> findSomeoneToChase(PathfinderMob pathfinder) {
        return this.getFriendsNearby(pathfinder).stream().findAny();
    }

    private Optional<LivingEntity> findSomeoneBeingChased(PathfinderMob pathfinder) {
        Map<LivingEntity, Integer> map = this.checkHowManyChasersEachFriendHas(pathfinder);
        return map.entrySet()
            .stream()
            .sorted(Comparator.comparingInt(Entry::getValue))
            .filter(chaserEntry -> chaserEntry.getValue() > 0 && chaserEntry.getValue() <= 5)
            .map(Entry::getKey)
            .findFirst();
    }

    private Map<LivingEntity, Integer> checkHowManyChasersEachFriendHas(PathfinderMob pathfinder) {
        Map<LivingEntity, Integer> map = Maps.newHashMap();
        this.getFriendsNearby(pathfinder)
            .stream()
            .filter(this::isChasingSomeone)
            .forEach(chaser -> map.compute(this.whoAreYouChasing(chaser), (entity, time) -> time == null ? 1 : time + 1));
        return map;
    }

    private List<LivingEntity> getFriendsNearby(PathfinderMob pathfinder) {
        return pathfinder.getBrain().getMemory(MemoryModuleType.VISIBLE_VILLAGER_BABIES).get();
    }

    private LivingEntity whoAreYouChasing(LivingEntity entity) {
        return entity.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).get();
    }

    @Nullable
    private LivingEntity seeIfSomeoneIsChasingMe(LivingEntity entity) {
        return entity.getBrain()
            .getMemory(MemoryModuleType.VISIBLE_VILLAGER_BABIES)
            .get()
            .stream()
            .filter(chaser -> this.isFriendChasingMe(entity, chaser))
            .findAny()
            .orElse(null);
    }

    private boolean isChasingSomeone(LivingEntity entity) {
        return entity.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).isPresent();
    }

    private boolean isFriendChasingMe(LivingEntity entity, LivingEntity chaser) {
        return chaser.getBrain().getMemory(MemoryModuleType.INTERACTION_TARGET).filter(chased -> chased == entity).isPresent();
    }

    private boolean hasFriendsNearby(PathfinderMob pathfinder) {
        return pathfinder.getBrain().hasMemoryValue(MemoryModuleType.VISIBLE_VILLAGER_BABIES);
    }
}


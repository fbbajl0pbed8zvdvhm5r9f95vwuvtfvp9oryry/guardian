package net.minecraft.entity.passive;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.class_11568;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.brain.Activity;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.ai.brain.sensor.SensorType;
import net.minecraft.entity.ai.brain.task.FleeTask;
import net.minecraft.entity.ai.brain.task.LookAtMobWithIntervalTask;
import net.minecraft.entity.ai.brain.task.MoveToTargetTask;
import net.minecraft.entity.ai.brain.task.RandomTask;
import net.minecraft.entity.ai.brain.task.StrollTask;
import net.minecraft.entity.ai.brain.task.TickCooldownTask;
import net.minecraft.entity.ai.brain.task.UpdateLookControlTask;
import net.minecraft.entity.ai.brain.task.WaitTask;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.intprovider.UniformIntProvider;

public class CopperGolemBrain {
    private static final float field_61277 = 1.5F;
    private static final float field_61278 = 1.0F;
    private static final int field_61279 = 32;
    private static final int field_61280 = 8;
    private static final int field_61281 = 1;
    private static final int field_61282 = 9;
    private static final Predicate<BlockState> INPUT_CHEST_PREDICATE = state -> state.isIn(BlockTags.COPPER_CHESTS);
    private static final Predicate<BlockState> OUTPUT_CHEST_PREDICATE = state -> state.isOf(Blocks.CHEST) || state.isOf(Blocks.TRAPPED_CHEST);
    private static final ImmutableList<SensorType<? extends Sensor<? super CopperGolemEntity>>> SENSORS = ImmutableList.of(
        SensorType.NEAREST_LIVING_ENTITIES, SensorType.HURT_BY
    );
    private static final ImmutableList<MemoryModuleType<?>> MEMORY_MODULES = ImmutableList.of(
        MemoryModuleType.IS_PANICKING,
        MemoryModuleType.HURT_BY,
        MemoryModuleType.HURT_BY_ENTITY,
        MemoryModuleType.VISIBLE_MOBS,
        MemoryModuleType.WALK_TARGET,
        MemoryModuleType.LOOK_TARGET,
        MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
        MemoryModuleType.PATH,
        MemoryModuleType.GAZE_COOLDOWN_TICKS,
        MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS,
        MemoryModuleType.VISITED_BLOCK_POSITIONS
    );

    public static Brain.Profile<CopperGolemEntity> createBrainProfile() {
        return Brain.createProfile(MEMORY_MODULES, SENSORS);
    }

    protected static Brain<?> create(Brain<CopperGolemEntity> brain) {
        method_72488(brain);
        method_72491(brain);
        brain.setCoreActivities(Set.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.resetPossibleActivities();
        return brain;
    }

    public static void method_72483(CopperGolemEntity copperGolemEntity) {
        copperGolemEntity.getBrain().resetPossibleActivities(ImmutableList.of(Activity.IDLE));
    }

    private static void method_72488(Brain<CopperGolemEntity> brain) {
        brain.setTaskList(
            Activity.CORE,
            0,
            ImmutableList.of(
                new FleeTask<>(1.5F),
                new UpdateLookControlTask(45, 90),
                new MoveToTargetTask(),
                new TickCooldownTask(MemoryModuleType.GAZE_COOLDOWN_TICKS),
                new TickCooldownTask(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS)
            )
        );
    }

    private static void method_72491(Brain<CopperGolemEntity> brain) {
        brain.setTaskList(
            Activity.IDLE,
            ImmutableList.of(
                Pair.of(0, new class_11568(1.0F, INPUT_CHEST_PREDICATE, OUTPUT_CHEST_PREDICATE, 32, 8, method_72487(), method_72490(), method_72492())),
                Pair.of(1, LookAtMobWithIntervalTask.follow(EntityType.PLAYER, 6.0F, UniformIntProvider.create(40, 80))),
                Pair.of(
                    2,
                    new RandomTask<>(
                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryModuleState.VALUE_ABSENT),
                        ImmutableList.of(Pair.of(StrollTask.create(1.0F, 2, 2), 1), Pair.of(new WaitTask(30, 60), 1))
                    )
                )
            )
        );
    }

    private static Map<class_11568.class_11569, class_11568.class_11570> method_72487() {
        return Map.of(
            class_11568.class_11569.PICKUP_ITEM,
            method_72484(CopperGolemState.GETTING_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_NO_ITEM_GET),
            class_11568.class_11569.PICKUP_NO_ITEM,
            method_72484(CopperGolemState.GETTING_NO_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_NO_ITEM_NO_GET),
            class_11568.class_11569.PLACE_ITEM,
            method_72484(CopperGolemState.DROPPING_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_ITEM_DROP),
            class_11568.class_11569.PLACE_NO_ITEM,
            method_72484(CopperGolemState.DROPPING_NO_ITEM, SoundEvents.ENTITY_COPPER_GOLEM_ITEM_NO_DROP)
        );
    }

    private static class_11568.class_11570 method_72484(CopperGolemState copperGolemState, @Nullable SoundEvent soundEvent) {
        return (pathAwareEntity, record, integer) -> {
            if (record.blockEntity() instanceof ChestBlockEntity chestBlockEntity && pathAwareEntity instanceof CopperGolemEntity copperGolemEntity) {
                if (integer == 1) {
                    chestBlockEntity.onOpen(copperGolemEntity);
                    copperGolemEntity.method_72474(record.pos());
                    copperGolemEntity.setState(copperGolemState);
                }

                if (integer == 9 && soundEvent != null) {
                    copperGolemEntity.getWorld().playSound(null, copperGolemEntity.getBlockPos(), soundEvent, SoundCategory.NEUTRAL, 1.0F, 1.0F);
                }

                if (integer == 60) {
                    chestBlockEntity.onClose(copperGolemEntity);
                    copperGolemEntity.method_72478();
                }
            }
        };
    }

    private static Consumer<PathAwareEntity> method_72490() {
        return pathAwareEntity -> {
            if (pathAwareEntity instanceof CopperGolemEntity copperGolemEntity) {
                copperGolemEntity.method_72478();
                copperGolemEntity.setState(CopperGolemState.IDLE);
            }
        };
    }

    private static Predicate<class_11568.class_11572> method_72492() {
        return record -> record.blockEntity() instanceof ChestBlockEntity chestBlockEntity ? !chestBlockEntity.getViewingUsers().isEmpty() : false;
    }
}


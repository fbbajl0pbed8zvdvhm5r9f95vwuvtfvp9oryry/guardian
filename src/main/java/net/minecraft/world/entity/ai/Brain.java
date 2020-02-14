package net.minecraft.world.entity.ai;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Serializable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.schedule.Schedule;
import org.apache.commons.lang3.mutable.MutableInt;

public class Brain<E extends LivingEntity> implements Serializable {
    private final Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> memories = Maps.newHashMap();
    private final Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>> sensors = Maps.newLinkedHashMap();
    private final Map<Integer, Map<Activity, Set<Behavior<? super E>>>> availableBehaviorsByPriority = Maps.newTreeMap();
    private Schedule schedule;
    private final Map<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>> activityRequirements;
    private final Map<Activity, Set<MemoryModuleType<?>>> activityMemoriesToEraseWhenStopped;
    private Set<Activity> coreActivities;
    private final Set<Activity> activeActivities;
    private Activity defaultActivity;
    private long lastScheduleUpdate;

    public <T> Brain(Collection<MemoryModuleType<?>> collection, Collection<SensorType<? extends Sensor<? super E>>> collection2, Dynamic<T> dynamic) {
        this.schedule = Schedule.EMPTY;
        this.activityRequirements = Maps.newHashMap();
        this.activityMemoriesToEraseWhenStopped = Maps.newHashMap();
        this.coreActivities = Sets.newHashSet();
        this.activeActivities = Sets.newHashSet();
        this.defaultActivity = Activity.IDLE;
        this.lastScheduleUpdate = -9999L;
        collection.forEach((memoryModuleType) -> {
            Optional var10000 = (Optional)this.memories.put(memoryModuleType, Optional.empty());
        });
        collection2.forEach((sensorType) -> {
            Sensor var10000 = (Sensor)this.sensors.put(sensorType, sensorType.create());
        });
        this.sensors.values().forEach((sensor) -> {
            Iterator var2 = sensor.requires().iterator();

            while(var2.hasNext()) {
                MemoryModuleType<?> memoryModuleType = (MemoryModuleType)var2.next();
                this.memories.put(memoryModuleType, Optional.empty());
            }

        });
        Iterator var4 = dynamic.get("memories").asMap(Function.identity(), Function.identity()).entrySet().iterator();

        while(var4.hasNext()) {
            Map.Entry<Dynamic<T>, Dynamic<T>> entry = (Map.Entry)var4.next();
            this.readMemory((MemoryModuleType)Registry.MEMORY_MODULE_TYPE.get(new ResourceLocation(((Dynamic)entry.getKey()).asString(""))), (Dynamic)entry.getValue());
        }

    }

    public boolean hasMemoryValue(MemoryModuleType<?> memoryModuleType) {
        return this.checkMemory(memoryModuleType, MemoryStatus.VALUE_PRESENT);
    }

    private <T, U> void readMemory(MemoryModuleType<U> memoryModuleType, Dynamic<T> dynamic) {
        ExpirableValue<U> expirableValue = new ExpirableValue((Function)memoryModuleType.getDeserializer().orElseThrow(RuntimeException::new), dynamic);
        this.setMemoryInternal(memoryModuleType, Optional.of(expirableValue));
    }

    public <U> void eraseMemory(MemoryModuleType<U> memoryModuleType) {
        this.setMemory(memoryModuleType, Optional.empty());
    }

    public <U> void setMemory(MemoryModuleType<U> memoryModuleType, @Nullable U object) {
        this.setMemory(memoryModuleType, Optional.ofNullable(object));
    }

    public <U> void setMemoryWithExpiry(MemoryModuleType<U> memoryModuleType, U object, long l, long m) {
        long n = l + m;
        this.setMemoryInternal(memoryModuleType, Optional.of(ExpirableValue.of(object, n)));
    }

    public <U> void setMemory(MemoryModuleType<U> memoryModuleType, Optional<U> optional) {
        this.setMemoryInternal(memoryModuleType, optional.map(ExpirableValue::of));
    }

    private <U> void setMemoryInternal(MemoryModuleType<U> memoryModuleType, Optional<? extends ExpirableValue<?>> optional) {
        if (this.memories.containsKey(memoryModuleType)) {
            if (optional.isPresent() && this.isEmptyCollection(((ExpirableValue)optional.get()).getValue())) {
                this.eraseMemory(memoryModuleType);
            } else {
                this.memories.put(memoryModuleType, optional);
            }
        }

    }

    public <U> Optional<U> getMemory(MemoryModuleType<U> memoryModuleType) {
        return ((Optional)this.memories.get(memoryModuleType)).map(ExpirableValue::getValue);
    }

    public boolean checkMemory(MemoryModuleType<?> memoryModuleType, MemoryStatus memoryStatus) {
        Optional<? extends ExpirableValue<?>> optional = (Optional)this.memories.get(memoryModuleType);
        if (optional == null) {
            return false;
        } else {
            return memoryStatus == MemoryStatus.REGISTERED || memoryStatus == MemoryStatus.VALUE_PRESENT && optional.isPresent() || memoryStatus == MemoryStatus.VALUE_ABSENT && !optional.isPresent();
        }
    }

    public Schedule getSchedule() {
        return this.schedule;
    }

    public void setSchedule(Schedule schedule) {
        this.schedule = schedule;
    }

    public void setCoreActivities(Set<Activity> set) {
        this.coreActivities = set;
    }

    @Deprecated
    public Stream<Behavior<? super E>> getRunningBehaviorsStream() {
        return this.availableBehaviorsByPriority.values().stream().flatMap((map) -> {
            return map.values().stream();
        }).flatMap(Collection::stream).filter((behavior) -> {
            return behavior.getStatus() == Behavior.Status.RUNNING;
        });
    }

    public void useDefaultActivity() {
        this.setActiveActivity(this.defaultActivity);
    }

    public Optional<Activity> getActiveNonCoreActivity() {
        return this.activeActivities.stream().filter((activity) -> {
            return !this.coreActivities.contains(activity);
        }).findFirst();
    }

    public void setActiveActivityIfPossible(Activity activity) {
        if (this.activityRequirementsAreMet(activity)) {
            this.setActiveActivity(activity);
        } else {
            this.useDefaultActivity();
        }

    }

    private void setActiveActivity(Activity activity) {
        if (!this.isActive(activity)) {
            this.eraseMemoriesForOtherActivitesThan(activity);
            this.activeActivities.clear();
            this.activeActivities.addAll(this.coreActivities);
            this.activeActivities.add(activity);
        }
    }

    private void eraseMemoriesForOtherActivitesThan(Activity activity) {
        Stream var10000 = this.activeActivities.stream().filter((activity2) -> {
            return activity2 != activity;
        });
        Map var10001 = this.activityMemoriesToEraseWhenStopped;
        var10001.getClass();
        var10000.map(var10001::get).filter(Objects::nonNull).flatMap(Collection::stream).forEach(this::eraseMemory);
    }

    public void updateActivityFromSchedule(long l, long m) {
        if (m - this.lastScheduleUpdate > 20L) {
            this.lastScheduleUpdate = m;
            Activity activity = this.getSchedule().getActivityAt((int)(l % 24000L));
            if (!this.activeActivities.contains(activity)) {
                this.setActiveActivityIfPossible(activity);
            }
        }

    }

    public void setActiveActivityToFirstValid(List<Activity> list) {
        list.stream().filter(this::activityRequirementsAreMet).findFirst().ifPresent(this::setActiveActivity);
    }

    public void setDefaultActivity(Activity activity) {
        this.defaultActivity = activity;
    }

    public void addActivity(Activity activity, int i, ImmutableList<? extends Behavior<? super E>> immutableList) {
        this.addActivity(activity, this.createPriorityPairs(i, immutableList));
    }

    public void addActivityAndRemoveMemoryWhenStopped(Activity activity, int i, ImmutableList<? extends Behavior<? super E>> immutableList, MemoryModuleType<?> memoryModuleType) {
        Set<Pair<MemoryModuleType<?>, MemoryStatus>> set = ImmutableSet.of(Pair.of(memoryModuleType, MemoryStatus.VALUE_PRESENT));
        Set<MemoryModuleType<?>> set2 = ImmutableSet.of(memoryModuleType);
        this.addActivityAndRemoveMemoriesWhenStopped(activity, this.createPriorityPairs(i, immutableList), set, set2);
    }

    public void addActivity(Activity activity, ImmutableList<? extends Pair<Integer, ? extends Behavior<? super E>>> immutableList) {
        this.addActivityAndRemoveMemoriesWhenStopped(activity, immutableList, ImmutableSet.of(), Sets.newHashSet());
    }

    public void addActivityWithConditions(Activity activity, ImmutableList<? extends Pair<Integer, ? extends Behavior<? super E>>> immutableList, Set<Pair<MemoryModuleType<?>, MemoryStatus>> set) {
        this.addActivityAndRemoveMemoriesWhenStopped(activity, immutableList, set, Sets.newHashSet());
    }

    private void addActivityAndRemoveMemoriesWhenStopped(Activity activity, ImmutableList<? extends Pair<Integer, ? extends Behavior<? super E>>> immutableList, Set<Pair<MemoryModuleType<?>, MemoryStatus>> set, Set<MemoryModuleType<?>> set2) {
        this.activityRequirements.put(activity, set);
        if (!set2.isEmpty()) {
            this.activityMemoriesToEraseWhenStopped.put(activity, set2);
        }

        immutableList.forEach((pair) -> {
            ((Set)((Map)this.availableBehaviorsByPriority.computeIfAbsent(pair.getFirst(), (integer) -> {
                return Maps.newHashMap();
            })).computeIfAbsent(activity, (activityx) -> {
                return Sets.newLinkedHashSet();
            })).add(pair.getSecond());
        });
    }

    public boolean isActive(Activity activity) {
        return this.activeActivities.contains(activity);
    }

    public Brain<E> copyWithoutBehaviors() {
        Brain<E> brain = new Brain(this.memories.keySet(), this.sensors.keySet(), new Dynamic(NbtOps.INSTANCE, new CompoundTag()));
        this.memories.forEach((memoryModuleType, optional) -> {
            optional.ifPresent((expirableValue) -> {
                Optional var10000 = (Optional)brain.memories.put(memoryModuleType, Optional.of(expirableValue));
            });
        });
        return brain;
    }

    public void tick(ServerLevel serverLevel, E livingEntity) {
        this.expireMemories(serverLevel);
        this.tickEachSensor(serverLevel, livingEntity);
        this.startEachNonRunningBehavior(serverLevel, livingEntity);
        this.tickEachRunningBehavior(serverLevel, livingEntity);
    }

    public void stopAll(ServerLevel serverLevel, E livingEntity) {
        long l = livingEntity.level.getGameTime();
        this.getRunningBehaviorsStream().forEach((behavior) -> {
            behavior.doStop(serverLevel, livingEntity, l);
        });
    }

    public <T> T serialize(DynamicOps<T> dynamicOps) {
        T object = dynamicOps.createMap((Map)this.memories.entrySet().stream().filter((entry) -> {
            return ((MemoryModuleType)entry.getKey()).getDeserializer().isPresent() && ((Optional)entry.getValue()).isPresent();
        }).map((entry) -> {
            return Pair.of(dynamicOps.createString(Registry.MEMORY_MODULE_TYPE.getKey(entry.getKey()).toString()), ((ExpirableValue)((Optional)entry.getValue()).get()).serialize(dynamicOps));
        }).collect(Collectors.toMap(Pair::getFirst, Pair::getSecond)));
        return dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("memories"), object));
    }

    private void tickEachSensor(ServerLevel serverLevel, E livingEntity) {
        this.sensors.values().forEach((sensor) -> {
            sensor.tick(serverLevel, livingEntity);
        });
    }

    private void startEachNonRunningBehavior(ServerLevel serverLevel, E livingEntity) {
        long l = serverLevel.getGameTime();
        this.availableBehaviorsByPriority.values().stream().flatMap((map) -> {
            return map.entrySet().stream();
        }).filter((entry) -> {
            return this.activeActivities.contains(entry.getKey());
        }).map(Map.Entry::getValue).flatMap(Collection::stream).filter((behavior) -> {
            return behavior.getStatus() == Behavior.Status.STOPPED;
        }).forEach((behavior) -> {
            behavior.tryStart(serverLevel, livingEntity, l);
        });
    }

    private void tickEachRunningBehavior(ServerLevel serverLevel, E livingEntity) {
        long l = serverLevel.getGameTime();
        this.getRunningBehaviorsStream().forEach((behavior) -> {
            behavior.tickOrStop(serverLevel, livingEntity, l);
        });
    }

    private void expireMemories(ServerLevel serverLevel) {
        this.memories.forEach((memoryModuleType, optional) -> {
            if (optional.isPresent() && ((ExpirableValue)optional.get()).hasExpired(serverLevel.getGameTime())) {
                this.eraseMemory(memoryModuleType);
            }

        });
    }

    private boolean activityRequirementsAreMet(Activity activity) {
        return this.activityRequirements.containsKey(activity) && ((Set)this.activityRequirements.get(activity)).stream().allMatch((pair) -> {
            MemoryModuleType<?> memoryModuleType = (MemoryModuleType)pair.getFirst();
            MemoryStatus memoryStatus = (MemoryStatus)pair.getSecond();
            return this.checkMemory(memoryModuleType, memoryStatus);
        });
    }

    private boolean isEmptyCollection(Object object) {
        return object instanceof Collection && ((Collection)object).isEmpty();
    }

    private ImmutableList<? extends Pair<Integer, ? extends Behavior<? super E>>> createPriorityPairs(int i, ImmutableList<? extends Behavior<? super E>> immutableList) {
        MutableInt mutableInt = new MutableInt(i);
        return (ImmutableList)immutableList.stream().map((behavior) -> {
            return Pair.of(mutableInt.incrementAndGet(), behavior);
        }).collect(ImmutableList.toImmutableList());
    }
}


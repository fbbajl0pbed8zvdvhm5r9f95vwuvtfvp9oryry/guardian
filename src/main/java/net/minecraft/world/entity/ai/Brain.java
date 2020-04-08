package net.minecraft.world.entity.ai;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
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
        Iterator var4 = collection.iterator();

        while(var4.hasNext()) {
            MemoryModuleType<?> memoryModuleType = (MemoryModuleType)var4.next();
            this.memories.put(memoryModuleType, Optional.empty());
        }

        var4 = collection2.iterator();

        while(var4.hasNext()) {
            SensorType<? extends Sensor<? super E>> sensorType = (SensorType)var4.next();
            this.sensors.put(sensorType, sensorType.create());
        }

        var4 = this.sensors.values().iterator();

        while(var4.hasNext()) {
            Sensor<? super E> sensor = (Sensor)var4.next();
            Iterator var6 = sensor.requires().iterator();

            while(var6.hasNext()) {
                MemoryModuleType<?> memoryModuleType2 = (MemoryModuleType)var6.next();
                this.memories.put(memoryModuleType2, Optional.empty());
            }
        }

        var4 = dynamic.get("memories").asMap(Function.identity(), Function.identity()).entrySet().iterator();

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

    public <U> void setMemoryWithExpiry(MemoryModuleType<U> memoryModuleType, U object, long l) {
        this.setMemoryInternal(memoryModuleType, Optional.of(ExpirableValue.of(object, l)));
    }

    public <U> void setMemory(MemoryModuleType<U> memoryModuleType, Optional<? extends U> optional) {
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
    public List<Behavior<? super E>> getRunningBehaviors() {
        List<Behavior<? super E>> list = new ObjectArrayList();
        Iterator var2 = this.availableBehaviorsByPriority.values().iterator();

        while(var2.hasNext()) {
            Map<Activity, Set<Behavior<? super E>>> map = (Map)var2.next();
            Iterator var4 = map.values().iterator();

            while(var4.hasNext()) {
                Set<Behavior<? super E>> set = (Set)var4.next();
                Iterator var6 = set.iterator();

                while(var6.hasNext()) {
                    Behavior<? super E> behavior = (Behavior)var6.next();
                    if (behavior.getStatus() == Behavior.Status.RUNNING) {
                        list.add(behavior);
                    }
                }
            }
        }

        return list;
    }

    public void useDefaultActivity() {
        this.setActiveActivity(this.defaultActivity);
    }

    public Optional<Activity> getActiveNonCoreActivity() {
        Iterator var1 = this.activeActivities.iterator();

        Activity activity;
        do {
            if (!var1.hasNext()) {
                return Optional.empty();
            }

            activity = (Activity)var1.next();
        } while(this.coreActivities.contains(activity));

        return Optional.of(activity);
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
        Iterator var2 = this.activeActivities.iterator();

        while(true) {
            Set set;
            do {
                Activity activity2;
                do {
                    if (!var2.hasNext()) {
                        return;
                    }

                    activity2 = (Activity)var2.next();
                } while(activity2 == activity);

                set = (Set)this.activityMemoriesToEraseWhenStopped.get(activity2);
            } while(set == null);

            Iterator var5 = set.iterator();

            while(var5.hasNext()) {
                MemoryModuleType<?> memoryModuleType = (MemoryModuleType)var5.next();
                this.eraseMemory(memoryModuleType);
            }
        }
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
        Iterator var2 = list.iterator();

        while(var2.hasNext()) {
            Activity activity = (Activity)var2.next();
            if (this.activityRequirementsAreMet(activity)) {
                this.setActiveActivity(activity);
                break;
            }
        }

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

        UnmodifiableIterator var5 = immutableList.iterator();

        while(var5.hasNext()) {
            Pair<Integer, ? extends Behavior<? super E>> pair = (Pair)var5.next();
            ((Set)((Map)this.availableBehaviorsByPriority.computeIfAbsent(pair.getFirst(), (integer) -> {
                return Maps.newHashMap();
            })).computeIfAbsent(activity, (activityx) -> {
                return Sets.newLinkedHashSet();
            })).add(pair.getSecond());
        }

    }

    public boolean isActive(Activity activity) {
        return this.activeActivities.contains(activity);
    }

    public Brain<E> copyWithoutBehaviors() {
        Brain<E> brain = new Brain(this.memories.keySet(), this.sensors.keySet(), new Dynamic(NbtOps.INSTANCE, new CompoundTag()));
        Iterator var2 = this.memories.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> entry = (Map.Entry)var2.next();
            MemoryModuleType<?> memoryModuleType = (MemoryModuleType)entry.getKey();
            if (((Optional)entry.getValue()).isPresent()) {
                brain.memories.put(memoryModuleType, entry.getValue());
            }
        }

        return brain;
    }

    public void tick(ServerLevel serverLevel, E livingEntity) {
        this.forgetOutdatedMemories();
        this.tickSensors(serverLevel, livingEntity);
        this.startEachNonRunningBehavior(serverLevel, livingEntity);
        this.tickEachRunningBehavior(serverLevel, livingEntity);
    }

    private void tickSensors(ServerLevel serverLevel, E livingEntity) {
        Iterator var3 = this.sensors.values().iterator();

        while(var3.hasNext()) {
            Sensor<? super E> sensor = (Sensor)var3.next();
            sensor.tick(serverLevel, livingEntity);
        }

    }

    private void forgetOutdatedMemories() {
        Iterator var1 = this.memories.entrySet().iterator();

        while(var1.hasNext()) {
            Map.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> entry = (Map.Entry)var1.next();
            if (((Optional)entry.getValue()).isPresent()) {
                ExpirableValue<?> expirableValue = (ExpirableValue)((Optional)entry.getValue()).get();
                expirableValue.tick();
                if (expirableValue.hasExpired()) {
                    this.eraseMemory((MemoryModuleType)entry.getKey());
                }
            }
        }

    }

    public void stopAll(ServerLevel serverLevel, E livingEntity) {
        long l = livingEntity.level.getGameTime();
        Iterator var5 = this.getRunningBehaviors().iterator();

        while(var5.hasNext()) {
            Behavior<? super E> behavior = (Behavior)var5.next();
            behavior.doStop(serverLevel, livingEntity, l);
        }

    }

    public <T> T serialize(DynamicOps<T> dynamicOps) {
        ImmutableMap.Builder<T, T> builder = ImmutableMap.builder();
        Iterator var3 = this.memories.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> entry = (Map.Entry)var3.next();
            MemoryModuleType<?> memoryModuleType = (MemoryModuleType)entry.getKey();
            if (((Optional)entry.getValue()).isPresent() && memoryModuleType.getDeserializer().isPresent()) {
                ExpirableValue<?> expirableValue = (ExpirableValue)((Optional)entry.getValue()).get();
                T object = dynamicOps.createString(Registry.MEMORY_MODULE_TYPE.getKey(memoryModuleType).toString());
                T object2 = expirableValue.serialize(dynamicOps);
                builder.put(object, object2);
            }
        }

        return dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("memories"), dynamicOps.createMap(builder.build())));
    }

    private void startEachNonRunningBehavior(ServerLevel serverLevel, E livingEntity) {
        long l = serverLevel.getGameTime();
        Iterator var5 = this.availableBehaviorsByPriority.values().iterator();

        label34:
        while(var5.hasNext()) {
            Map<Activity, Set<Behavior<? super E>>> map = (Map)var5.next();
            Iterator var7 = map.entrySet().iterator();

            while(true) {
                Map.Entry entry;
                Activity activity;
                do {
                    if (!var7.hasNext()) {
                        continue label34;
                    }

                    entry = (Map.Entry)var7.next();
                    activity = (Activity)entry.getKey();
                } while(!this.activeActivities.contains(activity));

                Set<Behavior<? super E>> set = (Set)entry.getValue();
                Iterator var11 = set.iterator();

                while(var11.hasNext()) {
                    Behavior<? super E> behavior = (Behavior)var11.next();
                    if (behavior.getStatus() == Behavior.Status.STOPPED) {
                        behavior.tryStart(serverLevel, livingEntity, l);
                    }
                }
            }
        }

    }

    private void tickEachRunningBehavior(ServerLevel serverLevel, E livingEntity) {
        long l = serverLevel.getGameTime();
        Iterator var5 = this.getRunningBehaviors().iterator();

        while(var5.hasNext()) {
            Behavior<? super E> behavior = (Behavior)var5.next();
            behavior.tickOrStop(serverLevel, livingEntity, l);
        }

    }

    private boolean activityRequirementsAreMet(Activity activity) {
        if (!this.activityRequirements.containsKey(activity)) {
            return false;
        } else {
            Iterator var2 = ((Set)this.activityRequirements.get(activity)).iterator();

            MemoryModuleType memoryModuleType;
            MemoryStatus memoryStatus;
            do {
                if (!var2.hasNext()) {
                    return true;
                }

                Pair<MemoryModuleType<?>, MemoryStatus> pair = (Pair)var2.next();
                memoryModuleType = (MemoryModuleType)pair.getFirst();
                memoryStatus = (MemoryStatus)pair.getSecond();
            } while(this.checkMemory(memoryModuleType, memoryStatus));

            return false;
        }
    }

    private boolean isEmptyCollection(Object object) {
        return object instanceof Collection && ((Collection)object).isEmpty();
    }

    ImmutableList<? extends Pair<Integer, ? extends Behavior<? super E>>> createPriorityPairs(int i, ImmutableList<? extends Behavior<? super E>> immutableList) {
        int j = i;
        ImmutableList.Builder<Pair<Integer, ? extends Behavior<? super E>>> builder = ImmutableList.builder();
        UnmodifiableIterator var5 = immutableList.iterator();

        while(var5.hasNext()) {
            Behavior<? super E> behavior = (Behavior)var5.next();
            builder.add((Object)Pair.of(j++, behavior));
        }

        return builder.build();
    }
}


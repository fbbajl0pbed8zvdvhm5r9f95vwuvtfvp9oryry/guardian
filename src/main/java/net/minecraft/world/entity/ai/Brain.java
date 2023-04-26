package net.minecraft.world.entity.ai;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.memory.ExpirableValue;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.entity.schedule.Schedule;
import org.apache.commons.lang3.mutable.MutableObject;
import org.slf4j.Logger;

public class Brain<E extends LivingEntity> {
    static final Logger LOGGER = LogUtils.getLogger();
    private final Supplier<Codec<Brain<E>>> codec;
    private static final int SCHEDULE_UPDATE_DELAY = 20;
    private final Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> memories = Maps.newHashMap();
    private final Map<SensorType<? extends Sensor<? super E>>, Sensor<? super E>> sensors = Maps.newLinkedHashMap();
    private final Map<Integer, Map<Activity, Set<BehaviorControl<? super E>>>> availableBehaviorsByPriority = Maps.newTreeMap();
    private Schedule schedule;
    private final Map<Activity, Set<Pair<MemoryModuleType<?>, MemoryStatus>>> activityRequirements;
    private final Map<Activity, Set<MemoryModuleType<?>>> activityMemoriesToEraseWhenStopped;
    private Set<Activity> coreActivities;
    private final Set<Activity> activeActivities;
    private Activity defaultActivity;
    private long lastScheduleUpdate;

    public static <E extends LivingEntity> Provider<E> provider(Collection<? extends MemoryModuleType<?>> collection, Collection<? extends SensorType<? extends Sensor<? super E>>> collection2) {
        return new Provider(collection, collection2);
    }

    public static <E extends LivingEntity> Codec<Brain<E>> codec(final Collection<? extends MemoryModuleType<?>> collection, final Collection<? extends SensorType<? extends Sensor<? super E>>> collection2) {
        final MutableObject<Codec<Brain<E>>> mutableObject = new MutableObject();
        mutableObject.setValue((new MapCodec<Brain<E>>() {
            public <T> Stream<T> keys(DynamicOps<T> dynamicOps) {
                return collection.stream().flatMap((memoryModuleType) -> {
                    return memoryModuleType.getCodec().map((codec) -> {
                        return BuiltInRegistries.MEMORY_MODULE_TYPE.getKey(memoryModuleType);
                    }).stream();
                }).map((resourceLocation) -> {
                    return dynamicOps.createString(resourceLocation.toString());
                });
            }

            public <T> DataResult<Brain<E>> decode(DynamicOps<T> dynamicOps, MapLike<T> mapLike) {
                MutableObject<DataResult<ImmutableList.Builder<MemoryValue<?>>>> mutableObjectx = new MutableObject(DataResult.success(ImmutableList.builder()));
                mapLike.entries().forEach((pair) -> {
                    DataResult<MemoryModuleType<?>> dataResult = BuiltInRegistries.MEMORY_MODULE_TYPE.byNameCodec().parse(dynamicOps, pair.getFirst());
                    DataResult<? extends MemoryValue<?>> dataResult2 = dataResult.flatMap((memoryModuleType) -> {
                        return this.captureRead(memoryModuleType, dynamicOps, pair.getSecond());
                    });
                    mutableObjectx.setValue(((DataResult)mutableObjectx.getValue()).apply2(ImmutableList.Builder::add, dataResult2));
                });
                DataResult var10000 = (DataResult)mutableObjectx.getValue();
                Logger var10001 = Brain.LOGGER;
                Objects.requireNonNull(var10001);
                ImmutableList<MemoryValue<?>> immutableList = (ImmutableList)var10000.resultOrPartial(var10001::error).map(ImmutableList.Builder::build).orElseGet(ImmutableList::of);
                Collection var10002 = collection;
                Collection var10003 = collection2;
                MutableObject var10005 = mutableObject;
                Objects.requireNonNull(var10005);
                return DataResult.success(new Brain(var10002, var10003, immutableList, var10005::getValue));
            }

            private <T, U> DataResult<MemoryValue<U>> captureRead(MemoryModuleType<U> memoryModuleType, DynamicOps<T> dynamicOps, T object) {
                return ((DataResult)memoryModuleType.getCodec().map(DataResult::success).orElseGet(() -> {
                    return DataResult.error(() -> {
                        return "No codec for memory: " + memoryModuleType;
                    });
                })).flatMap((codec) -> {
                    return codec.parse(dynamicOps, object);
                }).map((expirableValue) -> {
                    return new MemoryValue(memoryModuleType, Optional.of(expirableValue));
                });
            }

            public <T> RecordBuilder<T> encode(Brain<E> brain, DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
                brain.memories().forEach((memoryValue) -> {
                    memoryValue.serialize(dynamicOps, recordBuilder);
                });
                return recordBuilder;
            }
        }).fieldOf("memories").codec());
        return (Codec)mutableObject.getValue();
    }

    public Brain(Collection<? extends MemoryModuleType<?>> collection, Collection<? extends SensorType<? extends Sensor<? super E>>> collection2, ImmutableList<MemoryValue<?>> immutableList, Supplier<Codec<Brain<E>>> supplier) {
        this.schedule = Schedule.EMPTY;
        this.activityRequirements = Maps.newHashMap();
        this.activityMemoriesToEraseWhenStopped = Maps.newHashMap();
        this.coreActivities = Sets.newHashSet();
        this.activeActivities = Sets.newHashSet();
        this.defaultActivity = Activity.IDLE;
        this.lastScheduleUpdate = -9999L;
        this.codec = supplier;
        Iterator var5 = collection.iterator();

        while(var5.hasNext()) {
            MemoryModuleType<?> memoryModuleType = (MemoryModuleType)var5.next();
            this.memories.put(memoryModuleType, Optional.empty());
        }

        var5 = collection2.iterator();

        while(var5.hasNext()) {
            SensorType<? extends Sensor<? super E>> sensorType = (SensorType)var5.next();
            this.sensors.put(sensorType, sensorType.create());
        }

        var5 = this.sensors.values().iterator();

        while(var5.hasNext()) {
            Sensor<? super E> sensor = (Sensor)var5.next();
            Iterator var7 = sensor.requires().iterator();

            while(var7.hasNext()) {
                MemoryModuleType<?> memoryModuleType2 = (MemoryModuleType)var7.next();
                this.memories.put(memoryModuleType2, Optional.empty());
            }
        }

        UnmodifiableIterator var9 = immutableList.iterator();

        while(var9.hasNext()) {
            MemoryValue<?> memoryValue = (MemoryValue)var9.next();
            memoryValue.setMemoryInternal(this);
        }

    }

    public <T> DataResult<T> serializeStart(DynamicOps<T> dynamicOps) {
        return ((Codec)this.codec.get()).encodeStart(dynamicOps, this);
    }

    Stream<MemoryValue<?>> memories() {
        return this.memories.entrySet().stream().map((entry) -> {
            return Brain.MemoryValue.createUnchecked((MemoryModuleType)entry.getKey(), (Optional)entry.getValue());
        });
    }

    public boolean hasMemoryValue(MemoryModuleType<?> memoryModuleType) {
        return this.checkMemory(memoryModuleType, MemoryStatus.VALUE_PRESENT);
    }

    public void clearMemories() {
        this.memories.keySet().forEach((memoryModuleType) -> {
            this.memories.put(memoryModuleType, Optional.empty());
        });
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

    <U> void setMemoryInternal(MemoryModuleType<U> memoryModuleType, Optional<? extends ExpirableValue<?>> optional) {
        if (this.memories.containsKey(memoryModuleType)) {
            if (optional.isPresent() && this.isEmptyCollection(((ExpirableValue)optional.get()).getValue())) {
                this.eraseMemory(memoryModuleType);
            } else {
                this.memories.put(memoryModuleType, optional);
            }
        }

    }

    public <U> Optional<U> getMemory(MemoryModuleType<U> memoryModuleType) {
        Optional<? extends ExpirableValue<?>> optional = (Optional)this.memories.get(memoryModuleType);
        if (optional == null) {
            throw new IllegalStateException("Unregistered memory fetched: " + memoryModuleType);
        } else {
            return optional.map(ExpirableValue::getValue);
        }
    }

    @Nullable
    public <U> Optional<U> getMemoryInternal(MemoryModuleType<U> memoryModuleType) {
        Optional<? extends ExpirableValue<?>> optional = (Optional)this.memories.get(memoryModuleType);
        return optional == null ? null : optional.map(ExpirableValue::getValue);
    }

    public <U> long getTimeUntilExpiry(MemoryModuleType<U> memoryModuleType) {
        Optional<? extends ExpirableValue<?>> optional = (Optional)this.memories.get(memoryModuleType);
        return (Long)optional.map(ExpirableValue::getTimeToLive).orElse(0L);
    }

    /** @deprecated */
    @Deprecated
    @VisibleForDebug
    public Map<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> getMemories() {
        return this.memories;
    }

    public <U> boolean isMemoryValue(MemoryModuleType<U> memoryModuleType, U object) {
        return !this.hasMemoryValue(memoryModuleType) ? false : this.getMemory(memoryModuleType).filter((object2) -> {
            return object2.equals(object);
        }).isPresent();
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

    /** @deprecated */
    @Deprecated
    @VisibleForDebug
    public Set<Activity> getActiveActivities() {
        return this.activeActivities;
    }

    /** @deprecated */
    @Deprecated
    @VisibleForDebug
    public List<BehaviorControl<? super E>> getRunningBehaviors() {
        List<BehaviorControl<? super E>> list = new ObjectArrayList();
        Iterator var2 = this.availableBehaviorsByPriority.values().iterator();

        while(var2.hasNext()) {
            Map<Activity, Set<BehaviorControl<? super E>>> map = (Map)var2.next();
            Iterator var4 = map.values().iterator();

            while(var4.hasNext()) {
                Set<BehaviorControl<? super E>> set = (Set)var4.next();
                Iterator var6 = set.iterator();

                while(var6.hasNext()) {
                    BehaviorControl<? super E> behaviorControl = (BehaviorControl)var6.next();
                    if (behaviorControl.getStatus() == Behavior.Status.RUNNING) {
                        list.add(behaviorControl);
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

    public void addActivity(Activity activity, int i, ImmutableList<? extends BehaviorControl<? super E>> immutableList) {
        this.addActivity(activity, this.createPriorityPairs(i, immutableList));
    }

    public void addActivityAndRemoveMemoryWhenStopped(Activity activity, int i, ImmutableList<? extends BehaviorControl<? super E>> immutableList, MemoryModuleType<?> memoryModuleType) {
        Set<Pair<MemoryModuleType<?>, MemoryStatus>> set = ImmutableSet.of(Pair.of(memoryModuleType, MemoryStatus.VALUE_PRESENT));
        Set<MemoryModuleType<?>> set2 = ImmutableSet.of(memoryModuleType);
        this.addActivityAndRemoveMemoriesWhenStopped(activity, this.createPriorityPairs(i, immutableList), set, set2);
    }

    public void addActivity(Activity activity, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> immutableList) {
        this.addActivityAndRemoveMemoriesWhenStopped(activity, immutableList, ImmutableSet.of(), Sets.newHashSet());
    }

    public void addActivityWithConditions(Activity activity, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> immutableList, Set<Pair<MemoryModuleType<?>, MemoryStatus>> set) {
        this.addActivityAndRemoveMemoriesWhenStopped(activity, immutableList, set, Sets.newHashSet());
    }

    public void addActivityAndRemoveMemoriesWhenStopped(Activity activity, ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> immutableList, Set<Pair<MemoryModuleType<?>, MemoryStatus>> set, Set<MemoryModuleType<?>> set2) {
        this.activityRequirements.put(activity, set);
        if (!set2.isEmpty()) {
            this.activityMemoriesToEraseWhenStopped.put(activity, set2);
        }

        UnmodifiableIterator var5 = immutableList.iterator();

        while(var5.hasNext()) {
            Pair<Integer, ? extends BehaviorControl<? super E>> pair = (Pair)var5.next();
            ((Set)((Map)this.availableBehaviorsByPriority.computeIfAbsent((Integer)pair.getFirst(), (integer) -> {
                return Maps.newHashMap();
            })).computeIfAbsent(activity, (activityx) -> {
                return Sets.newLinkedHashSet();
            })).add((BehaviorControl)pair.getSecond());
        }

    }

    @VisibleForTesting
    public void removeAllBehaviors() {
        this.availableBehaviorsByPriority.clear();
    }

    public boolean isActive(Activity activity) {
        return this.activeActivities.contains(activity);
    }

    public Brain<E> copyWithoutBehaviors() {
        Brain<E> brain = new Brain(this.memories.keySet(), this.sensors.keySet(), ImmutableList.of(), this.codec);
        Iterator var2 = this.memories.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<MemoryModuleType<?>, Optional<? extends ExpirableValue<?>>> entry = (Map.Entry)var2.next();
            MemoryModuleType<?> memoryModuleType = (MemoryModuleType)entry.getKey();
            if (((Optional)entry.getValue()).isPresent()) {
                brain.memories.put(memoryModuleType, (Optional)entry.getValue());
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
                if (expirableValue.hasExpired()) {
                    this.eraseMemory((MemoryModuleType)entry.getKey());
                }

                expirableValue.tick();
            }
        }

    }

    public void stopAll(ServerLevel serverLevel, E livingEntity) {
        long l = livingEntity.level().getGameTime();
        Iterator var5 = this.getRunningBehaviors().iterator();

        while(var5.hasNext()) {
            BehaviorControl<? super E> behaviorControl = (BehaviorControl)var5.next();
            behaviorControl.doStop(serverLevel, livingEntity, l);
        }

    }

    private void startEachNonRunningBehavior(ServerLevel serverLevel, E livingEntity) {
        long l = serverLevel.getGameTime();
        Iterator var5 = this.availableBehaviorsByPriority.values().iterator();

        label34:
        while(var5.hasNext()) {
            Map<Activity, Set<BehaviorControl<? super E>>> map = (Map)var5.next();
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

                Set<BehaviorControl<? super E>> set = (Set)entry.getValue();
                Iterator var11 = set.iterator();

                while(var11.hasNext()) {
                    BehaviorControl<? super E> behaviorControl = (BehaviorControl)var11.next();
                    if (behaviorControl.getStatus() == Behavior.Status.STOPPED) {
                        behaviorControl.tryStart(serverLevel, livingEntity, l);
                    }
                }
            }
        }

    }

    private void tickEachRunningBehavior(ServerLevel serverLevel, E livingEntity) {
        long l = serverLevel.getGameTime();
        Iterator var5 = this.getRunningBehaviors().iterator();

        while(var5.hasNext()) {
            BehaviorControl<? super E> behaviorControl = (BehaviorControl)var5.next();
            behaviorControl.tickOrStop(serverLevel, livingEntity, l);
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

    ImmutableList<? extends Pair<Integer, ? extends BehaviorControl<? super E>>> createPriorityPairs(int i, ImmutableList<? extends BehaviorControl<? super E>> immutableList) {
        int j = i;
        ImmutableList.Builder<Pair<Integer, ? extends BehaviorControl<? super E>>> builder = ImmutableList.builder();
        UnmodifiableIterator var5 = immutableList.iterator();

        while(var5.hasNext()) {
            BehaviorControl<? super E> behaviorControl = (BehaviorControl)var5.next();
            builder.add((Object)Pair.of(j++, behaviorControl));
        }

        return builder.build();
    }

    public static final class Provider<E extends LivingEntity> {
        private final Collection<? extends MemoryModuleType<?>> memoryTypes;
        private final Collection<? extends SensorType<? extends Sensor<? super E>>> sensorTypes;
        private final Codec<Brain<E>> codec;

        Provider(Collection<? extends MemoryModuleType<?>> collection, Collection<? extends SensorType<? extends Sensor<? super E>>> collection2) {
            this.memoryTypes = collection;
            this.sensorTypes = collection2;
            this.codec = Brain.codec(collection, collection2);
        }

        public Brain<E> makeBrain(Dynamic<?> dynamic) {
            DataResult var10000 = this.codec.parse(dynamic);
            Logger var10001 = Brain.LOGGER;
            Objects.requireNonNull(var10001);
            return (Brain)var10000.resultOrPartial(var10001::error).orElseGet(() -> {
                return new Brain(this.memoryTypes, this.sensorTypes, ImmutableList.of(), () -> {
                    return this.codec;
                });
            });
        }
    }

    private static final class MemoryValue<U> {
        private final MemoryModuleType<U> type;
        private final Optional<? extends ExpirableValue<U>> value;

        static <U> MemoryValue<U> createUnchecked(MemoryModuleType<U> memoryModuleType, Optional<? extends ExpirableValue<?>> optional) {
            return new MemoryValue(memoryModuleType, optional);
        }

        MemoryValue(MemoryModuleType<U> memoryModuleType, Optional<? extends ExpirableValue<U>> optional) {
            this.type = memoryModuleType;
            this.value = optional;
        }

        void setMemoryInternal(Brain<?> brain) {
            brain.setMemoryInternal(this.type, this.value);
        }

        public <T> void serialize(DynamicOps<T> dynamicOps, RecordBuilder<T> recordBuilder) {
            this.type.getCodec().ifPresent((codec) -> {
                this.value.ifPresent((expirableValue) -> {
                    recordBuilder.add(BuiltInRegistries.MEMORY_MODULE_TYPE.byNameCodec().encodeStart(dynamicOps, this.type), codec.encodeStart(dynamicOps, expirableValue));
                });
            });
        }
    }
}


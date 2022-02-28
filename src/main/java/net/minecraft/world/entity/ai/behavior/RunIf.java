package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class RunIf<E extends LivingEntity> extends Behavior<E> {
    private final Predicate<E> predicate;
    private final Behavior<? super E> wrappedBehavior;
    private final boolean checkWhileRunningAlso;

    public RunIf(
        Map<MemoryModuleType<?>, MemoryStatus> behaviorConditions, Predicate<E> predicate, Behavior<? super E> wrappedBehavior, boolean checkWhileRunningAlso
    ) {
        super(mergeMaps(behaviorConditions, wrappedBehavior.entryCondition));
        this.predicate = predicate;
        this.wrappedBehavior = wrappedBehavior;
        this.checkWhileRunningAlso = checkWhileRunningAlso;
    }

    private static Map<MemoryModuleType<?>, MemoryStatus> mergeMaps(Map<MemoryModuleType<?>, MemoryStatus> map, Map<MemoryModuleType<?>, MemoryStatus> other) {
        Map<MemoryModuleType<?>, MemoryStatus> map2 = Maps.newHashMap();
        map2.putAll(map);
        map2.putAll(other);
        return map2;
    }

    public RunIf(Predicate<E> predicate, Behavior<? super E> wrappedBehavior, boolean checkWhileRunningAlso) {
        this(ImmutableMap.of(), predicate, wrappedBehavior, checkWhileRunningAlso);
    }

    public RunIf(Predicate<E> predicate, Behavior<? super E> wrappedBehavior) {
        this(ImmutableMap.of(), predicate, wrappedBehavior, false);
    }

    public RunIf(Map<MemoryModuleType<?>, MemoryStatus> entryConditions, Behavior<? super E> wrappedBehavior) {
        this(entryConditions, pred -> true, wrappedBehavior, false);
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, E owner) {
        return this.predicate.test(owner) && this.wrappedBehavior.checkExtraStartConditions(level, owner);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E entity, long gameTime) {
        return this.checkWhileRunningAlso && this.predicate.test(entity) && this.wrappedBehavior.canStillUse(level, entity, gameTime);
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        this.wrappedBehavior.start(level, entity, gameTime);
    }

    @Override
    protected void tick(ServerLevel level, E owner, long gameTime) {
        this.wrappedBehavior.tick(level, owner, gameTime);
    }

    @Override
    protected void stop(ServerLevel level, E entity, long gameTime) {
        this.wrappedBehavior.stop(level, entity, gameTime);
    }

    @Override
    public String toString() {
        return "RunIf: " + this.wrappedBehavior;
    }
}


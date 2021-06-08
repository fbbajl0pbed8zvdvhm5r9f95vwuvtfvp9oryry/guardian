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

    public RunIf(Map<MemoryModuleType<?>, MemoryStatus> map, Predicate<E> predicate, Behavior<? super E> behavior, boolean bl) {
        super(mergeMaps(map, behavior.entryCondition));
        this.predicate = predicate;
        this.wrappedBehavior = behavior;
        this.checkWhileRunningAlso = bl;
    }

    private static Map<MemoryModuleType<?>, MemoryStatus> mergeMaps(Map<MemoryModuleType<?>, MemoryStatus> map, Map<MemoryModuleType<?>, MemoryStatus> map2) {
        Map<MemoryModuleType<?>, MemoryStatus> map3 = Maps.newHashMap();
        map3.putAll(map);
        map3.putAll(map2);
        return map3;
    }

    public RunIf(Predicate<E> predicate, Behavior<? super E> behavior, boolean bl) {
        this(ImmutableMap.of(), predicate, behavior, bl);
    }

    public RunIf(Predicate<E> predicate, Behavior<? super E> behavior) {
        this(ImmutableMap.of(), predicate, behavior, false);
    }

    public RunIf(Map<MemoryModuleType<?>, MemoryStatus> map, Behavior<? super E> behavior) {
        this(map, livingEntity -> true, behavior, false);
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


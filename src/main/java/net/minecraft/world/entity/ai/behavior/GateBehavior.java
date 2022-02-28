package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class GateBehavior<E extends LivingEntity> extends Behavior<E> {
    private final Set<MemoryModuleType<?>> exitErasedMemories;
    private final GateBehavior.OrderPolicy orderPolicy;
    private final GateBehavior.RunningPolicy runningPolicy;
    private final ShufflingList<Behavior<? super E>> behaviors = new ShufflingList<>();

    public GateBehavior(
        Map<MemoryModuleType<?>, MemoryStatus> entryCondition,
        Set<MemoryModuleType<?>> exitErasedMemories,
        GateBehavior.OrderPolicy orderPolicy,
        GateBehavior.RunningPolicy runningPolicy,
        List<Pair<Behavior<? super E>, Integer>> durations
    ) {
        super(entryCondition);
        this.exitErasedMemories = exitErasedMemories;
        this.orderPolicy = orderPolicy;
        this.runningPolicy = runningPolicy;
        durations.forEach(pair -> this.behaviors.add(pair.getFirst(), pair.getSecond()));
    }

    @Override
    protected boolean canStillUse(ServerLevel level, E entity, long gameTime) {
        return this.behaviors
            .stream()
            .filter(behaviour -> behaviour.getStatus() == Behavior.Status.RUNNING)
            .anyMatch(behaviour -> behaviour.canStillUse(level, entity, gameTime));
    }

    @Override
    protected boolean timedOut(long gameTime) {
        return false;
    }

    @Override
    protected void start(ServerLevel level, E entity, long gameTime) {
        this.orderPolicy.apply(this.behaviors);
        this.runningPolicy.apply(this.behaviors.stream(), level, entity, gameTime);
    }

    @Override
    protected void tick(ServerLevel level, E owner, long gameTime) {
        this.behaviors
            .stream()
            .filter(behaviour -> behaviour.getStatus() == Behavior.Status.RUNNING)
            .forEach(behaviour -> behaviour.tickOrStop(level, owner, gameTime));
    }

    @Override
    protected void stop(ServerLevel level, E entity, long gameTime) {
        this.behaviors
            .stream()
            .filter(behaviour -> behaviour.getStatus() == Behavior.Status.RUNNING)
            .forEach(behaviour -> behaviour.doStop(level, entity, gameTime));
        this.exitErasedMemories.forEach(entity.getBrain()::eraseMemory);
    }

    @Override
    public String toString() {
        Set<? extends Behavior<? super E>> set = this.behaviors
            .stream()
            .filter(behaviour -> behaviour.getStatus() == Behavior.Status.RUNNING)
            .collect(Collectors.toSet());
        return "(" + this.getClass().getSimpleName() + "): " + set;
    }

    public enum OrderPolicy {
        ORDERED(consumer -> {}),
        SHUFFLED(ShufflingList::shuffle);

        private final Consumer<ShufflingList<?>> consumer;

        OrderPolicy(Consumer<ShufflingList<?>> consumer) {
            this.consumer = consumer;
        }

        public void apply(ShufflingList<?> list) {
            this.consumer.accept(list);
        }
    }

    public enum RunningPolicy {
        RUN_ONE {
            @Override
            public <E extends LivingEntity> void apply(Stream<Behavior<? super E>> behaviors, ServerLevel level, E owner, long gameTime) {
                behaviors.filter(behaviour -> behaviour.getStatus() == Behavior.Status.STOPPED)
                    .filter(behaviour -> behaviour.tryStart(level, owner, gameTime))
                    .findFirst();
            }
        },
        TRY_ALL {
            @Override
            public <E extends LivingEntity> void apply(Stream<Behavior<? super E>> behaviors, ServerLevel level, E owner, long gameTime) {
                behaviors.filter(behaviour -> behaviour.getStatus() == Behavior.Status.STOPPED)
                    .forEach(behaviour -> behaviour.tryStart(level, owner, gameTime));
            }
        };

        public abstract <E extends LivingEntity> void apply(Stream<Behavior<? super E>> behaviors, ServerLevel level, E owner, long gameTime);
    }
}


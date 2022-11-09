package net.minecraft.world.entity.ai.behavior;

import com.mojang.datafixers.util.Pair;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public class GateBehavior<E extends LivingEntity> implements BehaviorControl<E> {
    private final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private final Set<MemoryModuleType<?>> exitErasedMemories;
    private final OrderPolicy orderPolicy;
    private final RunningPolicy runningPolicy;
    private final ShufflingList<BehaviorControl<? super E>> behaviors = new ShufflingList();
    private Behavior.Status status;

    public GateBehavior(Map<MemoryModuleType<?>, MemoryStatus> map, Set<MemoryModuleType<?>> set, OrderPolicy orderPolicy, RunningPolicy runningPolicy, List<Pair<? extends BehaviorControl<? super E>, Integer>> list) {
        this.status = Behavior.Status.STOPPED;
        this.entryCondition = map;
        this.exitErasedMemories = set;
        this.orderPolicy = orderPolicy;
        this.runningPolicy = runningPolicy;
        list.forEach((pair) -> {
            this.behaviors.add((BehaviorControl)pair.getFirst(), (Integer)pair.getSecond());
        });
    }

    public Behavior.Status getStatus() {
        return this.status;
    }

    private boolean hasRequiredMemories(E livingEntity) {
        Iterator var2 = this.entryCondition.entrySet().iterator();

        MemoryModuleType memoryModuleType;
        MemoryStatus memoryStatus;
        do {
            if (!var2.hasNext()) {
                return true;
            }

            Map.Entry<MemoryModuleType<?>, MemoryStatus> entry = (Map.Entry)var2.next();
            memoryModuleType = (MemoryModuleType)entry.getKey();
            memoryStatus = (MemoryStatus)entry.getValue();
        } while(livingEntity.getBrain().checkMemory(memoryModuleType, memoryStatus));

        return false;
    }

    public final boolean tryStart(ServerLevel serverLevel, E livingEntity, long l) {
        if (this.hasRequiredMemories(livingEntity)) {
            this.status = Behavior.Status.RUNNING;
            this.orderPolicy.apply(this.behaviors);
            this.runningPolicy.apply(this.behaviors.stream(), serverLevel, livingEntity, l);
            return true;
        } else {
            return false;
        }
    }

    public final void tickOrStop(ServerLevel serverLevel, E livingEntity, long l) {
        this.behaviors.stream().filter((behaviorControl) -> {
            return behaviorControl.getStatus() == Behavior.Status.RUNNING;
        }).forEach((behaviorControl) -> {
            behaviorControl.tickOrStop(serverLevel, livingEntity, l);
        });
        if (this.behaviors.stream().noneMatch((behaviorControl) -> {
            return behaviorControl.getStatus() == Behavior.Status.RUNNING;
        })) {
            this.doStop(serverLevel, livingEntity, l);
        }

    }

    public final void doStop(ServerLevel serverLevel, E livingEntity, long l) {
        this.status = Behavior.Status.STOPPED;
        this.behaviors.stream().filter((behaviorControl) -> {
            return behaviorControl.getStatus() == Behavior.Status.RUNNING;
        }).forEach((behaviorControl) -> {
            behaviorControl.doStop(serverLevel, livingEntity, l);
        });
        Set var10000 = this.exitErasedMemories;
        Brain var10001 = livingEntity.getBrain();
        Objects.requireNonNull(var10001);
        var10000.forEach(var10001::eraseMemory);
    }

    public String debugString() {
        return this.getClass().getSimpleName();
    }

    public String toString() {
        Set<? extends BehaviorControl<? super E>> set = (Set)this.behaviors.stream().filter((behaviorControl) -> {
            return behaviorControl.getStatus() == Behavior.Status.RUNNING;
        }).collect(Collectors.toSet());
        String var10000 = this.getClass().getSimpleName();
        return "(" + var10000 + "): " + set;
    }

    public static enum OrderPolicy {
        ORDERED((shufflingList) -> {
        }),
        SHUFFLED(ShufflingList::shuffle);

        private final Consumer<ShufflingList<?>> consumer;

        private OrderPolicy(Consumer consumer) {
            this.consumer = consumer;
        }

        public void apply(ShufflingList<?> shufflingList) {
            this.consumer.accept(shufflingList);
        }
    }

    public static enum RunningPolicy {
        RUN_ONE {
            public <E extends LivingEntity> void apply(Stream<BehaviorControl<? super E>> stream, ServerLevel serverLevel, E livingEntity, long l) {
                stream.filter((behaviorControl) -> {
                    return behaviorControl.getStatus() == Behavior.Status.STOPPED;
                }).filter((behaviorControl) -> {
                    return behaviorControl.tryStart(serverLevel, livingEntity, l);
                }).findFirst();
            }
        },
        TRY_ALL {
            public <E extends LivingEntity> void apply(Stream<BehaviorControl<? super E>> stream, ServerLevel serverLevel, E livingEntity, long l) {
                stream.filter((behaviorControl) -> {
                    return behaviorControl.getStatus() == Behavior.Status.STOPPED;
                }).forEach((behaviorControl) -> {
                    behaviorControl.tryStart(serverLevel, livingEntity, l);
                });
            }
        };

        public abstract <E extends LivingEntity> void apply(Stream<BehaviorControl<? super E>> var1, ServerLevel var2, E var3, long var4);
    }
}


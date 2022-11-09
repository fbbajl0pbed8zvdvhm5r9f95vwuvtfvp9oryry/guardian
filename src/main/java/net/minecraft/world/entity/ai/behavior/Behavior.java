package net.minecraft.world.entity.ai.behavior;

import java.util.Iterator;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;

public abstract class Behavior<E extends LivingEntity> implements BehaviorControl<E> {
    public static final int DEFAULT_DURATION = 60;
    protected final Map<MemoryModuleType<?>, MemoryStatus> entryCondition;
    private Status status;
    private long endTimestamp;
    private final int minDuration;
    private final int maxDuration;

    public Behavior(Map<MemoryModuleType<?>, MemoryStatus> map) {
        this(map, 60);
    }

    public Behavior(Map<MemoryModuleType<?>, MemoryStatus> map, int i) {
        this(map, i, i);
    }

    public Behavior(Map<MemoryModuleType<?>, MemoryStatus> map, int i, int j) {
        this.status = Behavior.Status.STOPPED;
        this.minDuration = i;
        this.maxDuration = j;
        this.entryCondition = map;
    }

    public Status getStatus() {
        return this.status;
    }

    public final boolean tryStart(ServerLevel serverLevel, E livingEntity, long l) {
        if (this.hasRequiredMemories(livingEntity) && this.checkExtraStartConditions(serverLevel, livingEntity)) {
            this.status = Behavior.Status.RUNNING;
            int i = this.minDuration + serverLevel.getRandom().nextInt(this.maxDuration + 1 - this.minDuration);
            this.endTimestamp = l + (long)i;
            this.start(serverLevel, livingEntity, l);
            return true;
        } else {
            return false;
        }
    }

    protected void start(ServerLevel serverLevel, E livingEntity, long l) {
    }

    public final void tickOrStop(ServerLevel serverLevel, E livingEntity, long l) {
        if (!this.timedOut(l) && this.canStillUse(serverLevel, livingEntity, l)) {
            this.tick(serverLevel, livingEntity, l);
        } else {
            this.doStop(serverLevel, livingEntity, l);
        }

    }

    protected void tick(ServerLevel serverLevel, E livingEntity, long l) {
    }

    public final void doStop(ServerLevel serverLevel, E livingEntity, long l) {
        this.status = Behavior.Status.STOPPED;
        this.stop(serverLevel, livingEntity, l);
    }

    protected void stop(ServerLevel serverLevel, E livingEntity, long l) {
    }

    protected boolean canStillUse(ServerLevel serverLevel, E livingEntity, long l) {
        return false;
    }

    protected boolean timedOut(long l) {
        return l > this.endTimestamp;
    }

    protected boolean checkExtraStartConditions(ServerLevel serverLevel, E livingEntity) {
        return true;
    }

    public String debugString() {
        return this.getClass().getSimpleName();
    }

    protected boolean hasRequiredMemories(E livingEntity) {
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

    public static enum Status {
        STOPPED,
        RUNNING;
    }
}


package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.Villager;

public class StrollToPoiList extends Behavior<Villager> {
    private final MemoryModuleType<List<GlobalPos>> strollToMemoryType;
    private final MemoryModuleType<GlobalPos> mustBeCloseToMemoryType;
    private final float speedModifier;
    private final int closeEnoughDist;
    private final int maxDistanceFromPoi;
    private long nextOkStartTime;
    @Nullable
    private GlobalPos targetPos;

    public StrollToPoiList(
        MemoryModuleType<List<GlobalPos>> strollMemoryType,
        float speedModifier,
        int closeEnoughDist,
        int maxDistanceFromPoi,
        MemoryModuleType<GlobalPos> mustBeCloseToMemoryType
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.WALK_TARGET,
                MemoryStatus.REGISTERED,
                strollMemoryType,
                MemoryStatus.VALUE_PRESENT,
                mustBeCloseToMemoryType,
                MemoryStatus.VALUE_PRESENT
            )
        );
        this.strollToMemoryType = strollMemoryType;
        this.speedModifier = speedModifier;
        this.closeEnoughDist = closeEnoughDist;
        this.maxDistanceFromPoi = maxDistanceFromPoi;
        this.mustBeCloseToMemoryType = mustBeCloseToMemoryType;
    }

    protected boolean checkExtraStartConditions(ServerLevel level, Villager owner) {
        Optional<List<GlobalPos>> optional = owner.getBrain().getMemory(this.strollToMemoryType);
        Optional<GlobalPos> optional2 = owner.getBrain().getMemory(this.mustBeCloseToMemoryType);
        if (optional.isPresent() && optional2.isPresent()) {
            List<GlobalPos> list = optional.get();
            if (!list.isEmpty()) {
                this.targetPos = list.get(level.getRandom().nextInt(list.size()));
                return this.targetPos != null
                    && level.dimension() == this.targetPos.dimension()
                    && optional2.get().pos().closerToCenterThan(owner.position(), this.maxDistanceFromPoi);
            }
        }

        return false;
    }

    protected void start(ServerLevel level, Villager entity, long gameTime) {
        if (gameTime > this.nextOkStartTime && this.targetPos != null) {
            entity.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(this.targetPos.pos(), this.speedModifier, this.closeEnoughDist));
            this.nextOkStartTime = gameTime + 100L;
        }
    }
}


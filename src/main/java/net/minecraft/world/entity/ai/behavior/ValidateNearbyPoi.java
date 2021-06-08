package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.protocol.game.DebugPackets;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ValidateNearbyPoi extends Behavior<LivingEntity> {
    private static final int MAX_DISTANCE = 16;
    private final MemoryModuleType<GlobalPos> memoryType;
    private final Predicate<PoiType> poiPredicate;

    public ValidateNearbyPoi(PoiType poiType, MemoryModuleType<GlobalPos> memoryModuleType) {
        super(ImmutableMap.of(memoryModuleType, MemoryStatus.VALUE_PRESENT));
        this.poiPredicate = poiType.getPredicate();
        this.memoryType = memoryModuleType;
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        GlobalPos globalPos = owner.getBrain().getMemory(this.memoryType).get();
        return level.dimension() == globalPos.dimension() && globalPos.pos().closerThan(owner.position(), 16.0);
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long gameTime) {
        Brain<?> brain = entity.getBrain();
        GlobalPos globalPos = brain.getMemory(this.memoryType).get();
        BlockPos blockPos = globalPos.pos();
        ServerLevel serverLevel = level.getServer().getLevel(globalPos.dimension());
        if (serverLevel == null || this.poiDoesntExist(serverLevel, blockPos)) {
            brain.eraseMemory(this.memoryType);
        } else if (this.bedIsOccupied(serverLevel, blockPos, entity)) {
            brain.eraseMemory(this.memoryType);
            level.getPoiManager().release(blockPos);
            DebugPackets.sendPoiTicketCountPacket(level, blockPos);
        }
    }

    private boolean bedIsOccupied(ServerLevel serverLevel, BlockPos blockPos, LivingEntity livingEntity) {
        BlockState blockState = serverLevel.getBlockState(blockPos);
        return blockState.is(BlockTags.BEDS) && blockState.getValue(BedBlock.OCCUPIED) && !livingEntity.isSleeping();
    }

    private boolean poiDoesntExist(ServerLevel serverLevel, BlockPos blockPos) {
        return !serverLevel.getPoiManager().exists(blockPos, this.poiPredicate);
    }
}


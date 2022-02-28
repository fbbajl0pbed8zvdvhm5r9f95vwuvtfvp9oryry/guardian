package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;

public class InteractWithDoor extends Behavior<LivingEntity> {
    private static final int COOLDOWN_BEFORE_RERUNNING_IN_SAME_NODE = 20;
    private static final double SKIP_CLOSING_DOOR_IF_FURTHER_AWAY_THAN = 2.0;
    private static final double MAX_DISTANCE_TO_HOLD_DOOR_OPEN_FOR_OTHER_MOBS = 2.0;
    @Nullable
    private Node lastCheckedNode;
    private int remainingCooldown;

    public InteractWithDoor() {
        super(ImmutableMap.of(MemoryModuleType.PATH, MemoryStatus.VALUE_PRESENT, MemoryModuleType.DOORS_TO_CLOSE, MemoryStatus.REGISTERED));
    }

    @Override
    protected boolean checkExtraStartConditions(ServerLevel level, LivingEntity owner) {
        Path path = owner.getBrain().getMemory(MemoryModuleType.PATH).get();
        if (!path.notStarted() && !path.isDone()) {
            if (!Objects.equals(this.lastCheckedNode, path.getNextNode())) {
                this.remainingCooldown = 20;
                return true;
            }

            if (this.remainingCooldown > 0) {
                this.remainingCooldown--;
            }

            return this.remainingCooldown == 0;
        } else {
            return false;
        }
    }

    @Override
    protected void start(ServerLevel level, LivingEntity entity, long gameTime) {
        Path path = entity.getBrain().getMemory(MemoryModuleType.PATH).get();
        this.lastCheckedNode = path.getNextNode();
        Node node = path.getPreviousNode();
        Node node2 = path.getNextNode();
        BlockPos blockPos = node.asBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.is(BlockTags.WOODEN_DOORS, blockStateBase -> blockStateBase.getBlock() instanceof DoorBlock)) {
            DoorBlock doorBlock = (DoorBlock)blockState.getBlock();
            if (!doorBlock.isOpen(blockState)) {
                doorBlock.setOpen(entity, level, blockState, blockPos, true);
            }

            this.rememberDoorToClose(level, entity, blockPos);
        }

        BlockPos blockPos2 = node2.asBlockPos();
        BlockState blockState2 = level.getBlockState(blockPos2);
        if (blockState2.is(BlockTags.WOODEN_DOORS, blockStateBase -> blockStateBase.getBlock() instanceof DoorBlock)) {
            DoorBlock doorBlock2 = (DoorBlock)blockState2.getBlock();
            if (!doorBlock2.isOpen(blockState2)) {
                doorBlock2.setOpen(entity, level, blockState2, blockPos2, true);
                this.rememberDoorToClose(level, entity, blockPos2);
            }
        }

        closeDoorsThatIHaveOpenedOrPassedThrough(level, entity, node, node2);
    }

    public static void closeDoorsThatIHaveOpenedOrPassedThrough(ServerLevel serverLevel, LivingEntity livingEntity, @Nullable Node node, @Nullable Node node2) {
        Brain<?> brain = livingEntity.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.DOORS_TO_CLOSE)) {
            Iterator<GlobalPos> iterator = brain.getMemory(MemoryModuleType.DOORS_TO_CLOSE).get().iterator();

            while (iterator.hasNext()) {
                GlobalPos globalPos = iterator.next();
                BlockPos blockPos = globalPos.pos();
                if ((node == null || !node.asBlockPos().equals(blockPos)) && (node2 == null || !node2.asBlockPos().equals(blockPos))) {
                    if (isDoorTooFarAway(serverLevel, livingEntity, globalPos)) {
                        iterator.remove();
                    } else {
                        BlockState blockState = serverLevel.getBlockState(blockPos);
                        if (!blockState.is(BlockTags.WOODEN_DOORS, blockStateBase -> blockStateBase.getBlock() instanceof DoorBlock)) {
                            iterator.remove();
                        } else {
                            DoorBlock doorBlock = (DoorBlock)blockState.getBlock();
                            if (!doorBlock.isOpen(blockState)) {
                                iterator.remove();
                            } else if (areOtherMobsComingThroughDoor(serverLevel, livingEntity, blockPos)) {
                                iterator.remove();
                            } else {
                                doorBlock.setOpen(livingEntity, serverLevel, blockState, blockPos, false);
                                iterator.remove();
                            }
                        }
                    }
                }
            }
        }
    }

    private static boolean areOtherMobsComingThroughDoor(ServerLevel level, LivingEntity entity, BlockPos pos) {
        Brain<?> brain = entity.getBrain();
        return !brain.hasMemoryValue(MemoryModuleType.NEAREST_LIVING_ENTITIES)
            ? false
            : brain.getMemory(MemoryModuleType.NEAREST_LIVING_ENTITIES)
                .get()
                .stream()
                .filter(livingEntity2 -> livingEntity2.getType() == entity.getType())
                .filter(livingEntity -> pos.closerToCenterThan(livingEntity.position(), 2.0))
                .anyMatch(livingEntity -> isMobComingThroughDoor(level, livingEntity, pos));
    }

    private static boolean isMobComingThroughDoor(ServerLevel level, LivingEntity entity, BlockPos pos) {
        if (!entity.getBrain().hasMemoryValue(MemoryModuleType.PATH)) {
            return false;
        }

        Path path = entity.getBrain().getMemory(MemoryModuleType.PATH).get();
        if (path.isDone()) {
            return false;
        }

        Node node = path.getPreviousNode();
        if (node == null) {
            return false;
        }

        Node node2 = path.getNextNode();
        return pos.equals(node.asBlockPos()) || pos.equals(node2.asBlockPos());
    }

    private static boolean isDoorTooFarAway(ServerLevel level, LivingEntity entity, GlobalPos pos) {
        return pos.dimension() != level.dimension() || !pos.pos().closerToCenterThan(entity.position(), 2.0);
    }

    private void rememberDoorToClose(ServerLevel serverLevel, LivingEntity livingEntity, BlockPos blockPos) {
        Brain<?> brain = livingEntity.getBrain();
        GlobalPos globalPos = GlobalPos.of(serverLevel.dimension(), blockPos);
        if (brain.getMemory(MemoryModuleType.DOORS_TO_CLOSE).isPresent()) {
            brain.getMemory(MemoryModuleType.DOORS_TO_CLOSE).get().add(globalPos);
        } else {
            brain.setMemory(MemoryModuleType.DOORS_TO_CLOSE, Sets.newHashSet(globalPos));
        }
    }
}


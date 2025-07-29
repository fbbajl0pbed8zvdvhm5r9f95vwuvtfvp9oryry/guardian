package net.minecraft.world.entity.ai.behavior;

import com.google.common.collect.ImmutableMap;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.function.TriConsumer;

public class TransportItemsBetweenContainers extends Behavior<PathfinderMob> {
    public static final int TARGET_INTERACTION_TIME = 60;
    private static final int VISITED_POSITIONS_MEMORY_TIME = 6000;
    private static final int TRANSPORTED_ITEM_MAX_STACK_SIZE = 16;
    private static final int MAX_VISITED_POSITIONS = 10;
    private static final int IDLE_COOLDOWN = 140;
    private static final double CLOSE_ENOUGH_TO_START_QUEUING_DISTANCE = 3.0;
    private static final double CLOSE_ENOUGH_TO_START_INTERACTING_WITH_TARGET_DISTANCE = 0.2;
    private static final double CLOSE_ENOUGH_TO_GIVE_UP_UNREACHABLE_TARGET_DISTANCE = 0.5;
    private final float speedModifier;
    private final int horizontalSearchDistance;
    private final int verticalSearchDistance;
    private final Predicate<BlockState> sourceBlockType;
    private final Predicate<BlockState> destinationBlockType;
    private final Predicate<TransportItemsBetweenContainers.TransportItemTarget> shouldQueueForTarget;
    private final Consumer<PathfinderMob> onStartTravelling;
    private final Map<TransportItemsBetweenContainers.ContainerInteractionState, TransportItemsBetweenContainers.OnTargetReachedInteraction> onTargetInteractionActions;
    @Nullable
    private TransportItemsBetweenContainers.TransportItemTarget target = null;
    private TransportItemsBetweenContainers.TransportItemState state;
    @Nullable
    private TransportItemsBetweenContainers.ContainerInteractionState interactionState;
    private int ticksSinceReachingTarget;

    public TransportItemsBetweenContainers(
        float f,
        Predicate<BlockState> predicate,
        Predicate<BlockState> predicate2,
        int i,
        int j,
        Map<TransportItemsBetweenContainers.ContainerInteractionState, TransportItemsBetweenContainers.OnTargetReachedInteraction> map,
        Consumer<PathfinderMob> consumer,
        Predicate<TransportItemsBetweenContainers.TransportItemTarget> predicate3
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.VISITED_BLOCK_POSITIONS,
                MemoryStatus.REGISTERED,
                MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS,
                MemoryStatus.VALUE_ABSENT,
                MemoryModuleType.IS_PANICKING,
                MemoryStatus.VALUE_ABSENT
            )
        );
        this.speedModifier = f;
        this.sourceBlockType = predicate;
        this.destinationBlockType = predicate2;
        this.horizontalSearchDistance = i;
        this.verticalSearchDistance = j;
        this.onStartTravelling = consumer;
        this.shouldQueueForTarget = predicate3;
        this.onTargetInteractionActions = map;
        this.state = TransportItemsBetweenContainers.TransportItemState.TRAVELLING;
    }

    protected boolean canStillUse(ServerLevel serverLevel, PathfinderMob pathfinderMob, long l) {
        return pathfinderMob.getBrain().getMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS).isEmpty() && !pathfinderMob.isPanicking();
    }

    @Override
    protected boolean timedOut(long l) {
        return false;
    }

    protected void tick(ServerLevel serverLevel, PathfinderMob pathfinderMob, long l) {
        this.tryEnsureTargetPosExists(serverLevel, pathfinderMob);
        if (this.target == null) {
            this.stop(serverLevel, pathfinderMob, l);
        } else {
            if (this.state.equals(TransportItemsBetweenContainers.TransportItemState.QUEUING)) {
                this.onQueuingForTarget(this.target, serverLevel, pathfinderMob);
            }

            if (this.state.equals(TransportItemsBetweenContainers.TransportItemState.TRAVELLING)) {
                this.onTravelToTarget(this.target, serverLevel, pathfinderMob);
            }

            if (this.state.equals(TransportItemsBetweenContainers.TransportItemState.INTERACTING)) {
                this.onReachedTarget(this.target, pathfinderMob);
            }
        }
    }

    private void tryEnsureTargetPosExists(ServerLevel serverLevel, PathfinderMob pathfinderMob) {
        if (!this.hasValidTarget(serverLevel, pathfinderMob)) {
            this.stopTargetingCurrentTarget();
            Optional<TransportItemsBetweenContainers.TransportItemTarget> optional = this.getTargetBlockPosition(serverLevel, pathfinderMob);
            if (optional.isPresent()) {
                this.target = optional.get();
                this.onStartTravelling(pathfinderMob);
                this.setVisitedBlockPos(pathfinderMob, serverLevel, this.target.pos);
                this.walkTowardsTarget(pathfinderMob);
            } else {
                this.enterCooldownAfterNoMatchingTargetFound(pathfinderMob);
            }
        }
    }

    private void onQueuingForTarget(TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level, PathfinderMob pathfinderMob) {
        if (!this.isAnotherMobInteractingWithTarget(transportItemTarget, level)) {
            this.resumeTravelling(pathfinderMob);
        }
    }

    protected void onTravelToTarget(TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level, PathfinderMob pathfinderMob) {
        if (this.isWithinTargetDistance(3.0, transportItemTarget, level, pathfinderMob, false)
            && this.isAnotherMobInteractingWithTarget(transportItemTarget, level)) {
            this.startQueuing(pathfinderMob);
        } else if (this.isWithinTargetDistance(0.2, transportItemTarget, level, pathfinderMob, false)) {
            this.startOnReachedTargetInteraction(transportItemTarget, pathfinderMob);
        } else if (this.shouldGiveUpOnCurrentTarget(transportItemTarget, level, pathfinderMob)) {
            this.stopTargetingCurrentTarget();
        } else {
            this.walkTowardsTarget(pathfinderMob);
        }
    }

    protected void onReachedTarget(TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, PathfinderMob pathfinderMob) {
        this.ticksSinceReachingTarget++;
        this.onTargetInteraction(transportItemTarget, pathfinderMob);
        if (this.ticksSinceReachingTarget >= 60) {
            this.doReachedTargetInteraction(
                pathfinderMob,
                transportItemTarget.container,
                this::pickUpItems,
                (pathfinderMobx, container) -> this.stopTargetingCurrentTarget(),
                this::putDownItem,
                (pathfinderMobx, container) -> this.stopTargetingCurrentTarget()
            );
            this.onStartTravelling(pathfinderMob);
        }
    }

    private void startQueuing(PathfinderMob pathfinderMob) {
        this.stopInPlace(pathfinderMob);
        this.setTransportingState(TransportItemsBetweenContainers.TransportItemState.QUEUING);
    }

    private void resumeTravelling(PathfinderMob pathfinderMob) {
        this.setTransportingState(TransportItemsBetweenContainers.TransportItemState.TRAVELLING);
        this.walkTowardsTarget(pathfinderMob);
    }

    private void walkTowardsTarget(PathfinderMob pathfinderMob) {
        if (this.target != null) {
            BehaviorUtils.setWalkAndLookTargetMemories(pathfinderMob, this.target.pos, this.speedModifier, 0);
        }
    }

    private void startOnReachedTargetInteraction(TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, PathfinderMob pathfinderMob) {
        this.doReachedTargetInteraction(
            pathfinderMob,
            transportItemTarget.container,
            this.onReachedInteraction(TransportItemsBetweenContainers.ContainerInteractionState.PICKUP_ITEM),
            this.onReachedInteraction(TransportItemsBetweenContainers.ContainerInteractionState.PICKUP_NO_ITEM),
            this.onReachedInteraction(TransportItemsBetweenContainers.ContainerInteractionState.PLACE_ITEM),
            this.onReachedInteraction(TransportItemsBetweenContainers.ContainerInteractionState.PLACE_NO_ITEM)
        );
        this.setTransportingState(TransportItemsBetweenContainers.TransportItemState.INTERACTING);
    }

    private void onStartTravelling(PathfinderMob pathfinderMob) {
        this.onStartTravelling.accept(pathfinderMob);
        this.setTransportingState(TransportItemsBetweenContainers.TransportItemState.TRAVELLING);
        this.interactionState = null;
    }

    private BiConsumer<PathfinderMob, Container> onReachedInteraction(TransportItemsBetweenContainers.ContainerInteractionState containerInteractionState) {
        return (pathfinderMob, container) -> this.setInteractionState(containerInteractionState);
    }

    private void setTransportingState(TransportItemsBetweenContainers.TransportItemState transportItemState) {
        this.state = transportItemState;
    }

    private void setInteractionState(TransportItemsBetweenContainers.ContainerInteractionState containerInteractionState) {
        this.interactionState = containerInteractionState;
    }

    private void onTargetInteraction(TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, PathfinderMob pathfinderMob) {
        pathfinderMob.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(transportItemTarget.pos));
        this.stopInPlace(pathfinderMob);
        if (this.interactionState != null) {
            Optional.ofNullable(this.onTargetInteractionActions.get(this.interactionState))
                .ifPresent(onTargetReachedInteraction -> onTargetReachedInteraction.accept(pathfinderMob, transportItemTarget, this.ticksSinceReachingTarget));
        }
    }

    private void doReachedTargetInteraction(
        PathfinderMob pathfinderMob,
        Container container,
        BiConsumer<PathfinderMob, Container> biConsumer,
        BiConsumer<PathfinderMob, Container> biConsumer2,
        BiConsumer<PathfinderMob, Container> biConsumer3,
        BiConsumer<PathfinderMob, Container> biConsumer4
    ) {
        if (isPickingUpItems(pathfinderMob)) {
            if (matchesGettingItemsRequirement(container)) {
                biConsumer.accept(pathfinderMob, container);
            } else {
                biConsumer2.accept(pathfinderMob, container);
            }
        } else if (matchesLeavingItemsRequirement(pathfinderMob, container)) {
            biConsumer3.accept(pathfinderMob, container);
        } else {
            biConsumer4.accept(pathfinderMob, container);
        }
    }

    private Optional<TransportItemsBetweenContainers.TransportItemTarget> getTargetBlockPosition(ServerLevel serverLevel, PathfinderMob pathfinderMob) {
        AABB aABB = this.getTargetSearchArea(pathfinderMob);
        Set<GlobalPos> set = getVisitedPositions(pathfinderMob);
        BlockPos blockPos = pathfinderMob.blockPosition();
        return ChunkPos.rangeClosed(new ChunkPos(blockPos), Math.floorDiv(this.horizontalSearchDistance, 16) + 1)
            .flatMap(chunkPos -> serverLevel.getChunk(chunkPos.x, chunkPos.z).getBlockEntities().entrySet().stream())
            .flatMap(entry -> this.isTargetValidToPick(pathfinderMob, serverLevel, entry.getKey(), entry.getValue(), set, aABB).stream())
            .min(Comparator.comparing(transportItemTarget -> transportItemTarget.pos.distToCenterSqr(blockPos.getX(), blockPos.getY(), blockPos.getZ())));
    }

    private Optional<TransportItemsBetweenContainers.TransportItemTarget> isTargetValidToPick(
        PathfinderMob pathfinderMob, Level level, BlockPos blockPos, BlockEntity blockEntity, Set<GlobalPos> set, AABB aABB
    ) {
        return TransportItemsBetweenContainers.TransportItemTarget.tryCreatePossibleTarget(blockPos, blockEntity, level)
            .filter(
                transportItemTarget -> this.isWantedBlock(pathfinderMob, transportItemTarget.state)
                    && !this.isPositionAlreadyVisited(set, transportItemTarget, level)
                    && aABB.contains(transportItemTarget.pos.getX(), transportItemTarget.pos.getY(), transportItemTarget.pos.getZ())
            );
    }

    private boolean hasValidTarget(Level level, PathfinderMob pathfinderMob) {
        return this.target != null && this.isWantedBlock(pathfinderMob, this.target.state) && this.targetHasNotChanged(level, this.target);
    }

    private boolean targetHasNotChanged(Level level, TransportItemsBetweenContainers.TransportItemTarget transportItemTarget) {
        return transportItemTarget.blockEntity.equals(level.getBlockEntity(transportItemTarget.pos))
            && transportItemTarget.state.getBlock().equals(level.getBlockState(transportItemTarget.pos).getBlock());
    }

    private List<TransportItemsBetweenContainers.TransportItemTarget> getConnectedTargets(
        TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level
    ) {
        if (transportItemTarget.state.hasProperty(ChestBlock.TYPE) && transportItemTarget.state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
            Optional<TransportItemsBetweenContainers.TransportItemTarget> optional = TransportItemsBetweenContainers.TransportItemTarget.tryCreatePossibleTarget(
                ChestBlock.getConnectedBlockPos(transportItemTarget.pos, transportItemTarget.state), level
            );
            return optional.<List<TransportItemsBetweenContainers.TransportItemTarget>>map(
                    transportItemTarget2 -> List.of(transportItemTarget, transportItemTarget2)
                )
                .orElseGet(() -> List.of(transportItemTarget));
        } else {
            return List.of(transportItemTarget);
        }
    }

    private AABB getTargetSearchArea(PathfinderMob pathfinderMob) {
        return new AABB(pathfinderMob.blockPosition()).inflate(this.horizontalSearchDistance, this.verticalSearchDistance, this.horizontalSearchDistance);
    }

    private static Set<GlobalPos> getVisitedPositions(PathfinderMob pathfinderMob) {
        return (Set<GlobalPos>)pathfinderMob.getBrain().getMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS).map(HashSet::new).orElseGet(HashSet::new);
    }

    private boolean isPositionAlreadyVisited(Set<GlobalPos> set, TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level) {
        return this.getConnectedTargets(transportItemTarget, level)
            .stream()
            .map(transportItemTargetx -> new GlobalPos(level.dimension(), transportItemTargetx.pos))
            .anyMatch(set::contains);
    }

    protected void setVisitedBlockPos(PathfinderMob pathfinderMob, Level level, BlockPos blockPos) {
        Set<GlobalPos> set = getVisitedPositions(pathfinderMob);
        set.add(new GlobalPos(level.dimension(), blockPos));
        if (set.size() > 10) {
            this.enterCooldownAfterNoMatchingTargetFound(pathfinderMob);
        } else {
            pathfinderMob.getBrain().setMemoryWithExpiry(MemoryModuleType.VISITED_BLOCK_POSITIONS, set, 6000L);
        }
    }

    private boolean isWantedBlock(PathfinderMob pathfinderMob, BlockState blockState) {
        return isPickingUpItems(pathfinderMob) ? this.sourceBlockType.test(blockState) : this.destinationBlockType.test(blockState);
    }

    private boolean isWithinTargetDistance(
        double d, TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level, PathfinderMob pathfinderMob, boolean bl
    ) {
        return transportItemTarget.state
            .getCollisionShape(level, transportItemTarget.pos)
            .bounds()
            .inflate(d, 0.0, d)
            .move(new Vec3(0.0, bl ? -1.0 : 0.5, 0.0))
            .move(transportItemTarget.pos)
            .intersects(pathfinderMob.getBoundingBox());
    }

    private boolean shouldGiveUpOnCurrentTarget(
        TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level, PathfinderMob pathfinderMob
    ) {
        Path path = pathfinderMob.getNavigation().getPath();
        boolean bl = path != null && path.isDone() && !path.canReach();
        return bl || this.isWithinTargetDistance(0.5, transportItemTarget, level, pathfinderMob, true);
    }

    private boolean isAnotherMobInteractingWithTarget(TransportItemsBetweenContainers.TransportItemTarget transportItemTarget, Level level) {
        return this.getConnectedTargets(transportItemTarget, level).stream().anyMatch(this.shouldQueueForTarget);
    }

    private static boolean isPickingUpItems(PathfinderMob pathfinderMob) {
        return pathfinderMob.getMainHandItem().isEmpty();
    }

    private static boolean matchesGettingItemsRequirement(Container container) {
        return !container.isEmpty();
    }

    private static boolean matchesLeavingItemsRequirement(PathfinderMob pathfinderMob, Container container) {
        return container.isEmpty() || hasItemMatchingHandItem(pathfinderMob, container);
    }

    private static boolean hasItemMatchingHandItem(PathfinderMob pathfinderMob, Container container) {
        ItemStack itemStack = pathfinderMob.getMainHandItem();

        for (ItemStack itemStack2 : container) {
            if (ItemStack.isSameItem(itemStack2, itemStack)) {
                return true;
            }
        }

        return false;
    }

    private void pickUpItems(PathfinderMob pathfinderMob, Container container) {
        pathfinderMob.setItemSlot(EquipmentSlot.MAINHAND, pickupItemFromContainer(container));
        pathfinderMob.setGuaranteedDrop(EquipmentSlot.MAINHAND);
        this.clearMemoriesAfterMatchingTargetFound(pathfinderMob);
    }

    private void putDownItem(PathfinderMob pathfinderMob, Container container) {
        ItemStack itemStack = addItemsToContainer(pathfinderMob, container);
        pathfinderMob.setItemSlot(EquipmentSlot.MAINHAND, itemStack);
        if (itemStack.isEmpty()) {
            this.clearMemoriesAfterMatchingTargetFound(pathfinderMob);
        } else {
            this.stopTargetingCurrentTarget();
        }
    }

    private static ItemStack pickupItemFromContainer(Container container) {
        int i = 0;

        for (ItemStack itemStack : container) {
            if (!itemStack.isEmpty()) {
                int j = Math.min(itemStack.getCount(), 16);
                return container.removeItem(i, j);
            }

            i++;
        }

        return ItemStack.EMPTY;
    }

    private static ItemStack addItemsToContainer(PathfinderMob pathfinderMob, Container container) {
        int i = 0;
        ItemStack itemStack = pathfinderMob.getMainHandItem();

        for (ItemStack itemStack2 : container) {
            if (itemStack2.isEmpty()) {
                container.setItem(i, itemStack);
                return ItemStack.EMPTY;
            }

            if (ItemStack.isSameItemSameComponents(itemStack2, itemStack) && itemStack2.getCount() < itemStack2.getMaxStackSize()) {
                int j = itemStack2.getMaxStackSize() - itemStack2.getCount();
                int k = Math.min(j, itemStack.getCount());
                itemStack2.setCount(itemStack2.getCount() + k);
                itemStack.setCount(itemStack.getCount() - j);
                container.setItem(i, itemStack2);
                if (itemStack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }

            i++;
        }

        return itemStack;
    }

    protected void stopTargetingCurrentTarget() {
        this.ticksSinceReachingTarget = 0;
        this.target = null;
    }

    protected void clearMemoriesAfterMatchingTargetFound(PathfinderMob pathfinderMob) {
        pathfinderMob.getBrain().eraseMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        this.stopTargetingCurrentTarget();
    }

    private void enterCooldownAfterNoMatchingTargetFound(PathfinderMob pathfinderMob) {
        this.stopTargetingCurrentTarget();
        pathfinderMob.getBrain().eraseMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        pathfinderMob.getBrain().setMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, 140);
    }

    protected void stop(ServerLevel serverLevel, PathfinderMob pathfinderMob, long l) {
        this.onStartTravelling(pathfinderMob);
    }

    private void stopInPlace(PathfinderMob pathfinderMob) {
        pathfinderMob.getNavigation().stop();
        pathfinderMob.setXxa(0.0F);
        pathfinderMob.setYya(0.0F);
        pathfinderMob.setSpeed(0.0F);
        pathfinderMob.setDeltaMovement(0.0, 0.0, 0.0);
    }

    public enum ContainerInteractionState {
        PICKUP_ITEM,
        PICKUP_NO_ITEM,
        PLACE_ITEM,
        PLACE_NO_ITEM;
    }

    @FunctionalInterface
    public interface OnTargetReachedInteraction extends TriConsumer<PathfinderMob, TransportItemsBetweenContainers.TransportItemTarget, Integer> {
    }

    public enum TransportItemState {
        TRAVELLING,
        QUEUING,
        INTERACTING;
    }

    public record TransportItemTarget(BlockPos pos, Container container, BlockEntity blockEntity, BlockState state) {
        public static Optional<TransportItemsBetweenContainers.TransportItemTarget> tryCreatePossibleTarget(
            BlockPos blockPos, BlockEntity blockEntity, Level level
        ) {
            BlockState blockState = level.getBlockState(blockPos);
            Container container = getBlockEntityContainer(blockEntity, blockState, level, blockPos);
            return container != null
                ? Optional.of(new TransportItemsBetweenContainers.TransportItemTarget(blockPos, container, blockEntity, blockState))
                : Optional.empty();
        }

        public static Optional<TransportItemsBetweenContainers.TransportItemTarget> tryCreatePossibleTarget(BlockPos blockPos, Level level) {
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            return blockEntity == null ? Optional.empty() : tryCreatePossibleTarget(blockPos, blockEntity, level);
        }

        @Nullable
        private static Container getBlockEntityContainer(BlockEntity blockEntity, BlockState blockState, Level level, BlockPos blockPos) {
            if (blockState.getBlock() instanceof ChestBlock chestBlock) {
                return ChestBlock.getContainer(chestBlock, blockState, level, blockPos, false);
            } else {
                return blockEntity instanceof Container container ? container : null;
            }
        }
    }
}


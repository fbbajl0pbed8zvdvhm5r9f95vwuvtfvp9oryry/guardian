package net.minecraft.entity.ai.brain.task;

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
import net.minecraft.block.BlockState;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.enums.ChestType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ai.brain.BlockPosLookTarget;
import net.minecraft.entity.ai.brain.MemoryModuleState;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.GlobalPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.apache.commons.lang3.function.TriConsumer;

public class MoveItemsTask extends MultiTickTask<PathAwareEntity> {
    public static final int INTERACTION_TICKS = 60;
    private static final int VISITED_POSITION_EXPIRY = 6000;
    private static final int MAX_STACK_SIZE_AT_ONCE = 16;
    private static final int VISITS_UNTIL_COOLDOWN = 10;
    private static final int COOLDOWN_EXPIRY = 140;
    private static final double QUEUING_RANGE = 3.0;
    private static final double INTERACTION_RANGE = 0.2;
    private static final double UNREACHABLE_RANGE = 0.5;
    private final float speed;
    private final int horizontalRange;
    private final int verticalRange;
    private final Predicate<BlockState> inputContainerPredicate;
    private final Predicate<BlockState> outputContainerPredicate;
    private final Predicate<MoveItemsTask.Storage> storagePredicate;
    private final Consumer<PathAwareEntity> travellingCallback;
    private final Map<MoveItemsTask.InteractionState, MoveItemsTask.InteractionCallback> interactionCallbacks;
    @Nullable
    private MoveItemsTask.Storage targetStorage = null;
    private MoveItemsTask.NavigationState navigationState;
    @Nullable
    private MoveItemsTask.InteractionState interactionState;
    private int interactionTicks;

    public MoveItemsTask(
        float speed,
        Predicate<BlockState> inputContainerPredicate,
        Predicate<BlockState> outputChestPredicate,
        int horizontalRange,
        int verticalRange,
        Map<MoveItemsTask.InteractionState, MoveItemsTask.InteractionCallback> interactionCallbacks,
        Consumer<PathAwareEntity> travellingCallback,
        Predicate<MoveItemsTask.Storage> storagePredicate
    ) {
        super(
            ImmutableMap.of(
                MemoryModuleType.VISITED_BLOCK_POSITIONS,
                MemoryModuleState.REGISTERED,
                MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS,
                MemoryModuleState.VALUE_ABSENT,
                MemoryModuleType.IS_PANICKING,
                MemoryModuleState.VALUE_ABSENT
            )
        );
        this.speed = speed;
        this.inputContainerPredicate = inputContainerPredicate;
        this.outputContainerPredicate = outputChestPredicate;
        this.horizontalRange = horizontalRange;
        this.verticalRange = verticalRange;
        this.travellingCallback = travellingCallback;
        this.storagePredicate = storagePredicate;
        this.interactionCallbacks = interactionCallbacks;
        this.navigationState = MoveItemsTask.NavigationState.TRAVELLING;
    }

    protected boolean shouldKeepRunning(ServerWorld serverWorld, PathAwareEntity pathAwareEntity, long l) {
        return pathAwareEntity.getBrain().getOptionalRegisteredMemory(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS).isEmpty()
            && !pathAwareEntity.isPanicking();
    }

    @Override
    protected boolean isTimeLimitExceeded(long time) {
        return false;
    }

    protected void keepRunning(ServerWorld serverWorld, PathAwareEntity pathAwareEntity, long l) {
        this.tick(serverWorld, pathAwareEntity);
        if (this.targetStorage == null) {
            this.finishRunning(serverWorld, pathAwareEntity, l);
        } else {
            if (this.navigationState.equals(MoveItemsTask.NavigationState.QUEUING)) {
                this.tickQueuing(this.targetStorage, serverWorld, pathAwareEntity);
            }

            if (this.navigationState.equals(MoveItemsTask.NavigationState.TRAVELLING)) {
                this.tickTravelling(this.targetStorage, serverWorld, pathAwareEntity);
            }

            if (this.navigationState.equals(MoveItemsTask.NavigationState.INTERACTING)) {
                this.tickInteracting(this.targetStorage, pathAwareEntity);
            }
        }
    }

    private void tick(ServerWorld world, PathAwareEntity entity) {
        if (!this.hasValidTargetStorage(world, entity)) {
            this.invalidateTargetStorage();
            Optional<MoveItemsTask.Storage> optional = this.findNearestStorage(world, entity);
            if (optional.isPresent()) {
                this.targetStorage = optional.get();
                this.transitionToTravelling(entity);
                this.markVisited(entity, world, this.targetStorage.pos);
                this.walkTowardsTargetStorage(entity);
            } else {
                this.cooldown(entity);
            }
        }
    }

    private void tickQueuing(MoveItemsTask.Storage storage, World world, PathAwareEntity entity) {
        if (!this.matchesStoragePredicate(storage, world)) {
            this.onCannotUseStorage(entity);
        }
    }

    protected void tickTravelling(MoveItemsTask.Storage storage, World world, PathAwareEntity entity) {
        if (this.isWithinRange(3.0, storage, world, entity, false) && this.matchesStoragePredicate(storage, world)) {
            this.transitionToQueuing(entity);
        } else if (this.isWithinRange(0.2, storage, world, entity, false)) {
            this.transitionToInteracting(storage, entity);
        } else if (this.cannotReachTargetStorage(storage, world, entity)) {
            this.invalidateTargetStorage();
        } else {
            this.walkTowardsTargetStorage(entity);
        }
    }

    protected void tickInteracting(MoveItemsTask.Storage storage, PathAwareEntity entity) {
        this.interactionTicks++;
        this.setLookTarget(storage, entity);
        if (this.interactionTicks >= 60) {
            this.selectInteractionState(
                entity,
                storage.inventory,
                this::takeStack,
                (entityx, inventory) -> this.invalidateTargetStorage(),
                this::placeStack,
                (entityx, inventory) -> this.invalidateTargetStorage()
            );
            this.transitionToTravelling(entity);
        }
    }

    private void transitionToQueuing(PathAwareEntity entity) {
        this.resetNavigation(entity);
        this.setNavigationState(MoveItemsTask.NavigationState.QUEUING);
    }

    private void onCannotUseStorage(PathAwareEntity entity) {
        this.setNavigationState(MoveItemsTask.NavigationState.TRAVELLING);
        this.walkTowardsTargetStorage(entity);
    }

    private void walkTowardsTargetStorage(PathAwareEntity entity) {
        if (this.targetStorage != null) {
            TargetUtil.walkTowards(entity, this.targetStorage.pos, this.speed, 0);
        }
    }

    private void transitionToInteracting(MoveItemsTask.Storage storge, PathAwareEntity entity) {
        this.selectInteractionState(
            entity,
            storge.inventory,
            this.createSetInteractionStateCallback(MoveItemsTask.InteractionState.PICKUP_ITEM),
            this.createSetInteractionStateCallback(MoveItemsTask.InteractionState.PICKUP_NO_ITEM),
            this.createSetInteractionStateCallback(MoveItemsTask.InteractionState.PLACE_ITEM),
            this.createSetInteractionStateCallback(MoveItemsTask.InteractionState.PLACE_NO_ITEM)
        );
        this.setNavigationState(MoveItemsTask.NavigationState.INTERACTING);
    }

    private void transitionToTravelling(PathAwareEntity entity) {
        this.travellingCallback.accept(entity);
        this.setNavigationState(MoveItemsTask.NavigationState.TRAVELLING);
        this.interactionState = null;
    }

    private BiConsumer<PathAwareEntity, Inventory> createSetInteractionStateCallback(MoveItemsTask.InteractionState state) {
        return (entity, inventory) -> this.setInteractionState(state);
    }

    private void setNavigationState(MoveItemsTask.NavigationState state) {
        this.navigationState = state;
    }

    private void setInteractionState(MoveItemsTask.InteractionState state) {
        this.interactionState = state;
    }

    private void setLookTarget(MoveItemsTask.Storage storage, PathAwareEntity entity) {
        entity.getBrain().remember(MemoryModuleType.LOOK_TARGET, new BlockPosLookTarget(storage.pos));
        this.resetNavigation(entity);
        if (this.interactionState != null) {
            Optional.ofNullable(this.interactionCallbacks.get(this.interactionState))
                .ifPresent(consumer -> consumer.accept(entity, storage, this.interactionTicks));
        }
    }

    private void selectInteractionState(
        PathAwareEntity entity,
        Inventory inventory,
        BiConsumer<PathAwareEntity, Inventory> pickupItemCallback,
        BiConsumer<PathAwareEntity, Inventory> pickupNoItemCallback,
        BiConsumer<PathAwareEntity, Inventory> placeItemCallback,
        BiConsumer<PathAwareEntity, Inventory> placeNoItemCallback
    ) {
        if (canPickUpItem(entity)) {
            if (hasItem(inventory)) {
                pickupItemCallback.accept(entity, inventory);
            } else {
                pickupNoItemCallback.accept(entity, inventory);
            }
        } else if (canInsert(entity, inventory)) {
            placeItemCallback.accept(entity, inventory);
        } else {
            placeNoItemCallback.accept(entity, inventory);
        }
    }

    private Optional<MoveItemsTask.Storage> findNearestStorage(ServerWorld world, PathAwareEntity entity) {
        Box box = this.getSearchBoundingBox(entity);
        Set<GlobalPos> set = getVisitedPositions(entity);
        BlockPos blockPos = entity.getBlockPos();
        return ChunkPos.stream(new ChunkPos(blockPos), Math.floorDiv(this.horizontalRange, 16) + 1)
            .flatMap(positions -> world.getChunk(positions.x, positions.z).getBlockEntities().entrySet().stream())
            .flatMap(blockEntityEntry -> this.getStorageFor(entity, world, blockEntityEntry.getKey(), blockEntityEntry.getValue(), set, box).stream())
            .min(Comparator.comparing(storage -> storage.pos.getSquaredDistanceFromCenter(blockPos.getX(), blockPos.getY(), blockPos.getZ())));
    }

    private Optional<MoveItemsTask.Storage> getStorageFor(
        PathAwareEntity entity, World world, BlockPos pos, BlockEntity blockEntity, Set<GlobalPos> visitedPositions, Box boundingBox
    ) {
        return MoveItemsTask.Storage.forContainer(pos, blockEntity, world)
            .filter(
                storage -> this.testContainer(entity, storage.state)
                    && !this.hasVisited(visitedPositions, storage, world)
                    && boundingBox.contains(storage.pos.getX(), storage.pos.getY(), storage.pos.getZ())
            );
    }

    private boolean hasValidTargetStorage(World world, PathAwareEntity entity) {
        return this.targetStorage != null && this.testContainer(entity, this.targetStorage.state) && this.isUnchanged(world, this.targetStorage);
    }

    private boolean isUnchanged(World world, MoveItemsTask.Storage storage) {
        return storage.blockEntity.equals(world.getBlockEntity(storage.pos)) && storage.state.getBlock().equals(world.getBlockState(storage.pos).getBlock());
    }

    private List<MoveItemsTask.Storage> getContainerStorages(MoveItemsTask.Storage storage, World world) {
        if (storage.state.contains(ChestBlock.CHEST_TYPE) && storage.state.get(ChestBlock.CHEST_TYPE) != ChestType.SINGLE) {
            Optional<MoveItemsTask.Storage> optional = MoveItemsTask.Storage.forContainer(ChestBlock.getPosInFrontOf(storage.pos, storage.state), world);
            return optional.<List<MoveItemsTask.Storage>>map(storagexx -> List.of(storage, storagexx)).orElseGet(() -> List.of(storage));
        } else {
            return List.of(storage);
        }
    }

    private Box getSearchBoundingBox(PathAwareEntity entity) {
        return new Box(entity.getBlockPos()).expand(this.horizontalRange, this.verticalRange, this.horizontalRange);
    }

    private static Set<GlobalPos> getVisitedPositions(PathAwareEntity entity) {
        return (Set<GlobalPos>)entity.getBrain()
            .getOptionalRegisteredMemory(MemoryModuleType.VISITED_BLOCK_POSITIONS)
            .map(HashSet::new)
            .orElseGet(HashSet::new);
    }

    private boolean hasVisited(Set<GlobalPos> visitedPositions, MoveItemsTask.Storage storage, World world) {
        return this.getContainerStorages(storage, world)
            .stream()
            .map(storagex -> new GlobalPos(world.getRegistryKey(), storagex.pos))
            .anyMatch(visitedPositions::contains);
    }

    protected void markVisited(PathAwareEntity entity, World world, BlockPos pos) {
        Set<GlobalPos> set = getVisitedPositions(entity);
        set.add(new GlobalPos(world.getRegistryKey(), pos));
        if (set.size() > 10) {
            this.cooldown(entity);
        } else {
            entity.getBrain().remember(MemoryModuleType.VISITED_BLOCK_POSITIONS, set, 6000L);
        }
    }

    private boolean testContainer(PathAwareEntity entity, BlockState state) {
        return canPickUpItem(entity) ? this.inputContainerPredicate.test(state) : this.outputContainerPredicate.test(state);
    }

    private boolean isWithinRange(double range, MoveItemsTask.Storage storage, World world, PathAwareEntity entity, boolean below) {
        return storage.state
            .getCollisionShape(world, storage.pos)
            .getBoundingBox()
            .expand(range, 0.0, range)
            .offset(new Vec3d(0.0, below ? -1.0 : 0.5, 0.0))
            .offset(storage.pos)
            .intersects(entity.getBoundingBox());
    }

    private boolean cannotReachTargetStorage(MoveItemsTask.Storage storage, World world, PathAwareEntity entity) {
        Path path = entity.getNavigation().getCurrentPath();
        boolean bl = path != null && path.isFinished() && !path.reachesTarget();
        return bl || this.isWithinRange(0.5, storage, world, entity, true);
    }

    private boolean matchesStoragePredicate(MoveItemsTask.Storage storage, World world) {
        return this.getContainerStorages(storage, world).stream().anyMatch(this.storagePredicate);
    }

    private static boolean canPickUpItem(PathAwareEntity entity) {
        return entity.getMainHandStack().isEmpty();
    }

    private static boolean hasItem(Inventory inventory) {
        return !inventory.isEmpty();
    }

    private static boolean canInsert(PathAwareEntity entity, Inventory inventory) {
        return inventory.isEmpty() || hasExistingStack(entity, inventory);
    }

    private static boolean hasExistingStack(PathAwareEntity entity, Inventory inventory) {
        ItemStack itemStack = entity.getMainHandStack();

        for (ItemStack itemStack2 : inventory) {
            if (ItemStack.areItemsEqual(itemStack2, itemStack)) {
                return true;
            }
        }

        return false;
    }

    private void takeStack(PathAwareEntity entity, Inventory inventory) {
        entity.equipStack(EquipmentSlot.MAINHAND, extractStack(inventory));
        entity.setDropGuaranteed(EquipmentSlot.MAINHAND);
        this.resetVisitedPositions(entity);
    }

    private void placeStack(PathAwareEntity entity, Inventory inventory) {
        ItemStack itemStack = insertStack(entity, inventory);
        entity.equipStack(EquipmentSlot.MAINHAND, itemStack);
        if (itemStack.isEmpty()) {
            this.resetVisitedPositions(entity);
        } else {
            this.invalidateTargetStorage();
        }
    }

    private static ItemStack extractStack(Inventory inventory) {
        int i = 0;

        for (ItemStack itemStack : inventory) {
            if (!itemStack.isEmpty()) {
                int j = Math.min(itemStack.getCount(), 16);
                return inventory.removeStack(i, j);
            }

            i++;
        }

        return ItemStack.EMPTY;
    }

    /**
     * {@return the {@link ItemStack} that should remain in the entity's inventory
     * after the operation}.
     */
    private static ItemStack insertStack(PathAwareEntity entity, Inventory inventory) {
        int i = 0;
        ItemStack itemStack = entity.getMainHandStack();

        for (ItemStack itemStack2 : inventory) {
            if (itemStack2.isEmpty()) {
                inventory.setStack(i, itemStack);
                return ItemStack.EMPTY;
            }

            if (ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack) && itemStack2.getCount() < itemStack2.getMaxCount()) {
                int j = itemStack2.getMaxCount() - itemStack2.getCount();
                int k = Math.min(j, itemStack.getCount());
                itemStack2.setCount(itemStack2.getCount() + k);
                itemStack.setCount(itemStack.getCount() - j);
                inventory.setStack(i, itemStack2);
                if (itemStack.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }

            i++;
        }

        return itemStack;
    }

    protected void invalidateTargetStorage() {
        this.interactionTicks = 0;
        this.targetStorage = null;
    }

    protected void resetVisitedPositions(PathAwareEntity entity) {
        entity.getBrain().forget(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        this.invalidateTargetStorage();
    }

    private void cooldown(PathAwareEntity entity) {
        this.invalidateTargetStorage();
        entity.getBrain().forget(MemoryModuleType.VISITED_BLOCK_POSITIONS);
        entity.getBrain().remember(MemoryModuleType.TRANSPORT_ITEMS_COOLDOWN_TICKS, 140);
    }

    protected void finishRunning(ServerWorld serverWorld, PathAwareEntity pathAwareEntity, long l) {
        this.transitionToTravelling(pathAwareEntity);
    }

    private void resetNavigation(PathAwareEntity entity) {
        entity.getNavigation().stop();
        entity.setSidewaysSpeed(0.0F);
        entity.setUpwardSpeed(0.0F);
        entity.setMovementSpeed(0.0F);
        entity.setVelocity(0.0, 0.0, 0.0);
    }

    @FunctionalInterface
    public interface InteractionCallback extends TriConsumer<PathAwareEntity, MoveItemsTask.Storage, Integer> {
    }

    public enum InteractionState {
        PICKUP_ITEM,
        PICKUP_NO_ITEM,
        PLACE_ITEM,
        PLACE_NO_ITEM;
    }

    public enum NavigationState {
        TRAVELLING,
        QUEUING,
        INTERACTING;
    }

    public record Storage(BlockPos pos, Inventory inventory, BlockEntity blockEntity, BlockState state) {
        public static Optional<MoveItemsTask.Storage> forContainer(BlockPos pos, BlockEntity blockEntity, World world) {
            BlockState blockState = world.getBlockState(pos);
            Inventory inventory = getInventory(blockEntity, blockState, world, pos);
            return inventory != null ? Optional.of(new MoveItemsTask.Storage(pos, inventory, blockEntity, blockState)) : Optional.empty();
        }

        public static Optional<MoveItemsTask.Storage> forContainer(BlockPos pos, World world) {
            BlockEntity blockEntity = world.getBlockEntity(pos);
            return blockEntity == null ? Optional.empty() : forContainer(pos, blockEntity, world);
        }

        @Nullable
        private static Inventory getInventory(BlockEntity blockEntity, BlockState state, World world, BlockPos pos) {
            if (state.getBlock() instanceof ChestBlock chestBlock) {
                return ChestBlock.getInventory(chestBlock, state, world, pos, false);
            } else {
                return blockEntity instanceof Inventory inventory ? inventory : null;
            }
        }
    }
}


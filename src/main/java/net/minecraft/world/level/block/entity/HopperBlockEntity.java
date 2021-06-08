package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.WorldlyContainerHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;

public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper {
    public static final int MOVE_ITEM_SPEED = 8;
    public static final int HOPPER_CONTAINER_SIZE = 5;
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int cooldownTime = -1;
    private long tickedGameTime;

    public HopperBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(BlockEntityType.HOPPER, blockPos, blockState);
    }

    @Override
    public void load(CompoundTag compoundTag) {
        super.load(compoundTag);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        if (!this.tryLoadLootTable(compoundTag)) {
            ContainerHelper.loadAllItems(compoundTag, this.items);
        }

        this.cooldownTime = compoundTag.getInt("TransferCooldown");
    }

    @Override
    public CompoundTag save(CompoundTag compound) {
        super.save(compound);
        if (!this.trySaveLootTable(compound)) {
            ContainerHelper.saveAllItems(compound, this.items);
        }

        compound.putInt("TransferCooldown", this.cooldownTime);
        return compound;
    }

    /**
     * Returns the number of slots in the inventory.
     */
    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    /**
     * Removes up to a specified number of items from an inventory slot and returns them in a new stack.
     */
    @Override
    public ItemStack removeItem(int index, int count) {
        this.unpackLootTable(null);
        return ContainerHelper.removeItem(this.getItems(), index, count);
    }

    /**
     * Sets the given item stack to the specified slot in the inventory (can be crafting or armor sections).
     */
    @Override
    public void setItem(int index, ItemStack stack) {
        this.unpackLootTable(null);
        this.getItems().set(index, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
    }

    @Override
    protected Component getDefaultName() {
        return new TranslatableComponent("container.hopper");
    }

    public static void pushItemsTick(Level level, BlockPos blockPos, BlockState blockState, HopperBlockEntity hopperBlockEntity) {
        hopperBlockEntity.cooldownTime--;
        hopperBlockEntity.tickedGameTime = level.getGameTime();
        if (!hopperBlockEntity.isOnCooldown()) {
            hopperBlockEntity.setCooldown(0);
            tryMoveItems(level, blockPos, blockState, hopperBlockEntity, () -> suckInItems(level, hopperBlockEntity));
        }
    }

    private static boolean tryMoveItems(
        Level level, BlockPos blockPos, BlockState blockState, HopperBlockEntity hopperBlockEntity, BooleanSupplier booleanSupplier
    ) {
        if (level.isClientSide) {
            return false;
        }

        if (!hopperBlockEntity.isOnCooldown() && blockState.getValue(HopperBlock.ENABLED)) {
            boolean bl = false;
            if (!hopperBlockEntity.isEmpty()) {
                bl = ejectItems(level, blockPos, blockState, hopperBlockEntity);
            }

            if (!hopperBlockEntity.inventoryFull()) {
                bl |= booleanSupplier.getAsBoolean();
            }

            if (bl) {
                hopperBlockEntity.setCooldown(8);
                setChanged(level, blockPos, blockState);
                return true;
            }
        }

        return false;
    }

    private boolean inventoryFull() {
        for (ItemStack itemStack : this.items) {
            if (itemStack.isEmpty() || itemStack.getCount() != itemStack.getMaxStackSize()) {
                return false;
            }
        }

        return true;
    }

    private static boolean ejectItems(Level level, BlockPos blockPos, BlockState blockState, Container container) {
        Container container2 = getAttachedContainer(level, blockPos, blockState);
        if (container2 == null) {
            return false;
        }

        Direction direction = blockState.getValue(HopperBlock.FACING).getOpposite();
        if (isFullContainer(container2, direction)) {
            return false;
        }

        for (int i = 0; i < container.getContainerSize(); i++) {
            if (!container.getItem(i).isEmpty()) {
                ItemStack itemStack = container.getItem(i).copy();
                ItemStack itemStack2 = addItem(container, container2, container.removeItem(i, 1), direction);
                if (itemStack2.isEmpty()) {
                    container2.setChanged();
                    return true;
                }

                container.setItem(i, itemStack);
            }
        }

        return false;
    }

    private static IntStream getSlots(Container container, Direction direction) {
        return container instanceof WorldlyContainer
            ? IntStream.of(((WorldlyContainer)container).getSlotsForFace(direction))
            : IntStream.range(0, container.getContainerSize());
    }

    /**
     * Returns false if the inventory has any room to place items in
     */
    private static boolean isFullContainer(Container container, Direction inventory) {
        return getSlots(container, inventory).allMatch(i -> {
            ItemStack itemStack = container.getItem(i);
            return itemStack.getCount() >= itemStack.getMaxStackSize();
        });
    }

    /**
     * Returns false if the specified IInventory contains any items
     */
    private static boolean isEmptyContainer(Container inventory, Direction side) {
        return getSlots(inventory, side).allMatch(i -> inventory.getItem(i).isEmpty());
    }

    public static boolean suckInItems(Level level, Hopper hopper) {
        Container container = getSourceContainer(level, hopper);
        if (container != null) {
            Direction direction = Direction.DOWN;
            return isEmptyContainer(container, direction)
                ? false
                : getSlots(container, direction).anyMatch(i -> tryTakeInItemFromSlot(hopper, container, i, direction));
        }

        for (ItemEntity itemEntity : getItemsAtAndAbove(level, hopper)) {
            if (addItem(hopper, itemEntity)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Pulls from the specified slot in the inventory and places in any available slot in the hopper. Returns true if the entire stack was moved
     */
    private static boolean tryTakeInItemFromSlot(Hopper hopper, Container inventory, int index, Direction direction) {
        ItemStack itemStack = inventory.getItem(index);
        if (!itemStack.isEmpty() && canTakeItemFromContainer(inventory, itemStack, index, direction)) {
            ItemStack itemStack2 = itemStack.copy();
            ItemStack itemStack3 = addItem(inventory, hopper, inventory.removeItem(index, 1), null);
            if (itemStack3.isEmpty()) {
                inventory.setChanged();
                return true;
            }

            inventory.setItem(index, itemStack2);
        }

        return false;
    }

    public static boolean addItem(Container container, ItemEntity itemEntity) {
        boolean bl = false;
        ItemStack itemStack = itemEntity.getItem().copy();
        ItemStack itemStack2 = addItem(null, container, itemStack, null);
        if (itemStack2.isEmpty()) {
            bl = true;
            itemEntity.discard();
        } else {
            itemEntity.setItem(itemStack2);
        }

        return bl;
    }

    /**
     * Attempts to place the passed stack in the inventory, using as many slots as required. Returns leftover items
     */
    public static ItemStack addItem(@Nullable Container source, Container destination, ItemStack stack, @Nullable Direction direction) {
        if (destination instanceof WorldlyContainer && direction != null) {
            WorldlyContainer worldlyContainer = (WorldlyContainer)destination;
            int[] is = worldlyContainer.getSlotsForFace(direction);

            for (int i = 0; i < is.length && !stack.isEmpty(); i++) {
                stack = tryMoveInItem(source, destination, stack, is[i], direction);
            }
        } else {
            int j = destination.getContainerSize();

            for (int k = 0; k < j && !stack.isEmpty(); k++) {
                stack = tryMoveInItem(source, destination, stack, k, direction);
            }
        }

        return stack;
    }

    /**
     * Can this hopper insert the specified item from the specified slot on the specified side?
     */
    private static boolean canPlaceItemInContainer(Container inventory, ItemStack stack, int index, @Nullable Direction side) {
        return !inventory.canPlaceItem(index, stack)
            ? false
            : !(inventory instanceof WorldlyContainer) || ((WorldlyContainer)inventory).canPlaceItemThroughFace(index, stack, side);
    }

    /**
     * Can this hopper extract the specified item from the specified slot on the specified side?
     */
    private static boolean canTakeItemFromContainer(Container inventory, ItemStack stack, int index, Direction side) {
        return !(inventory instanceof WorldlyContainer) || ((WorldlyContainer)inventory).canTakeItemThroughFace(index, stack, side);
    }

    /**
     * Insert the specified stack to the specified inventory and return any leftover items
     */
    private static ItemStack tryMoveInItem(@Nullable Container source, Container destination, ItemStack stack, int index, @Nullable Direction direction) {
        ItemStack itemStack = destination.getItem(index);
        if (canPlaceItemInContainer(destination, stack, index, direction)) {
            boolean bl = false;
            boolean bl2 = destination.isEmpty();
            if (itemStack.isEmpty()) {
                destination.setItem(index, stack);
                stack = ItemStack.EMPTY;
                bl = true;
            } else if (canMergeItems(itemStack, stack)) {
                int i = stack.getMaxStackSize() - itemStack.getCount();
                int j = Math.min(stack.getCount(), i);
                stack.shrink(j);
                itemStack.grow(j);
                bl = j > 0;
            }

            if (bl) {
                if (bl2 && destination instanceof HopperBlockEntity hopperBlockEntity && !hopperBlockEntity.isOnCustomCooldown()) {
                    int k = 0;
                    if (source instanceof HopperBlockEntity hopperBlockEntity2 && hopperBlockEntity.tickedGameTime >= hopperBlockEntity2.tickedGameTime) {
                        k = 1;
                    }

                    hopperBlockEntity.setCooldown(8 - k);
                }

                destination.setChanged();
            }
        }

        return stack;
    }

    @Nullable
    private static Container getAttachedContainer(Level level, BlockPos blockPos, BlockState blockState) {
        Direction direction = blockState.getValue(HopperBlock.FACING);
        return getContainerAt(level, blockPos.relative(direction));
    }

    @Nullable
    private static Container getSourceContainer(Level level, Hopper hopper) {
        return getContainerAt(level, hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
    }

    public static List<ItemEntity> getItemsAtAndAbove(Level level, Hopper hopper) {
        return hopper.getSuckShape()
            .toAabbs()
            .stream()
            .flatMap(
                aABB -> level.getEntitiesOfClass(
                        ItemEntity.class,
                        aABB.move(hopper.getLevelX() - 0.5, hopper.getLevelY() - 0.5, hopper.getLevelZ() - 0.5),
                        EntitySelector.ENTITY_STILL_ALIVE
                    )
                    .stream()
            )
            .collect(Collectors.toList());
    }

    @Nullable
    public static Container getContainerAt(Level level, BlockPos blockPos) {
        return getContainerAt(level, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
    }

    /**
     * Returns the IInventory (if applicable) of the TileEntity at the specified position
     */
    @Nullable
    private static Container getContainerAt(Level level, double x, double y, double z) {
        Container container = null;
        BlockPos blockPos = new BlockPos(x, y, z);
        BlockState blockState = level.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block instanceof WorldlyContainerHolder) {
            container = ((WorldlyContainerHolder)block).getContainer(blockState, level, blockPos);
        } else if (blockState.hasBlockEntity()) {
            BlockEntity blockEntity = level.getBlockEntity(blockPos);
            if (blockEntity instanceof Container) {
                container = (Container)blockEntity;
                if (container instanceof ChestBlockEntity && block instanceof ChestBlock) {
                    container = ChestBlock.getContainer((ChestBlock)block, blockState, level, blockPos, true);
                }
            }
        }

        if (container == null) {
            List<Entity> list = level.getEntities(
                (Entity)null, new AABB(x - 0.5, y - 0.5, z - 0.5, x + 0.5, y + 0.5, z + 0.5), EntitySelector.CONTAINER_ENTITY_SELECTOR
            );
            if (!list.isEmpty()) {
                container = (Container)list.get(level.random.nextInt(list.size()));
            }
        }

        return container;
    }

    private static boolean canMergeItems(ItemStack stack1, ItemStack stack2) {
        if (!stack1.is(stack2.getItem())) {
            return false;
        } else if (stack1.getDamageValue() != stack2.getDamageValue()) {
            return false;
        } else {
            return stack1.getCount() > stack1.getMaxStackSize() ? false : ItemStack.tagMatches(stack1, stack2);
        }
    }

    /**
     * Gets the world X position for this hopper entity.
     */
    @Override
    public double getLevelX() {
        return this.worldPosition.getX() + 0.5;
    }

    /**
     * Gets the world Y position for this hopper entity.
     */
    @Override
    public double getLevelY() {
        return this.worldPosition.getY() + 0.5;
    }

    /**
     * Gets the world Z position for this hopper entity.
     */
    @Override
    public double getLevelZ() {
        return this.worldPosition.getZ() + 0.5;
    }

    private void setCooldown(int ticks) {
        this.cooldownTime = ticks;
    }

    private boolean isOnCooldown() {
        return this.cooldownTime > 0;
    }

    private boolean isOnCustomCooldown() {
        return this.cooldownTime > 8;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    public static void entityInside(Level level, BlockPos blockPos, BlockState blockState, Entity entity, HopperBlockEntity hopperBlockEntity) {
        if (entity instanceof ItemEntity
            && Shapes.joinIsNotEmpty(
                Shapes.create(entity.getBoundingBox().move(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ())),
                hopperBlockEntity.getSuckShape(),
                BooleanOp.AND
            )) {
            tryMoveItems(level, blockPos, blockState, hopperBlockEntity, () -> addItem(hopperBlockEntity, (ItemEntity)entity));
        }
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory player) {
        return new HopperMenu(id, player, this);
    }
}


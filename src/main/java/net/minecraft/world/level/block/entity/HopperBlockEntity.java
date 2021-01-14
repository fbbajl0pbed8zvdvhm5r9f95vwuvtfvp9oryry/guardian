package net.minecraft.world.level.block.entity;

import java.util.List;
import java.util.function.Supplier;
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

public class HopperBlockEntity extends RandomizableContainerBlockEntity implements Hopper, TickableBlockEntity {
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int cooldownTime = -1;
    private long tickedGameTime;

    public HopperBlockEntity() {
        super(BlockEntityType.HOPPER);
    }

    @Override
    public void load(BlockState blockState, CompoundTag compoundTag) {
        super.load(blockState, compoundTag);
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

    @Override
    public void tick() {
        if (this.level != null && !this.level.isClientSide) {
            this.cooldownTime--;
            this.tickedGameTime = this.level.getGameTime();
            if (!this.isOnCooldown()) {
                this.setCooldown(0);
                this.tryMoveItems(() -> suckInItems(this));
            }
        }
    }

    private boolean tryMoveItems(Supplier<Boolean> supplier) {
        if (this.level != null && !this.level.isClientSide) {
            if (!this.isOnCooldown() && this.getBlockState().getValue(HopperBlock.ENABLED)) {
                boolean bl = false;
                if (!this.isEmpty()) {
                    bl = this.ejectItems();
                }

                if (!this.inventoryFull()) {
                    bl |= supplier.get();
                }

                if (bl) {
                    this.setCooldown(8);
                    this.setChanged();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean inventoryFull() {
        for (ItemStack itemStack : this.items) {
            if (itemStack.isEmpty() || itemStack.getCount() != itemStack.getMaxStackSize()) {
                return false;
            }
        }

        return true;
    }

    private boolean ejectItems() {
        Container container = this.getAttachedContainer();
        if (container == null) {
            return false;
        }

        Direction direction = this.getBlockState().getValue(HopperBlock.FACING).getOpposite();
        if (this.isFullContainer(container, direction)) {
            return false;
        }

        for (int i = 0; i < this.getContainerSize(); i++) {
            if (!this.getItem(i).isEmpty()) {
                ItemStack itemStack = this.getItem(i).copy();
                ItemStack itemStack2 = addItem(this, container, this.removeItem(i, 1), direction);
                if (itemStack2.isEmpty()) {
                    container.setChanged();
                    return true;
                }

                this.setItem(i, itemStack);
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
     * @return false if the container has any room to place items in
     */
    private boolean isFullContainer(Container side, Direction direction) {
        return getSlots(side, direction).allMatch(i -> {
            ItemStack itemStack = side.getItem(i);
            return itemStack.getCount() >= itemStack.getMaxStackSize();
        });
    }

    /**
     * @return whether the given Container is empty from the given face
     */
    private static boolean isEmptyContainer(Container container, Direction direction) {
        return getSlots(container, direction).allMatch(slotIndex -> container.getItem(slotIndex).isEmpty());
    }

    public static boolean suckInItems(Hopper hopper) {
        Container container = getSourceContainer(hopper);
        if (container != null) {
            Direction direction = Direction.DOWN;
            return isEmptyContainer(container, direction)
                ? false
                : getSlots(container, direction).anyMatch(i -> tryTakeInItemFromSlot(hopper, container, i, direction));
        }

        for (ItemEntity itemEntity : getItemsAtAndAbove(hopper)) {
            if (addItem(hopper, itemEntity)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Pulls from the specified slot in the container and places in any available slot in the hopper.
     * @return true if the entire stack was moved
     */
    private static boolean tryTakeInItemFromSlot(Hopper hopper, Container container, int slot, Direction direction) {
        ItemStack itemStack = container.getItem(slot);
        if (!itemStack.isEmpty() && canTakeItemFromContainer(container, itemStack, slot, direction)) {
            ItemStack itemStack2 = itemStack.copy();
            ItemStack itemStack3 = addItem(container, hopper, container.removeItem(slot, 1), null);
            if (itemStack3.isEmpty()) {
                container.setChanged();
                return true;
            }

            container.setItem(slot, itemStack2);
        }

        return false;
    }

    public static boolean addItem(Container container, ItemEntity itemEntity) {
        boolean bl = false;
        ItemStack itemStack = itemEntity.getItem().copy();
        ItemStack itemStack2 = addItem(null, container, itemStack, null);
        if (itemStack2.isEmpty()) {
            bl = true;
            itemEntity.remove();
        } else {
            itemEntity.setItem(itemStack2);
        }

        return bl;
    }

    /**
     * Attempts to place the passed stack in the container, using as many slots as required.
     * @return any leftover stack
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
    private static boolean canPlaceItemInContainer(Container container, ItemStack stack, int slot, @Nullable Direction direction) {
        return !container.canPlaceItem(slot, stack)
            ? false
            : !(container instanceof WorldlyContainer) || ((WorldlyContainer)container).canPlaceItemThroughFace(slot, stack, direction);
    }

    /**
     * Can this hopper extract the specified item from the specified slot on the specified side?
     */
    private static boolean canTakeItemFromContainer(Container container, ItemStack stack, int slot, Direction direction) {
        return !(container instanceof WorldlyContainer) || ((WorldlyContainer)container).canTakeItemThroughFace(slot, stack, direction);
    }

    /**
     * Insert the specified stack to the specified inventory and return any leftover items
     */
    private static ItemStack tryMoveInItem(@Nullable Container source, Container destination, ItemStack stack, int slot, @Nullable Direction direction) {
        ItemStack itemStack = destination.getItem(slot);
        if (canPlaceItemInContainer(destination, stack, slot, direction)) {
            boolean bl = false;
            boolean bl2 = destination.isEmpty();
            if (itemStack.isEmpty()) {
                destination.setItem(slot, stack);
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
                if (bl2 && destination instanceof HopperBlockEntity) {
                    HopperBlockEntity hopperBlockEntity = (HopperBlockEntity)destination;
                    if (!hopperBlockEntity.isOnCustomCooldown()) {
                        int k = 0;
                        if (source instanceof HopperBlockEntity) {
                            HopperBlockEntity hopperBlockEntity2 = (HopperBlockEntity)source;
                            if (hopperBlockEntity.tickedGameTime >= hopperBlockEntity2.tickedGameTime) {
                                k = 1;
                            }
                        }

                        hopperBlockEntity.setCooldown(8 - k);
                    }
                }

                destination.setChanged();
            }
        }

        return stack;
    }

    @Nullable
    private Container getAttachedContainer() {
        Direction direction = this.getBlockState().getValue(HopperBlock.FACING);
        return getContainerAt(this.getLevel(), this.worldPosition.relative(direction));
    }

    @Nullable
    public static Container getSourceContainer(Hopper hopper) {
        return getContainerAt(hopper.getLevel(), hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ());
    }

    public static List<ItemEntity> getItemsAtAndAbove(Hopper hopper) {
        return hopper.getSuckShape()
            .toAabbs()
            .stream()
            .flatMap(
                aABB -> hopper.getLevel()
                    .getEntitiesOfClass(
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
     * @return the container for the given position or null if none was found
     */
    @Nullable
    public static Container getContainerAt(Level level, double x, double y, double z) {
        Container container = null;
        BlockPos blockPos = new BlockPos(x, y, z);
        BlockState blockState = level.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block instanceof WorldlyContainerHolder) {
            container = ((WorldlyContainerHolder)block).getContainer(blockState, level, blockPos);
        } else if (block.isEntityBlock()) {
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
        if (stack1.getItem() != stack2.getItem()) {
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

    private void setCooldown(int cooldownTime) {
        this.cooldownTime = cooldownTime;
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

    public void entityInside(Entity entity) {
        if (entity instanceof ItemEntity) {
            BlockPos blockPos = this.getBlockPos();
            if (Shapes.joinIsNotEmpty(
                Shapes.create(entity.getBoundingBox().move(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ())), this.getSuckShape(), BooleanOp.AND
            )) {
                this.tryMoveItems(() -> addItem(this, (ItemEntity)entity));
            }
        }
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory player) {
        return new HopperMenu(id, player, this);
    }
}


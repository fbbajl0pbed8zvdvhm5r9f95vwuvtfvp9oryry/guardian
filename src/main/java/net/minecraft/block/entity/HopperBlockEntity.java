package net.minecraft.block.entity;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Hopper;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.SidedInventory;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class HopperBlockEntity extends LootInventoryBlockEntity implements Hopper, Tickable {
    private DefaultedList<ItemStack> inventory = DefaultedList.of(5, ItemStack.EMPTY);
    private int transferCooldown = -1;
    private long lastTickTime;

    public HopperBlockEntity() {
        super(BlockEntityType.HOPPER);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("hopper", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (!this.readLootTable(nbtCompound)) {
            InventoryHelper.fromNbt(nbtCompound, this.inventory);
        }

        if (nbtCompound.contains("CustomName", 8)) {
            this.setCustomName(Text.Serializer.fromJson(nbtCompound.getString("CustomName")));
        }

        this.transferCooldown = nbtCompound.getInt("TransferCooldown");
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            InventoryHelper.toNbt(nbtCompound, this.inventory);
        }

        nbtCompound.putInt("TransferCooldown", this.transferCooldown);
        Text text = this.getCustomName();
        if (text != null) {
            nbtCompound.putString("CustomName", Text.Serializer.toJson(text));
        }

        return nbtCompound;
    }

    @Override
    public int getSize() {
        return this.inventory.size();
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.unpackLoot(null);
        return InventoryHelper.split(this.getInventory(), i, j);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.unpackLoot(null);
        this.getInventory().set(i, itemStack);
        if (itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }
    }

    @Override
    public Text getName() {
        return this.customName != null ? this.customName : new TranslatableText("container.hopper");
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public void tick() {
        if (this.world != null && !this.world.isClient) {
            this.transferCooldown--;
            this.lastTickTime = this.world.getTime();
            if (!this.isOnCooldown()) {
                this.setCooldown(0);
                this.transferItems(() -> pullItem(this));
            }
        }
    }

    private boolean transferItems(Supplier<Boolean> supplier) {
        if (this.world != null && !this.world.isClient) {
            if (!this.isOnCooldown() && this.getBlockState().get(HopperBlock.ENABLED)) {
                boolean bl = false;
                if (!this.isInventoryEmpty()) {
                    bl = this.pushItem();
                }

                if (!this.isFull()) {
                    bl |= supplier.get();
                }

                if (bl) {
                    this.setCooldown(8);
                    this.markDirty();
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    private boolean isInventoryEmpty() {
        for (ItemStack itemStack : this.inventory) {
            if (!itemStack.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean isEmpty() {
        return this.isInventoryEmpty();
    }

    private boolean isFull() {
        for (ItemStack itemStack : this.inventory) {
            if (itemStack.isEmpty() || itemStack.getSize() != itemStack.getMaxSize()) {
                return false;
            }
        }

        return true;
    }

    private boolean pushItem() {
        Inventory inventory = this.getTargetInventory();
        if (inventory == null) {
            return false;
        }

        Direction direction = this.getBlockState().get(HopperBlock.FACING).getOpposite();
        if (this.isFullInventory(inventory, direction)) {
            return false;
        }

        for (int i = 0; i < this.getSize(); i++) {
            if (!this.getItem(i).isEmpty()) {
                ItemStack itemStack = this.getItem(i).copy();
                ItemStack itemStack2 = pushItem(this, inventory, this.removeItem(i, 1), direction);
                if (itemStack2.isEmpty()) {
                    inventory.markDirty();
                    return true;
                }

                this.setItem(i, itemStack);
            }
        }

        return false;
    }

    private boolean isFullInventory(Inventory inventory, Direction direction) {
        if (inventory instanceof SidedInventory) {
            SidedInventory sidedInventory = (SidedInventory)inventory;
            int[] is = sidedInventory.getSlots(direction);

            for (int i : is) {
                ItemStack itemStack = sidedInventory.getItem(i);
                if (itemStack.isEmpty() || itemStack.getSize() != itemStack.getMaxSize()) {
                    return false;
                }
            }
        } else {
            int j = inventory.getSize();

            for (int k = 0; k < j; k++) {
                ItemStack itemStack2 = inventory.getItem(k);
                if (itemStack2.isEmpty() || itemStack2.getSize() != itemStack2.getMaxSize()) {
                    return false;
                }
            }
        }

        return true;
    }

    private static boolean isEmptyInventory(Inventory inventory, Direction direction) {
        if (inventory instanceof SidedInventory) {
            SidedInventory sidedInventory = (SidedInventory)inventory;
            int[] is = sidedInventory.getSlots(direction);

            for (int i : is) {
                if (!sidedInventory.getItem(i).isEmpty()) {
                    return false;
                }
            }
        } else {
            int j = inventory.getSize();

            for (int k = 0; k < j; k++) {
                if (!inventory.getItem(k).isEmpty()) {
                    return false;
                }
            }
        }

        return true;
    }

    public static boolean pullItem(Hopper hopper) {
        Inventory inventory = getInventoryAbove(hopper);
        if (inventory != null) {
            Direction direction = Direction.DOWN;
            if (isEmptyInventory(inventory, direction)) {
                return false;
            }

            if (inventory instanceof SidedInventory) {
                SidedInventory sidedInventory = (SidedInventory)inventory;
                int[] is = sidedInventory.getSlots(direction);

                for (int i : is) {
                    if (pullItems(hopper, inventory, i, direction)) {
                        return true;
                    }
                }
            } else {
                int j = inventory.getSize();

                for (int k = 0; k < j; k++) {
                    if (pullItems(hopper, inventory, k, direction)) {
                        return true;
                    }
                }
            }
        } else {
            for (ItemEntity itemEntity : getItem(hopper)) {
                if (pickUpItem(hopper, itemEntity)) {
                    return true;
                }
            }
        }

        return false;
    }

    private static boolean pullItems(Hopper hopper, Inventory inventory, int i, Direction direction) {
        ItemStack itemStack = inventory.getItem(i);
        if (!itemStack.isEmpty() && canPullItem(inventory, itemStack, i, direction)) {
            ItemStack itemStack2 = itemStack.copy();
            ItemStack itemStack3 = pushItem(inventory, hopper, inventory.removeItem(i, 1), null);
            if (itemStack3.isEmpty()) {
                inventory.markDirty();
                return true;
            }

            inventory.setItem(i, itemStack2);
        }

        return false;
    }

    public static boolean pickUpItem(Inventory inventory, ItemEntity itemEntity) {
        boolean bl = false;
        ItemStack itemStack = itemEntity.getItem().copy();
        ItemStack itemStack2 = pushItem(null, inventory, itemStack, null);
        if (itemStack2.isEmpty()) {
            bl = true;
            itemEntity.remove();
        } else {
            itemEntity.setItem(itemStack2);
        }

        return bl;
    }

    public static ItemStack pushItem(@Nullable Inventory inventory, Inventory inventory2, ItemStack itemStack, @Nullable Direction direction) {
        if (inventory2 instanceof SidedInventory && direction != null) {
            SidedInventory sidedInventory = (SidedInventory)inventory2;
            int[] is = sidedInventory.getSlots(direction);

            for (int i = 0; i < is.length && !itemStack.isEmpty(); i++) {
                itemStack = pushItem(inventory, inventory2, itemStack, is[i], direction);
            }
        } else {
            int j = inventory2.getSize();

            for (int k = 0; k < j && !itemStack.isEmpty(); k++) {
                itemStack = pushItem(inventory, inventory2, itemStack, k, direction);
            }
        }

        return itemStack;
    }

    private static boolean canPushItem(Inventory inventory, ItemStack itemStack, int i, @Nullable Direction direction) {
        return !inventory.isItemAllowed(i, itemStack)
            ? false
            : !(inventory instanceof SidedInventory) || ((SidedInventory)inventory).canPushItem(i, itemStack, direction);
    }

    private static boolean canPullItem(Inventory inventory, ItemStack itemStack, int i, Direction direction) {
        return !(inventory instanceof SidedInventory) || ((SidedInventory)inventory).canPullItem(i, itemStack, direction);
    }

    private static ItemStack pushItem(@Nullable Inventory inventory, Inventory inventory2, ItemStack itemStack, int i, @Nullable Direction direction) {
        ItemStack itemStack2 = inventory2.getItem(i);
        if (canPushItem(inventory2, itemStack, i, direction)) {
            boolean bl = false;
            boolean bl2 = inventory2.isEmpty();
            if (itemStack2.isEmpty()) {
                inventory2.setItem(i, itemStack);
                itemStack = ItemStack.EMPTY;
                bl = true;
            } else if (canMergeItems(itemStack2, itemStack)) {
                int j = itemStack.getMaxSize() - itemStack2.getSize();
                int k = Math.min(itemStack.getSize(), j);
                itemStack.decrease(k);
                itemStack2.increase(k);
                bl = k > 0;
            }

            if (bl) {
                if (bl2 && inventory2 instanceof HopperBlockEntity) {
                    HopperBlockEntity hopperBlockEntity = (HopperBlockEntity)inventory2;
                    if (!hopperBlockEntity.isOnCustomCooldown()) {
                        int l = 0;
                        if (inventory instanceof HopperBlockEntity) {
                            HopperBlockEntity hopperBlockEntity2 = (HopperBlockEntity)inventory;
                            if (hopperBlockEntity.lastTickTime >= hopperBlockEntity2.lastTickTime) {
                                l = 1;
                            }
                        }

                        hopperBlockEntity.setCooldown(8 - l);
                    }
                }

                inventory2.markDirty();
            }
        }

        return itemStack;
    }

    @Nullable
    private Inventory getTargetInventory() {
        Direction direction = this.getBlockState().get(HopperBlock.FACING);
        return getInventory(this.getWorld(), this.pos.offset(direction));
    }

    @Nullable
    public static Inventory getInventoryAbove(Hopper hopper) {
        return getInventoryAt(hopper.getWorld(), hopper.getX(), hopper.getY() + 1.0, hopper.getZ());
    }

    public static List<ItemEntity> getItem(Hopper hopper) {
        return hopper.getSuckArea()
            .getBoundingBoxes()
            .stream()
            .flatMap(
                box -> hopper.getWorld()
                    .getEntitiesOfType(ItemEntity.class, box.moved(hopper.getX() - 0.5, hopper.getY() - 0.5, hopper.getZ() - 0.5), EntityFilter.ALIVE)
                    .stream()
            )
            .collect(Collectors.toList());
    }

    @Nullable
    public static Inventory getInventory(World world, BlockPos blockPos) {
        return getInventoryAt(world, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
    }

    @Nullable
    public static Inventory getInventoryAt(World world, double d, double e, double f) {
        Inventory inventory = null;
        BlockPos blockPos = new BlockPos(d, e, f);
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block.hasBlockEntity()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof Inventory) {
                inventory = (Inventory)blockEntity;
                if (inventory instanceof ChestBlockEntity && block instanceof ChestBlock) {
                    inventory = ((ChestBlock)block).getCombinedMenuProvider(blockState, world, blockPos, true);
                }
            }
        }

        if (inventory == null) {
            List<Entity> list = world.getEntities(null, new Box(d - 0.5, e - 0.5, f - 0.5, d + 0.5, e + 0.5, f + 0.5), EntityFilter.INVENTORY);
            if (!list.isEmpty()) {
                inventory = (Inventory)list.get(world.random.nextInt(list.size()));
            }
        }

        return inventory;
    }

    private static boolean canMergeItems(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack.getItem() != itemStack2.getItem()) {
            return false;
        } else if (itemStack.getDamage() != itemStack2.getDamage()) {
            return false;
        } else {
            return itemStack.getSize() > itemStack.getMaxSize() ? false : ItemStack.matchesNbt(itemStack, itemStack2);
        }
    }

    @Override
    public double getX() {
        return this.pos.getX() + 0.5;
    }

    @Override
    public double getY() {
        return this.pos.getY() + 0.5;
    }

    @Override
    public double getZ() {
        return this.pos.getZ() + 0.5;
    }

    private void setCooldown(int i) {
        this.transferCooldown = i;
    }

    private boolean isOnCooldown() {
        return this.transferCooldown > 0;
    }

    private boolean isOnCustomCooldown() {
        return this.transferCooldown > 8;
    }

    @Override
    public String getMenuType() {
        return "minecraft:hopper";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        this.unpackLoot(playerEntity);
        return new HopperMenu(playerInventory, this, playerEntity);
    }

    @Override
    protected DefaultedList<ItemStack> getInventory() {
        return this.inventory;
    }

    @Override
    protected void setInventory(DefaultedList<ItemStack> defaultedList) {
        this.inventory = defaultedList;
    }

    public void onEntityCollision(Entity entity) {
        if (entity instanceof ItemEntity) {
            BlockPos blockPos = this.getPos();
            if (VoxelShapes.overlap(
                VoxelShapes.block(entity.getShape().moved(-blockPos.getX(), -blockPos.getY(), -blockPos.getZ())), this.getSuckArea(), BooleanOp.AND
            )) {
                this.transferItems(() -> pickUpItem(this, (ItemEntity)entity));
            }
        }
    }
}


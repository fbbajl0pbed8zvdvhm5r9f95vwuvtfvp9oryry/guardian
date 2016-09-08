package net.minecraft.block.entity;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.HopperBlock;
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
import net.minecraft.nbt.NbtList;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.Tickable;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class HopperBlockEntity extends LootInventoryBlockEntity implements Hopper, Tickable {
    private DefaultedList<ItemStack> inventory = DefaultedList.of(5, ItemStack.EMPTY);
    private String customName;
    private int transferCooldown = -1;
    private long lastTickTime;

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix(HopperBlockEntity.class, "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        this.inventory = DefaultedList.of(this.getSize(), ItemStack.EMPTY);
        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }

        this.transferCooldown = nbtCompound.getInt("TransferCooldown");
        if (!this.readLootTable(nbtCompound)) {
            NbtList nbtList = nbtCompound.getList("Items", 10);

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot");
                if (j >= 0 && j < this.inventory.size()) {
                    this.inventory.set(j, new ItemStack(nbtCompound2));
                }
            }
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            NbtList nbtList = new NbtList();

            for (int i = 0; i < this.inventory.size(); i++) {
                ItemStack itemStack = this.inventory.get(i);
                if (!itemStack.isEmpty()) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    itemStack.writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }

        nbtCompound.putInt("TransferCooldown", this.transferCooldown);
        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
    }

    @Override
    public int getSize() {
        return this.inventory.size();
    }

    @Override
    public ItemStack getItem(int i) {
        this.unpackLoot(null);
        return this.inventory.get(i);
    }

    @Override
    public ItemStack removeItem(int i, int j) {
        this.unpackLoot(null);
        return InventoryHelper.split(this.inventory, i, j);
    }

    @Override
    public ItemStack removeItemQuietly(int i) {
        this.unpackLoot(null);
        return InventoryHelper.remove(this.inventory, i);
    }

    @Override
    public void setItem(int i, ItemStack itemStack) {
        this.unpackLoot(null);
        this.inventory.set(i, itemStack);
        if (!itemStack.isEmpty() && itemStack.getSize() > this.getMaxStackSize()) {
            itemStack.setSize(this.getMaxStackSize());
        }
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.hopper";
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null && !this.customName.isEmpty();
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(playerEntity.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
    }

    @Override
    public boolean isItemAllowed(int i, ItemStack itemStack) {
        return true;
    }

    @Override
    public void tick() {
        if (this.world != null && !this.world.isClient) {
            this.transferCooldown--;
            this.lastTickTime = this.world.getTime();
            if (!this.isOnCooldown()) {
                this.setCooldown(0);
                this.transferItems();
            }
        }
    }

    public boolean transferItems() {
        if (this.world != null && !this.world.isClient) {
            if (!this.isOnCooldown() && HopperBlock.isEnabled(this.getBlockMetadata())) {
                boolean bl = false;
                if (!this.isInventoryEmpty()) {
                    bl = this.pushItem();
                }

                if (!this.isFull()) {
                    bl = pullItem(this) || bl;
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

        Direction direction = HopperBlock.getFacing(this.getBlockMetadata()).getOpposite();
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

            for (int k : is) {
                ItemStack itemStack = sidedInventory.getItem(k);
                if (itemStack.isEmpty() || itemStack.getSize() != itemStack.getMaxSize()) {
                    return false;
                }
            }
        } else {
            int l = inventory.getSize();

            for (int m = 0; m < l; m++) {
                ItemStack itemStack2 = inventory.getItem(m);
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

            for (int k : is) {
                if (!sidedInventory.getItem(k).isEmpty()) {
                    return false;
                }
            }
        } else {
            int l = inventory.getSize();

            for (int m = 0; m < l; m++) {
                if (!inventory.getItem(m).isEmpty()) {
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

                for (int k : is) {
                    if (pullItems(hopper, inventory, k, direction)) {
                        return true;
                    }
                }
            } else {
                int l = inventory.getSize();

                for (int m = 0; m < l; m++) {
                    if (pullItems(hopper, inventory, m, direction)) {
                        return true;
                    }
                }
            }
        } else {
            for (ItemEntity itemEntity : getItem(hopper.getWorld(), hopper.getX(), hopper.getY(), hopper.getZ())) {
                if (pickUpItem(null, hopper, itemEntity)) {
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

    public static boolean pickUpItem(Inventory inventory, Inventory inventory2, ItemEntity itemEntity) {
        boolean bl = false;
        if (itemEntity == null) {
            return false;
        }

        ItemStack itemStack = itemEntity.getItem().copy();
        ItemStack itemStack2 = pushItem(inventory, inventory2, itemStack, null);
        if (itemStack2.isEmpty()) {
            bl = true;
            itemEntity.remove();
        } else {
            itemEntity.setItem(itemStack2);
        }

        return bl;
    }

    public static ItemStack pushItem(Inventory inventory, Inventory inventory2, ItemStack itemStack, @Nullable Direction direction) {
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

    private static boolean canPushItem(Inventory inventory, ItemStack itemStack, int i, Direction direction) {
        return !inventory.isItemAllowed(i, itemStack)
            ? false
            : !(inventory instanceof SidedInventory) || ((SidedInventory)inventory).canPushItem(i, itemStack, direction);
    }

    private static boolean canPullItem(Inventory inventory, ItemStack itemStack, int i, Direction direction) {
        return !(inventory instanceof SidedInventory) || ((SidedInventory)inventory).canPullItem(i, itemStack, direction);
    }

    private static ItemStack pushItem(Inventory inventory, Inventory inventory2, ItemStack itemStack, int i, Direction direction) {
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
                    int l = 0;
                    if (inventory != null && inventory instanceof HopperBlockEntity) {
                        HopperBlockEntity hopperBlockEntity2 = (HopperBlockEntity)inventory;
                        if (hopperBlockEntity.lastTickTime >= hopperBlockEntity2.lastTickTime) {
                            l = 1;
                        }
                    }

                    hopperBlockEntity.setCooldown(8 - l);
                }

                inventory2.markDirty();
            }
        }

        return itemStack;
    }

    private Inventory getTargetInventory() {
        Direction direction = HopperBlock.getFacing(this.getBlockMetadata());
        return getInventoryAt(this.getWorld(), this.getX() + direction.getOffsetX(), this.getY() + direction.getOffsetY(), this.getZ() + direction.getOffsetZ());
    }

    public static Inventory getInventoryAbove(Hopper hopper) {
        return getInventoryAt(hopper.getWorld(), hopper.getX(), hopper.getY() + 1.0, hopper.getZ());
    }

    public static List<ItemEntity> getItem(World world, double d, double e, double f) {
        return world.getEntitiesOfType(ItemEntity.class, new Box(d - 0.5, e, f - 0.5, d + 0.5, e + 1.5, f + 0.5), EntityFilter.ALIVE);
    }

    public static Inventory getInventoryAt(World world, double d, double e, double f) {
        Inventory inventory = null;
        int i = MathHelper.floor(d);
        int j = MathHelper.floor(e);
        int k = MathHelper.floor(f);
        BlockPos blockPos = new BlockPos(i, j, k);
        Block block = world.getBlockState(blockPos).getBlock();
        if (block.hasBlockEntity()) {
            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof Inventory) {
                inventory = (Inventory)blockEntity;
                if (inventory instanceof ChestBlockEntity && block instanceof ChestBlock) {
                    inventory = ((ChestBlock)block).getCombinedMenuProvider(world, blockPos, true);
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
        } else if (itemStack.getMetadata() != itemStack2.getMetadata()) {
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

    public void setCooldown(int i) {
        this.transferCooldown = i;
    }

    public boolean isOnCooldown() {
        return this.transferCooldown > 0;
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
    public int getData(int i) {
        return 0;
    }

    @Override
    public void setData(int i, int j) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        this.unpackLoot(null);
        this.inventory.clear();
    }
}


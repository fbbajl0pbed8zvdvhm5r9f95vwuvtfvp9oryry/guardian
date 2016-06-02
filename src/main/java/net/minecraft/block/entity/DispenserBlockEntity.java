package net.minecraft.block.entity;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.datafix.References;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;

public class DispenserBlockEntity extends LootInventoryBlockEntity implements Inventory {
    private static final Random RANDOM = new Random();
    private ItemStack[] inventory = new ItemStack[9];
    protected String customName;

    @Override
    public int getSize() {
        return 9;
    }

    @Nullable
    @Override
    public ItemStack getItem(int i) {
        this.unpackLoot(null);
        return this.inventory[i];
    }

    @Nullable
    @Override
    public ItemStack removeItem(int i, int j) {
        this.unpackLoot(null);
        ItemStack itemStack = InventoryHelper.split(this.inventory, i, j);
        if (itemStack != null) {
            this.markDirty();
        }

        return itemStack;
    }

    @Nullable
    @Override
    public ItemStack removeItemQuietly(int i) {
        this.unpackLoot(null);
        return InventoryHelper.remove(this.inventory, i);
    }

    public int pickNonEmptySlot() {
        this.unpackLoot(null);
        int i = -1;
        int j = 1;

        for (int k = 0; k < this.inventory.length; k++) {
            if (this.inventory[k] != null && RANDOM.nextInt(j++) == 0) {
                i = k;
            }
        }

        return i;
    }

    @Override
    public void setItem(int i, @Nullable ItemStack itemStack) {
        this.unpackLoot(null);
        this.inventory[i] = itemStack;
        if (itemStack != null && itemStack.size > this.getMaxStackSize()) {
            itemStack.size = this.getMaxStackSize();
        }

        this.markDirty();
    }

    public int insertItem(ItemStack itemStack) {
        for (int i = 0; i < this.inventory.length; i++) {
            if (this.inventory[i] == null || this.inventory[i].getItem() == null) {
                this.setItem(i, itemStack);
                return i;
            }
        }

        return -1;
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.dispenser";
    }

    public void setCustomName(String string) {
        this.customName = string;
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Trap", "Items"));
    }

    @Override
    public void readNbt(NbtCompound nbtCompound) {
        super.readNbt(nbtCompound);
        if (!this.readLootTable(nbtCompound)) {
            NbtList nbtList = nbtCompound.getList("Items", 10);
            this.inventory = new ItemStack[this.getSize()];

            for (int i = 0; i < nbtList.size(); i++) {
                NbtCompound nbtCompound2 = nbtList.getCompound(i);
                int j = nbtCompound2.getByte("Slot") & 255;
                if (j >= 0 && j < this.inventory.length) {
                    this.inventory[j] = ItemStack.fromNbt(nbtCompound2);
                }
            }
        }

        if (nbtCompound.contains("CustomName", 8)) {
            this.customName = nbtCompound.getString("CustomName");
        }
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbtCompound) {
        super.writeNbt(nbtCompound);
        if (!this.writeLootTable(nbtCompound)) {
            NbtList nbtList = new NbtList();

            for (int i = 0; i < this.inventory.length; i++) {
                if (this.inventory[i] != null) {
                    NbtCompound nbtCompound2 = new NbtCompound();
                    nbtCompound2.putByte("Slot", (byte)i);
                    this.inventory[i].writeNbt(nbtCompound2);
                    nbtList.addElement(nbtCompound2);
                }
            }

            nbtCompound.put("Items", nbtList);
        }

        if (this.hasCustomName()) {
            nbtCompound.putString("CustomName", this.customName);
        }

        return nbtCompound;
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
    public String getMenuType() {
        return "minecraft:dispenser";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory playerInventory, PlayerEntity playerEntity) {
        this.unpackLoot(playerEntity);
        return new DispenserMenu(playerInventory, this);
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

        for (int i = 0; i < this.inventory.length; i++) {
            this.inventory[i] = null;
        }
    }
}


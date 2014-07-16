package net.minecraft.block.entity;

import java.util.Random;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class DispenserBlockEntity extends InventoryBlockEntity implements Inventory {
    private static final Random RANDOM = new Random();
    private ItemStack[] inventory = new ItemStack[9];
    protected String customName;

    @Override
    public int getSize() {
        return 9;
    }

    @Override
    public ItemStack getItem(int var1) {
        return this.inventory[var1];
    }

    @Override
    public ItemStack removeItem(int var1, int var2) {
        if (this.inventory[var1] != null) {
            if (this.inventory[var1].size <= var2) {
                ItemStack var4 = this.inventory[var1];
                this.inventory[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.inventory[var1].split(var2);
            if (this.inventory[var1].size == 0) {
                this.inventory[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeItemQuietly(int var1) {
        if (this.inventory[var1] != null) {
            ItemStack var2 = this.inventory[var1];
            this.inventory[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    public int pickNonEmptySlot() {
        int var1 = -1;
        int var2 = 1;

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            if (this.inventory[var3] != null && RANDOM.nextInt(var2++) == 0) {
                var1 = var3;
            }
        }

        return var1;
    }

    @Override
    public void setItem(int var1, ItemStack var2) {
        this.inventory[var1] = var2;
        if (var2 != null && var2.size > this.getMaxStackSize()) {
            var2.size = this.getMaxStackSize();
        }

        this.markDirty();
    }

    public int insertItem(ItemStack var1) {
        for (int var2 = 0; var2 < this.inventory.length; var2++) {
            if (this.inventory[var2] == null || this.inventory[var2].getItem() == null) {
                this.setItem(var2, var1);
                return var2;
            }
        }

        return -1;
    }

    @Override
    public String getName() {
        return this.hasCustomName() ? this.customName : "container.dispenser";
    }

    public void setCustomName(String var1) {
        this.customName = var1;
    }

    @Override
    public boolean hasCustomName() {
        return this.customName != null;
    }

    @Override
    public void readNbt(NbtCompound var1) {
        super.readNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.inventory = new ItemStack[this.getSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.inventory.length) {
                this.inventory[var5] = ItemStack.fromNbt(var4);
            }
        }

        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void writeNbt(NbtCompound var1) {
        super.writeNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.inventory.length; var3++) {
            if (this.inventory[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.inventory[var3].writeNbt(var4);
                var2.addElement(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public int getMaxStackSize() {
        return 64;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onOpen(PlayerEntity var1) {
    }

    @Override
    public void onClose(PlayerEntity var1) {
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public String getMenuType() {
        return "minecraft:dispenser";
    }

    @Override
    public InventoryMenu createMenu(PlayerInventory var1, PlayerEntity var2) {
        return new DispenserMenu(var1, this);
    }

    @Override
    public int getData(int var1) {
        return 0;
    }

    @Override
    public void setData(int var1, int var2) {
    }

    @Override
    public int getDataSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.inventory.length; var1++) {
            this.inventory[var1] = null;
        }
    }
}


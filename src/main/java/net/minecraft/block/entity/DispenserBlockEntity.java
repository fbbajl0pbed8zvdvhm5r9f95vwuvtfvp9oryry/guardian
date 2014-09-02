package net.minecraft.block.entity;

import java.util.Random;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.screen.Generic3x3ScreenHandler;
import net.minecraft.screen.ScreenHandler;

public class DispenserBlockEntity extends LockableContainerBlockEntity implements Inventory {
    private static final Random RANDOM = new Random();
    private ItemStack[] items = new ItemStack[9];
    protected String customName;

    @Override
    public int getInvSize() {
        return 9;
    }

    @Override
    public ItemStack getInvStack(int var1) {
        return this.items[var1];
    }

    @Override
    public ItemStack takeInvStack(int var1, int var2) {
        if (this.items[var1] != null) {
            if (this.items[var1].count <= var2) {
                ItemStack var4 = this.items[var1];
                this.items[var1] = null;
                this.markDirty();
                return var4;
            }

            ItemStack var3 = this.items[var1].split(var2);
            if (this.items[var1].count == 0) {
                this.items[var1] = null;
            }

            this.markDirty();
            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ItemStack removeInvStack(int var1) {
        if (this.items[var1] != null) {
            ItemStack var2 = this.items[var1];
            this.items[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    public int chooseNonEmptySlot() {
        int var1 = -1;
        int var2 = 1;

        for (int var3 = 0; var3 < this.items.length; var3++) {
            if (this.items[var3] != null && RANDOM.nextInt(var2++) == 0) {
                var1 = var3;
            }
        }

        return var1;
    }

    @Override
    public void setInvStack(int var1, ItemStack var2) {
        this.items[var1] = var2;
        if (var2 != null && var2.count > this.getInvMaxStackAmount()) {
            var2.count = this.getInvMaxStackAmount();
        }

        this.markDirty();
    }

    public int addToFirstFreeSlot(ItemStack var1) {
        for (int var2 = 0; var2 < this.items.length; var2++) {
            if (this.items[var2] == null || this.items[var2].getItem() == null) {
                this.setInvStack(var2, var1);
                return var2;
            }
        }

        return -1;
    }

    @Override
    public String getTranslationKey() {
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
    public void fromNbt(NbtCompound var1) {
        super.fromNbt(var1);
        NbtList var2 = var1.getList("Items", 10);
        this.items = new ItemStack[this.getInvSize()];

        for (int var3 = 0; var3 < var2.size(); var3++) {
            NbtCompound var4 = var2.getCompound(var3);
            int var5 = var4.getByte("Slot") & 255;
            if (var5 >= 0 && var5 < this.items.length) {
                this.items[var5] = ItemStack.fromNbt(var4);
            }
        }

        if (var1.contains("CustomName", 8)) {
            this.customName = var1.getString("CustomName");
        }
    }

    @Override
    public void toNbt(NbtCompound var1) {
        super.toNbt(var1);
        NbtList var2 = new NbtList();

        for (int var3 = 0; var3 < this.items.length; var3++) {
            if (this.items[var3] != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var3);
                this.items[var3].toNbt(var4);
                var2.add(var4);
            }
        }

        var1.put("Items", var2);
        if (this.hasCustomName()) {
            var1.putString("CustomName", this.customName);
        }
    }

    @Override
    public int getInvMaxStackAmount() {
        return 64;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.world.getBlockEntity(this.pos) != this
            ? false
            : !(var1.squaredDistanceTo(this.pos.getX() + 0.5, this.pos.getY() + 0.5, this.pos.getZ() + 0.5) > 64.0);
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }

    @Override
    public String getId() {
        return "minecraft:dispenser";
    }

    @Override
    public ScreenHandler createScreenHandler(PlayerInventory var1, PlayerEntity var2) {
        return new Generic3x3ScreenHandler(var1, this);
    }

    @Override
    public int getProperty(int var1) {
        return 0;
    }

    @Override
    public void setProperty(int var1, int var2) {
    }

    @Override
    public int getProperties() {
        return 0;
    }

    @Override
    public void clear() {
        for (int var1 = 0; var1 < this.items.length; var1++) {
            this.items[var1] = null;
        }
    }
}


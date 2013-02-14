package net.minecraft.inventory;

import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class EnderChestInventory extends SimpleInventory {
    private EnderChestBlockEntity enderChest;

    public EnderChestInventory() {
        super("container.enderchest", false, 27);
    }

    public void setCurrentBlockEntity(EnderChestBlockEntity var1) {
        this.enderChest = var1;
    }

    public void readNbt(NbtList<NbtCompound> var1) {
        for (int var2 = 0; var2 < this.getSize(); var2++) {
            this.setItem(var2, null);
        }

        for (int var5 = 0; var5 < var1.size(); var5++) {
            NbtCompound var3 = (NbtCompound)var1.get(var5);
            int var4 = var3.getByte("Slot") & 255;
            if (var4 >= 0 && var4 < this.getSize()) {
                this.setItem(var4, ItemStack.fromNbt(var3));
            }
        }
    }

    public NbtList<NbtCompound> toNbt() {
        NbtList var1 = new NbtList("EnderItems");

        for (int var2 = 0; var2 < this.getSize(); var2++) {
            ItemStack var3 = this.getItem(var2);
            if (var3 != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var2);
                var3.writeNbt(var4);
                var1.addElement(var4);
            }
        }

        return var1;
    }

    @Override
    public boolean isValid(PlayerEntity var1) {
        return this.enderChest != null && !this.enderChest.isValid(var1) ? false : super.isValid(var1);
    }

    @Override
    public void onOpen() {
        if (this.enderChest != null) {
            this.enderChest.onOpen();
        }

        super.onOpen();
    }

    @Override
    public void onClose() {
        if (this.enderChest != null) {
            this.enderChest.onClose();
        }

        super.onClose();
        this.enderChest = null;
    }

    @Override
    public boolean isItemAllowed(int var1, ItemStack var2) {
        return true;
    }
}


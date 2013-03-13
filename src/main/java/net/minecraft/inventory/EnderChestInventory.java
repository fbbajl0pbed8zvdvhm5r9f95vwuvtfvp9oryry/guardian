package net.minecraft.inventory;

import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

public class EnderChestInventory extends SimpleInventory {
    private EnderChestBlockEntity blockEntity;

    public EnderChestInventory() {
        super("container.enderchest", false, 27);
    }

    public void setBlockEntity(EnderChestBlockEntity var1) {
        this.blockEntity = var1;
    }

    public void readNbtList(NbtList var1) {
        for (int var2 = 0; var2 < this.getInvSize(); var2++) {
            this.setInvStack(var2, null);
        }

        for (int var5 = 0; var5 < var1.size(); var5++) {
            NbtCompound var3 = (NbtCompound)var1.getItem(var5);
            int var4 = var3.getByte("Slot") & 255;
            if (var4 >= 0 && var4 < this.getInvSize()) {
                this.setInvStack(var4, ItemStack.fromNbt(var3));
            }
        }
    }

    public NbtList toNbtList() {
        NbtList var1 = new NbtList("EnderItems");

        for (int var2 = 0; var2 < this.getInvSize(); var2++) {
            ItemStack var3 = this.getInvStack(var2);
            if (var3 != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var2);
                var3.toNbt(var4);
                var1.addItem(var4);
            }
        }

        return var1;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.blockEntity != null && !this.blockEntity.canPlayerUse(var1) ? false : super.canPlayerUseInv(var1);
    }

    @Override
    public void method_2390() {
        if (this.blockEntity != null) {
            this.blockEntity.onOpen();
        }

        super.method_2390();
    }

    @Override
    public void method_2387() {
        if (this.blockEntity != null) {
            this.blockEntity.onClose();
        }

        super.method_2387();
        this.blockEntity = null;
    }

    @Override
    public boolean isValidInvStack(int var1, ItemStack var2) {
        return true;
    }
}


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
            NbtCompound var3 = var1.getCompound(var5);
            int var4 = var3.getByte("Slot") & 255;
            if (var4 >= 0 && var4 < this.getInvSize()) {
                this.setInvStack(var4, ItemStack.fromNbt(var3));
            }
        }
    }

    public NbtList toNbtList() {
        NbtList var1 = new NbtList();

        for (int var2 = 0; var2 < this.getInvSize(); var2++) {
            ItemStack var3 = this.getInvStack(var2);
            if (var3 != null) {
                NbtCompound var4 = new NbtCompound();
                var4.putByte("Slot", (byte)var2);
                var3.toNbt(var4);
                var1.add(var4);
            }
        }

        return var1;
    }

    @Override
    public boolean canPlayerUseInv(PlayerEntity var1) {
        return this.blockEntity != null && !this.blockEntity.canPlayerUse(var1) ? false : super.canPlayerUseInv(var1);
    }

    @Override
    public void onInvOpen(PlayerEntity var1) {
        if (this.blockEntity != null) {
            this.blockEntity.onOpen();
        }

        super.onInvOpen(var1);
    }

    @Override
    public void onInvClose(PlayerEntity var1) {
        if (this.blockEntity != null) {
            this.blockEntity.onClose();
        }

        super.onInvClose(var1);
        this.blockEntity = null;
    }
}


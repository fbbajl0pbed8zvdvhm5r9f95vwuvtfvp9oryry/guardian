package net.minecraft.inventory;

import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.text.TranslatableText;

public class EnderChestInventory extends SimpleInventory {
    private EnderChestBlockEntity enderChest;

    public EnderChestInventory() {
        super(new TranslatableText("container.enderchest"), 27);
    }

    public void setCurrentBlockEntity(EnderChestBlockEntity enderChestBlockEntity) {
        this.enderChest = enderChestBlockEntity;
    }

    public void readNbt(NbtList nbtList) {
        for (int i = 0; i < this.getSize(); i++) {
            this.setItem(i, ItemStack.EMPTY);
        }

        for (int j = 0; j < nbtList.size(); j++) {
            NbtCompound nbtCompound = nbtList.getCompound(j);
            int k = nbtCompound.getByte("Slot") & 255;
            if (k >= 0 && k < this.getSize()) {
                this.setItem(k, ItemStack.fromNbt(nbtCompound));
            }
        }
    }

    public NbtList toNbt() {
        NbtList nbtList = new NbtList();

        for (int i = 0; i < this.getSize(); i++) {
            ItemStack itemStack = this.getItem(i);
            if (!itemStack.isEmpty()) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putByte("Slot", (byte)i);
                itemStack.writeNbt(nbtCompound);
                nbtList.addElement(nbtCompound);
            }
        }

        return nbtList;
    }

    @Override
    public boolean isValid(PlayerEntity playerEntity) {
        return this.enderChest != null && !this.enderChest.isValid(playerEntity) ? false : super.isValid(playerEntity);
    }

    @Override
    public void onOpen(PlayerEntity playerEntity) {
        if (this.enderChest != null) {
            this.enderChest.onOpen();
        }

        super.onOpen(playerEntity);
    }

    @Override
    public void onClose(PlayerEntity playerEntity) {
        if (this.enderChest != null) {
            this.enderChest.onClose();
        }

        super.onClose(playerEntity);
        this.enderChest = null;
    }
}


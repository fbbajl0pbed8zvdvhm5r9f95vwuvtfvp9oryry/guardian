package net.minecraft.client;

import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;

@Environment(EnvType.CLIENT)
public class Hotbar extends ArrayList<ItemStack> {
    public static final int CAPACITY = PlayerInventory.getHotbarSize();

    public Hotbar() {
        this.ensureCapacity(CAPACITY);

        for (int i = 0; i < CAPACITY; i++) {
            this.add(ItemStack.EMPTY);
        }
    }

    public NbtList toNbt() {
        NbtList nbtList = new NbtList();

        for (int i = 0; i < CAPACITY; i++) {
            nbtList.addElement(this.get(i).writeNbt(new NbtCompound()));
        }

        return nbtList;
    }

    public void readNbt(NbtList nbtList) {
        for (int i = 0; i < CAPACITY; i++) {
            this.set(i, new ItemStack(nbtList.getCompound(i)));
        }
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < CAPACITY; i++) {
            if (!this.get(i).isEmpty()) {
                return false;
            }
        }

        return true;
    }
}


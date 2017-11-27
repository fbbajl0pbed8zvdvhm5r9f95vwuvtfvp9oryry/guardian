package net.minecraft.inventory;

import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.DefaultedList;

public class InventoryHelper {
    public static ItemStack split(List<ItemStack> list, int i, int j) {
        return i >= 0 && i < list.size() && !list.get(i).isEmpty() && j > 0 ? list.get(i).split(j) : ItemStack.EMPTY;
    }

    public static ItemStack remove(List<ItemStack> list, int i) {
        return i >= 0 && i < list.size() ? list.set(i, ItemStack.EMPTY) : ItemStack.EMPTY;
    }

    public static NbtCompound toNbt(NbtCompound nbtCompound, DefaultedList<ItemStack> defaultedList) {
        return toNbt(nbtCompound, defaultedList, true);
    }

    public static NbtCompound toNbt(NbtCompound nbtCompound, DefaultedList<ItemStack> defaultedList, boolean bl) {
        NbtList nbtList = new NbtList();

        for (int i = 0; i < defaultedList.size(); i++) {
            ItemStack itemStack = defaultedList.get(i);
            if (!itemStack.isEmpty()) {
                NbtCompound nbtCompound2 = new NbtCompound();
                nbtCompound2.putByte("Slot", (byte)i);
                itemStack.writeNbt(nbtCompound2);
                nbtList.addElement(nbtCompound2);
            }
        }

        if (!nbtList.isEmpty() || bl) {
            nbtCompound.put("Items", nbtList);
        }

        return nbtCompound;
    }

    public static void fromNbt(NbtCompound nbtCompound, DefaultedList<ItemStack> defaultedList) {
        NbtList nbtList = nbtCompound.getList("Items", 10);

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound2 = nbtList.getCompound(i);
            int j = nbtCompound2.getByte("Slot") & 255;
            if (j >= 0 && j < defaultedList.size()) {
                defaultedList.set(j, ItemStack.fromNbt(nbtCompound2));
            }
        }
    }
}


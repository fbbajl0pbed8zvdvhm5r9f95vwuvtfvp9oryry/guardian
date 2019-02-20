package net.minecraft.item;

import net.minecraft.nbt.NbtCompound;

public interface DyeableArmorItem {
    default boolean hasColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", 99);
    }

    default int getColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", 99) ? nbtCompound.getInt("color") : 10511680;
    }

    default void removeColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        if (nbtCompound != null && nbtCompound.contains("color")) {
            nbtCompound.remove("color");
        }
    }

    default void setColor(ItemStack itemStack, int i) {
        itemStack.getOrCreateNbt("display").putInt("color", i);
    }
}


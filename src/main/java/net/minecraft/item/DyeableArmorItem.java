package net.minecraft.item;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.nbt.NbtCompound;

public class DyeableArmorItem extends ArmorItem {
    public DyeableArmorItem(ArmorTier armorTier, EquipmentSlot equipmentSlot, Item.Properties properties) {
        super(armorTier, equipmentSlot, properties);
    }

    public boolean hasColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", 99);
    }

    public int getColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        return nbtCompound != null && nbtCompound.contains("color", 99) ? nbtCompound.getInt("color") : 10511680;
    }

    public void removeColor(ItemStack itemStack) {
        NbtCompound nbtCompound = itemStack.getNbt("display");
        if (nbtCompound != null && nbtCompound.contains("color")) {
            nbtCompound.remove("color");
        }
    }

    public void setColor(ItemStack itemStack, int i) {
        itemStack.getOrCreateNbt("display").putInt("color", i);
    }
}


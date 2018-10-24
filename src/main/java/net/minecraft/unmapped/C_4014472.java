package net.minecraft.unmapped;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentCategory;
import net.minecraft.entity.EquipmentSlot;

public class C_4014472 extends Enchantment {
    public C_4014472(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.f_6371291, equipmentSlots);
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 12 + (i - 1) * 20;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}


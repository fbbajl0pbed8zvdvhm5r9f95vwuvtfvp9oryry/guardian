package net.minecraft.unmapped;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentCategory;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.EquipmentSlot;

public class C_6345313 extends Enchantment {
    public C_6345313(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.f_6371291, equipmentSlots);
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 20;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return super.isCompatible(enchantment) && enchantment != Enchantments.f_2307101;
    }
}


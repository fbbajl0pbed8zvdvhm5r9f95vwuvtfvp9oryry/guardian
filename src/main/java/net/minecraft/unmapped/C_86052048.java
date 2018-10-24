package net.minecraft.unmapped;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentCategory;
import net.minecraft.entity.EquipmentSlot;

public class C_86052048 extends Enchantment {
    public C_86052048(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.CROSSBOW, equipmentSlots);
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


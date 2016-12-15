package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class SweepingEdgeEnchantment extends Enchantment {
    public SweepingEdgeEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.WEAPON, equipmentSlots);
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 5 + (i - 1) * 9;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 15;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    public static float getSweepingDamageRatio(int i) {
        return 1.0F - 1.0F / (i + 1);
    }

    @Override
    public String getTranslationKey() {
        return "enchantment.sweeping";
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return !(enchantment instanceof SweepingEdgeEnchantment);
    }
}


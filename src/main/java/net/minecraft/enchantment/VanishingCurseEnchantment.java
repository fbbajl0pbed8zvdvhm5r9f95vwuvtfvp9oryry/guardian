package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class VanishingCurseEnchantment extends Enchantment {
    public VanishingCurseEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ALL, equipmentSlots);
        this.setKey("vanishing_curse");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 25;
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
    public boolean isTreasure() {
        return true;
    }

    @Override
    public boolean isCurse() {
        return true;
    }
}


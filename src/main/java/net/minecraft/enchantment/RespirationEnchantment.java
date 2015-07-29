package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class RespirationEnchantment extends Enchantment {
    public RespirationEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ARMOR_HEAD, equipmentSlots);
        this.setKey("oxygen");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 10 * i;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 30;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }
}


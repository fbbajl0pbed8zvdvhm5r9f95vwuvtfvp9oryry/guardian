package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class PunchEnchantment extends Enchantment {
    public PunchEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.BOW, equipmentSlots);
        this.setKey("arrowKnockback");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 12 + (i - 1) * 20;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 25;
    }

    @Override
    public int getMaxLevel() {
        return 2;
    }
}


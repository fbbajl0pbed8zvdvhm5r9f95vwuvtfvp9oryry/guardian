package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class PowerEnchantment extends Enchantment {
    public PowerEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.BOW, equipmentSlots);
        this.setKey("arrowDamage");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 1 + (i - 1) * 10;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 15;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }
}


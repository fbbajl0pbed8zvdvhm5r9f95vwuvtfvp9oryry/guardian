package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class MendingEnchantment extends Enchantment {
    public MendingEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.BREAKABLE, equipmentSlots);
        this.setKey("mending");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return i * 25;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 50;
    }

    @Override
    public boolean isTreasure() {
        return true;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}


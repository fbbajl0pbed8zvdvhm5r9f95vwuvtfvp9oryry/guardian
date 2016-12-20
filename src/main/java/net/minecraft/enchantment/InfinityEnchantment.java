package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class InfinityEnchantment extends Enchantment {
    public InfinityEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.BOW, equipmentSlots);
        this.setKey("arrowInfinite");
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
        return enchantment instanceof MendingEnchantment ? false : super.isCompatible(enchantment);
    }
}


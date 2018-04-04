package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class RiptideEnchantment extends Enchantment {
    public RiptideEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.TRIDENT, equipmentSlots);
        this.setKey("trident_riptide");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 10 + i * 7;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return 50;
    }

    @Override
    public int getMaxLevel() {
        return 3;
    }

    @Override
    public boolean isCompatible(Enchantment enchantment) {
        return super.isCompatible(enchantment) && enchantment != Enchantments.LOYALTY && enchantment != Enchantments.CHANNELING;
    }
}


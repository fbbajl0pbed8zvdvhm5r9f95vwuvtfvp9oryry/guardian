package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;

public class AquaAffinityEnchantment extends Enchantment {
    public AquaAffinityEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.ARMOR_HEAD, equipmentSlots);
        this.setKey("waterWorker");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 1;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 40;
    }

    @Override
    public int getMaxLevel() {
        return 1;
    }
}


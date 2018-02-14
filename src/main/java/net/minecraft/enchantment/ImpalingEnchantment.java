package net.minecraft.enchantment;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MobType;

public class ImpalingEnchantment extends Enchantment {
    public ImpalingEnchantment(Enchantment.Rarity rarity, EquipmentSlot... equipmentSlots) {
        super(rarity, EnchantmentCategory.TRIDENT, equipmentSlots);
        this.setKey("trident_impaling");
    }

    @Override
    public int getMinXpRequirement(int i) {
        return 1 + (i - 1) * 8;
    }

    @Override
    public int getMaxXpRequirement(int i) {
        return this.getMinXpRequirement(i) + 20;
    }

    @Override
    public int getMaxLevel() {
        return 5;
    }

    @Override
    public float getExtraDamage(int i, MobType mobType) {
        return mobType == MobType.WATER ? i * 2.5F : 0.0F;
    }
}

